package com.pas.apartment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pas.apartment.entity.RoomFacility;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预留Mapper接口
 * 房间设施数据访问层Mapper
 * 对应数据库表：t_room_facility
 *
 * 提供房间设施相关的数据库操作：
 * - 添加房间设施
 * - 删除房间设施
 * - 修改房间设施
 * - 查询房间设施列表
 * - 查询房间设施详情
 */
@Mapper
public interface RoomFacilityMapper extends BaseMapper<RoomFacility> {
}