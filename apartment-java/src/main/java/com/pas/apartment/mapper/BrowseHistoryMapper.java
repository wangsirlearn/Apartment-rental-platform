package com.pas.apartment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pas.apartment.entity.BrowseHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BrowseHistoryMapper extends BaseMapper<BrowseHistory> {
    
    @Select("SELECT room_id FROM t_browse_history WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<Long> selectUserBrowseRoomIds(Long userId, int offset, int limit);
}