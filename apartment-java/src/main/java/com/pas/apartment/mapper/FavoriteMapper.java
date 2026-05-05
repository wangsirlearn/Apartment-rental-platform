package com.pas.apartment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pas.apartment.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
    
    @Select("SELECT room_id FROM t_favorite WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Long> selectUserFavoriteRoomIds(Long userId);
}