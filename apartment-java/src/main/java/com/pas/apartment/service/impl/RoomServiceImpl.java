package com.pas.apartment.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pas.apartment.common.BusinessException;
import com.pas.apartment.common.PageResult;
import com.pas.apartment.constant.BusinessCode;
import com.pas.apartment.dto.RoomQueryDTO;
import com.pas.apartment.entity.BrowseHistory;
import com.pas.apartment.entity.Favorite;
import com.pas.apartment.entity.Room;
import com.pas.apartment.mapper.BrowseHistoryMapper;
import com.pas.apartment.mapper.FavoriteMapper;
import com.pas.apartment.mapper.RoomMapper;
import com.pas.apartment.service.RoomService;
import com.pas.apartment.vo.RoomDetailVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 房间Service实现类
 * 负责房间的查询、分页、详情、收藏、浏览历史等业务逻辑
 */
@Service
public class RoomServiceImpl implements RoomService {
    private static final Logger log = LoggerFactory.getLogger(RoomServiceImpl.class);

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplateTrue;

    @Autowired
    private StringRedisTemplate redisTemplate;
    ////Redis 主要在 RoomServiceImpl 中用于房源详情缓存

    private static final String ROOM_CACHE_PREFIX = "room:";
    ////Redis key 的前缀
    /**
     * - Redis 的 key 格式：`room:1`、`room:2`、`room:100`
     * - 前缀用于分类标识，区分不同类型的数据
     * - 便于管理：看到 `room:` 开头就知道是房源缓存
     */

    private static final long ROOM_CACHE_TTL = 30 * 60;

    /**
     * 空值缓存TTL（防止缓存穿透）
     * 比正常数据短，避免不存在的数据长期占用缓存
     */
    private static final long EMPTY_CACHE_TTL = 3 * 60;

    /**
     * 允许排序的字段白名单，防止 SQL 注入
     * ─────────────────────────────────────────────────
     * 【安全修复】原来直接将前端传入的 sortField/sortOrder 拼入 ORDER BY ${}
     * 存在 SQL 注入风险。现改用枚举白名单：只允许预定义字段通过，并回填枚举内的规范列名，
     * 彻底断开"前端字符串→SQL"的路径。
     * ─────────────────────────────────────────────────
     */
    private enum SortField {
        RENT("rent"), AREA("area");

        private final String column;

        SortField(String column) {
            this.column = column;
        }

        String getColumn() {
            return column;
        }

        /** 忽略大小写匹配，非法值返回 null */
        static SortField from(String value) {
            if (value == null) {
                return null;
            }
            for (SortField f : values()) {
                if (f.column.equalsIgnoreCase(value)) {
                    return f;
                }
            }
            return null;
        }
    }

    private enum SortOrder {
        ASC("asc"), DESC("desc");

        private final String column;

        SortOrder(String column) {
            this.column = column;
        }

        String getColumn() {
            return column;
        }

        /** 忽略大小写匹配，非法值返回 null */
        static SortOrder from(String value) {
            if (value == null) {
                return null;
            }
            for (SortOrder o : values()) {
                if (o.column.equalsIgnoreCase(value)) {
                    return o;
                }
            }
            return null;
        }
    }

