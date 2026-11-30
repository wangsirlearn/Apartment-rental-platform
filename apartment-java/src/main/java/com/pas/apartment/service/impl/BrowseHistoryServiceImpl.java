package com.pas.apartment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pas.apartment.entity.BrowseHistory;
import com.pas.apartment.entity.Room;
import com.pas.apartment.entity.Apartment;
import com.pas.apartment.mapper.ApartmentMapper;
import com.pas.apartment.mapper.BrowseHistoryMapper;
import com.pas.apartment.mapper.RoomMapper;
import com.pas.apartment.service.BrowseHistoryService;
import com.pas.apartment.vo.RoomVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 浏览历史Service实现类
 * 负责用户浏览记录的业务逻辑
 */
@Service
public class BrowseHistoryServiceImpl implements BrowseHistoryService {

    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private ApartmentMapper apartmentMapper;

    @Override
    @Transactional
    public void add(Long userId, Long roomId) {
        LambdaQueryWrapper<BrowseHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrowseHistory::getUserId, userId)
               .eq(BrowseHistory::getRoomId, roomId);
        BrowseHistory existing = browseHistoryMapper.selectOne(wrapper);
        
        if (existing != null) {
            existing.setCreateTime(new Date());
            browseHistoryMapper.updateById(existing);
        } else {
            BrowseHistory history = new BrowseHistory();
            history.setUserId(userId);
            history.setRoomId(roomId);
            history.setCreateTime(new Date());
            browseHistoryMapper.insert(history);
        }
    }

    @Override
    public List<RoomVO> getUserHistory(Long userId, int page, int pageSize) {
        // ── 分页方式统一 ──
        // 【旧代码】手动计算 offset：browseHistoryMapper.selectUserBrowseRoomIds(userId, (page-1)*pageSize, pageSize)
        // 手动 LIMIT 需要自己算 offset、自己写 count，深度分页有 OFFSET 性能问题。
        // 且与项目其他模块（AppointmentServiceImpl、ContractServiceImpl）的 MyBatis Plus Page 风格不一致。
        //
        // 【修复】改用 MyBatis Plus Page 参数，由 PaginationInnerInterceptor 自动处理 count + LIMIT。
        // ============================================================
        // List<Long> roomIds = browseHistoryMapper.selectUserBrowseRoomIds(userId, (page - 1) * pageSize, pageSize);
        // ============================================================
        IPage<Long> pageResult = browseHistoryMapper.selectUserBrowseRoomIdsPage(
                new Page<>(page, pageSize), userId);
        List<Long> roomIds = pageResult.getRecords();

        if (roomIds == null || roomIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Room> rooms = roomMapper.selectBatchIds(roomIds);

        return rooms.stream().map(room -> {
            RoomVO vo = new RoomVO();
            BeanUtils.copyProperties(room, vo);// 自动复制同名字段

            if (room.getApartmentId() != null) {
                Apartment apartment = apartmentMapper.selectById(room.getApartmentId());
                if (apartment != null) {
                    vo.setApartmentName(apartment.getName());
                }
            }

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void clear(Long userId) {
        LambdaQueryWrapper<BrowseHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrowseHistory::getUserId, userId);
        browseHistoryMapper.delete(wrapper);
    }

    @Override
    @Transactional
    public void remove(Long userId, Long roomId) {
        LambdaQueryWrapper<BrowseHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrowseHistory::getUserId, userId)
               .eq(BrowseHistory::getRoomId, roomId);
        browseHistoryMapper.delete(wrapper);
    }
}