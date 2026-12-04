package com.pas.apartment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pas.apartment.dto.RoomQueryDTO;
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
     * @param page  分页参数
     * @param query 查询条件对象（筛选 + 排序）
     * @return 分页后的房间详情列表
     */
    // 注意：page 与 query 构成多参数场景，必须保留 @Param("query")，
    // 否则 XML 里只能按 arg0/param1 取，无法用 query.xxx 访问属性
    IPage<RoomDetailVO> selectRoomPage(Page<Room> page, @Param("query") RoomQueryDTO query);

}