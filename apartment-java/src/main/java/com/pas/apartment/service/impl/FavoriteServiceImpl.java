package com.pas.apartment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pas.apartment.entity.Favorite;
import com.pas.apartment.entity.Room;
import com.pas.apartment.entity.Apartment;
import com.pas.apartment.mapper.ApartmentMapper;
import com.pas.apartment.mapper.FavoriteMapper;
import com.pas.apartment.mapper.RoomMapper;
import com.pas.apartment.service.FavoriteService;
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
 * 收藏Service实现类
 * 负责用户收藏房源的业务逻辑
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private ApartmentMapper apartmentMapper;

    @Override
    @Transactional
    public void add(Long userId, Long roomId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getRoomId, roomId);
        Favorite existing = favoriteMapper.selectOne(wrapper);
        if (existing != null) {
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
    public void remove(Long userId, Long roomId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getRoomId, roomId);
        favoriteMapper.delete(wrapper);
    }

    @Override
    public List<RoomVO> getUserFavorites(Long userId) {
        List<Long> roomIds = favoriteMapper.selectUserFavoriteRoomIds(userId);
        if (roomIds == null || roomIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Room> rooms = roomMapper.selectBatchIds(roomIds);
        
        return rooms.stream().map(room -> {
            RoomVO vo = new RoomVO();
            BeanUtils.copyProperties(room, vo);
            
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
    public boolean isFavorited(Long userId, Long roomId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getRoomId, roomId);
        return favoriteMapper.selectCount(wrapper) > 0;
    }
}