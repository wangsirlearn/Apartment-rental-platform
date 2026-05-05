package com.pas.apartment.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pas.apartment.common.BusinessException;
import com.pas.apartment.common.PageResult;
import com.pas.apartment.constant.BusinessCode;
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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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

    @Override
    public PageResult<RoomDetailVO> getRoomList(Long apartmentId, Double minRent, Double maxRent,
                                   String roomType, String keyword, String sortField, String sortOrder, int page, int pageSize) {
        Page<Room> pageParam = new Page<>(page, pageSize);
        IPage<RoomDetailVO> result = roomMapper.selectRoomPage(pageParam, apartmentId, minRent, maxRent, roomType, keyword, sortField, sortOrder);

        List<RoomDetailVO> records = result.getRecords();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public RoomDetailVO getRoomDetail(Long roomId) {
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
    }

    @Override
    public List<RoomDetailVO> getRecommendRooms(int limit) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getRoomStatus, 0)
                .eq(Room::getIsDeleted, 0)
                .orderByDesc(Room::getCreateTime)
                .last("LIMIT " + limit);

        List<Room> rooms = roomMapper.selectList(wrapper);
        return rooms.stream()
                .map(room -> getRoomDetail(room.getId()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addBrowseHistory(Long userId, Long roomId) {
        BrowseHistory history = new BrowseHistory();
        history.setUserId(userId);
        history.setRoomId(roomId);
        history.setCreateTime(new Date());
        browseHistoryMapper.insert(history);
    }

    @Override
    @Transactional
    public void addFavorite(Long userId, Long roomId) {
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
    }

    private RoomDetailVO convertToVO(Room room) {
        RoomDetailVO vo = new RoomDetailVO();
        BeanUtils.copyProperties(room, vo);
        return vo;
    }

    @Override
    public IPage<Room> getAdminList(int page, int pageSize) {
        Page<Room> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Room::getCreateTime);
        return roomMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Room create(Room room) {
        room.setCreateTime(new Date());
        room.setRoomStatus(0);
        roomMapper.insert(room);
        return room;
    }

    @Override
    public Room update(Room room) {
        room.setUpdateTime(new Date());
        roomMapper.updateById(room);
        redisTemplate.delete("room:" + room.getId());
        return room;
    }

    @Override
    public void delete(Long id) {
        Room room = new Room();
        room.setId(id);
        room.setIsDeleted(1);
        roomMapper.updateById(room);
        redisTemplate.delete("room:" + id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Room room = new Room();
        room.setId(id);
        room.setRoomStatus(status);
        room.setUpdateTime(new Date());
        roomMapper.updateById(room);
        redisTemplate.delete("room:" + id);
    }
}