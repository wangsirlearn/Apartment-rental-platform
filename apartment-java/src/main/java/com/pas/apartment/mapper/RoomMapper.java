package com.pas.apartment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pas.apartment.entity.Room;
import com.pas.apartment.vo.RoomDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 房间数据访问层Mapper
 * 对应数据库表：t_room
 * 
 * 提供房间相关的数据库操作：
 * - 查询房间详情
 * - 分页查询房间列表（支持筛选、排序）
 * 
 * @author Pas
 * @since 2023-01
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room> {
    
    /**
     * 查询房间详情
     * 关联公寓表获取公寓名称
     * 
     * @param id 房间ID
     * @return 房间详情VO
     */
    RoomDetailVO selectRoomDetail(@Param("id") Long id);
    
    /**
     * 分页查询房间列表
     * 支持多种筛选条件和排序
     * 
     * @param page 分页参数
     * @param apartmentId 公寓ID（筛选）
     * @param minRent 最低租金（筛选）
     * @param maxRent 最高租金（筛选）
     * @param roomType 户型（筛选）
     * @param keyword 关键词（搜索）
     * @param sortField 排序字段
     * @param sortOrder 排序方式
     * @return 分页后的房间详情列表
     */
    IPage<RoomDetailVO> selectRoomPage(Page<Room> page, @Param("apartmentId") Long apartmentId,
                                       @Param("minRent") Double minRent, @Param("maxRent") Double maxRent,
                                       @Param("roomType") String roomType, @Param("keyword") String keyword,
                                       @Param("sortField") String sortField, @Param("sortOrder") String sortOrder);
}