    @Override
    @Cacheable(value = "roomList", keyGenerator = "roomListKeyGenerator") // 主流方案：命中缓存则方法体不执行，SQL 不跑（参考 CacheConfig.roomListKeyGenerator 的 key 拼接策略）
    public PageResult<RoomDetailVO> getRoomList(RoomQueryDTO query) {
        // ── SQL 注入防护：枚举白名单校验 ──
        // 逻辑与改造前一致，只是消毒结果写回 query 对象，供 XML 的 ${query.sortField} 直接取值
        SortField field = SortField.from(query.getSortField());
        if (query.getSortField() != null && field == null) {
            log.warn("非法的排序字段: {}, 已降级为默认排序", query.getSortField());
        }
        query.setSortField(field != null ? field.getColumn() : null);

        SortOrder order = SortOrder.from(query.getSortOrder());
        if (query.getSortOrder() != null && order == null) {
            log.warn("非法的排序方式: {}, 已降级为默认排序", query.getSortOrder());
        }
        query.setSortOrder(order != null ? order.getColumn() : null);

        // page/pageSize 兜底：字段默认值已给 1/10，这里再防一次显式传空（page= 形式会绑定为 null）
        int page = query.getPage() == null ? 1 : query.getPage();
        int pageSize = query.getPageSize() == null ? 10 : query.getPageSize();

        Page<Room> pageParam = new Page<>(page, pageSize);
        IPage<RoomDetailVO> result = roomMapper.selectRoomPage(pageParam, query);

        List<RoomDetailVO> records = result.getRecords();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public RoomDetailVO getRoomDetail(Long roomId) {
        // 1. 先从 Redis 获取（RedisTemplate 自动反序列化）
        String cacheKey = ROOM_CACHE_PREFIX + roomId;
        Object cached = cacheGet(cacheKey);
        if (cached != null) {
            // 命中空值标记 → 说明该房间不存在，直接抛异常，不再查数据库
            if (cached instanceof String && "NULL".equals(cached)) {
                throw new BusinessException(BusinessCode.ROOM_NOT_EXISTS, "房间不存在");
            }
            log.debug("房间{}详情从缓存获取", roomId);
            return (RoomDetailVO) cached;
        }
        // 2. 缓存没有，查询数据库
        RoomDetailVO detail = roomMapper.selectRoomDetail(roomId);
        if (detail == null) {
            // 【缓存穿透防护】数据库也没有 → 缓存一个空值标记，短TTL
            cachePut(cacheKey, "NULL", EMPTY_CACHE_TTL);
            throw new BusinessException(BusinessCode.ROOM_NOT_EXISTS, "房间不存在");
        }
        // 3. 存入缓存，TTL 30分钟（RedisTemplate 自动序列化）
        cachePut(cacheKey, detail, ROOM_CACHE_TTL);
        log.debug("房间{}详情存入缓存", roomId);

        return detail;

        /**
         *  旧代码 （StringRedisTemplate）
            //// 1. 先从 Redis 获取
            String cacheKey = ROOM_CACHE_PREFIX + roomId;
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("房间{}详情从缓存获取", roomId);
                return JSON.parseObject(cached, RoomDetailVO.class);
            }
            //// 2. 缓存没有，查询数据库
            RoomDetailVO detail = roomMapper.selectRoomDetail(roomId);
            if (detail == null) {
                throw new BusinessException(BusinessCode.ROOM_NOT_EXISTS, "房间不存在");
            }
            ////3. 存入缓存，TTL 30分钟
            redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(detail), ROOM_CACHE_TTL, TimeUnit.SECONDS);
            log.debug("房间{}详情存入缓存", roomId);

            return detail;
         */
    }

    @Override
    @Cacheable(value = "roomRecommend", key = "#limit") // 推荐房源缓存 120秒，参考 CacheConfig 中 roomRecommend TTL
    public List<RoomDetailVO> getRecommendRooms(int limit) {
         LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
         wrapper.eq(Room::getRoomStatus, 0)
                 .eq(Room::getIsDeleted, 0)
                 .orderByDesc(Room::getCreateTime)
                 .last("LIMIT " + limit);
        // 分页查询（自动LIMIT）
        
        /**
         * ### 为什么这里不用 selectPage？
            因为推荐接口 不需要分页信息
            用 selectPage 会多返回这些没用的数据
            而 selectList 只返回需要的房间列表
         */
         List<Room> rooms = roomMapper.selectList(wrapper);
         return rooms.stream()
                 .map(room -> getRoomDetail(room.getId()))
                 .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addBrowseHistory(Long userId, Long roomId) {
        /**
         *         BrowseHistory history = new BrowseHistory();
         *         history.setUserId(userId);
         *         history.setRoomId(roomId);
         *         history.setCreateTime(new Date());
         *         browseHistoryMapper.insert(history);
         */

        LambdaQueryWrapper<BrowseHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getRoomId, roomId);
        BrowseHistory exist = browseHistoryMapper.selectOne(wrapper);
        if (exist != null) {
            exist.setCreateTime(new Date());
            browseHistoryMapper.updateById(exist);
        } else {
            BrowseHistory history = new BrowseHistory();
            history.setUserId(userId);
            history.setRoomId(roomId);
            history.setCreateTime(new Date());
            browseHistoryMapper.insert(history);
        }
    }

    @Override
    @Transactional
    public void addFavorite(Long userId, Long roomId) {
        //条件查询 是否已收藏
        // 如果已收藏，直接返回
        // 如果未收藏，添加收藏记录
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getRoomId, roomId);
        Favorite exist = favoriteMapper.selectOne(wrapper);

        if (exist != null) {
            return;
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setRoomId(roomId);
        favorite.setCreateTime(new Date());
        favoriteMapper.insert(favorite);
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long roomId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getRoomId, roomId);
        favoriteMapper.delete(wrapper);
    }

    @Override
    public List<Long> getFavoriteIds(Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        List<Favorite> favorites = favoriteMapper.selectList(wrapper);
        return favorites.stream()
                .map(Favorite::getRoomId)
                .collect(Collectors.toList());

        /**
         * // 假设数据库查出的 favorites 列表：
            // [
            //   Favorite{id=1, userId=100, roomId=5},
            //   Favorite{id=2, userId=100, roomId=12},
            //   Favorite{id=3, userId=100, roomId=8},
            //   Favorite{id=4, userId=100, roomId=14},
            //   Favorite{id=5, userId=100, roomId=56}
            // ]

            favorites.stream()                    // 把 List 变成流
                .map(Favorite::getRoomId)         // 逐个提取 roomId → [5, 12, 8, 14, 56]
                .collect(Collectors.toList());   // 收集为 List<Long> → [5, 12, 8, 14, 56]

            最终会返回 [5, 12, 8, 14, 56] 这 5 个房间的 ID
        */
    }

    private RoomDetailVO convertToVO(Room room) {
        RoomDetailVO vo = new RoomDetailVO();
        BeanUtils.copyProperties(room, vo);
        return vo;
    }

    /**
     * best-effort 缓存读：Redis 不可用时降级为“缓存未命中”，返回 null 让调用方直接查库。
     * 参考 warmUpRecommendCache 的容错处理（Redis 挂了不影响主流程）。
     */
    private Object cacheGet(String key) {
        try {
            return redisTemplateTrue.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("读取缓存失败，降级查库: key={}, err={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * best-effort 缓存写：Redis 不可用时忽略写入失败，不影响本次查询结果返回。
     */
    private void cachePut(String key, Object value, long ttlSeconds) {
        try {
            redisTemplateTrue.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("写入缓存失败，忽略: key={}, err={}", key, e.getMessage());
        }
    }

    /**
     * best-effort 缓存失效：Redis 不可用时忽略删除失败（数据本就不在缓存中）。
     */
    private void cacheEvict(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("清除缓存失败，忽略: key={}, err={}", key, e.getMessage());
        }
    }

    @Override
    public IPage<Room> getAdminList(int page, int pageSize) {
        Page<Room> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Room::getCreateTime);
        return roomMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @CacheEvict(value = {"roomList", "roomRecommend"}, allEntries = true) // 新增房源后清除所有列表缓存（因为新房源可能出现在任何筛选组合中）
    public Room create(Room room) {
        room.setCreateTime(new Date());
        room.setRoomStatus(0);
        roomMapper.insert(room);
        return room;
    }

    @Override
    @CacheEvict(value = {"roomList", "roomRecommend"}, allEntries = true) // 修改房源后清除列表缓存，保留原有 room:{id} 详情缓存手动失效逻辑
    public Room update(Room room) {
        room.setUpdateTime(new Date());
        roomMapper.updateById(room);
        cacheEvict("room:" + room.getId());
        return room;
    }

    @Override
    @CacheEvict(value = {"roomList", "roomRecommend"}, allEntries = true) // 删除房源后清除列表缓存
    public void delete(Long id) {
        Room room = new Room();
        room.setId(id);
        room.setIsDeleted(1);
        roomMapper.updateById(room);
        cacheEvict("room:" + id);
    }

    @Override
    @CacheEvict(value = {"roomList", "roomRecommend"}, allEntries = true) // 状态变更后清除列表缓存（影响“可租”筛选结果）
    public void updateStatus(Long id, Integer status) {
        Room room = new Room();
        room.setId(id);
        room.setRoomStatus(status);
        room.setUpdateTime(new Date());
        roomMapper.updateById(room);
        cacheEvict("room:" + id);
    }

    /**
     * 应用启动时预热：将推荐房源详情提前加载到Redis
     * 这样第一个访问推荐接口的用户也能直接命中缓存
     */
    @PostConstruct // ← Spring Bean 初始化完成后自动调用 只执行 1 次
    public void warmUpRecommendCache() {
        try {
            log.info("开始预热推荐房源缓存...");
            preloadRecommendRooms(6);
            log.info("推荐房源预热完成");
        } catch (Exception e) {
            log.warn("推荐房源预热失败，不影响正常启动: {}", e.getMessage());
        }
    }

    /**
     * 定时刷新：每30分钟刷新一次推荐房源缓存
     * 保证缓存数据不会完全过期，减少缓存击穿
     */
    @Scheduled(fixedRate = 30 * 60 * 1000) //需要 @EnableScheduling 注解开启定时任务支持
    public void scheduledRefreshRecommendCache() {
        try {
            log.info("定时刷新推荐房源缓存...");
            preloadRecommendRooms(6);
            log.info("推荐房源缓存刷新完成");
        } catch (Exception e) {
            log.warn("定时刷新推荐房源缓存失败: {}", e.getMessage());
        }
    }

    /**
     * 预加载推荐房源到Redis（内部方法）
     * 查询推荐的房间列表，逐个写入Redis缓存
     */
    private void preloadRecommendRooms(int limit) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getRoomStatus, 0)
                .eq(Room::getIsDeleted, 0)
                .orderByDesc(Room::getCreateTime)
                .last("LIMIT " + limit);

        List<Room> rooms = roomMapper.selectList(wrapper);
        int count = 0;
        for (Room room : rooms) {
            String cacheKey = ROOM_CACHE_PREFIX + room.getId();
            // 只对不在缓存中的房间写入，避免不必要的覆盖
            Boolean hasKey = redisTemplate.hasKey(cacheKey);
            if (hasKey == null || !hasKey) {
                RoomDetailVO detail = roomMapper.selectRoomDetail(room.getId());
                if (detail != null) {
                    redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(detail), ROOM_CACHE_TTL, TimeUnit.SECONDS);
                    count++;
                }
            }
        }
        log.info("预加载完成，新增缓存 {} 条", count);
    }
}