package com.pas.apartment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pas.apartment.common.PageResult;
import com.pas.apartment.dto.RoomQueryDTO;
import com.pas.apartment.entity.Room;
import com.pas.apartment.vo.RoomDetailVO;

import java.util.List;

/**
 * 房间服务层接口
 * 定义房间相关的业务逻辑方法
 * 
 * 主要功能：
 * - 获取房源列表（支持筛选、排序、分页）
 * - 获取房源详情
 * - 获取推荐房源
 * - 管理浏览历史
 * - 管理收藏
 * 
 * @author Pas
 * @since 2023-01
 */
public interface RoomService {
    
    /**
     * 获取房源列表
     * 支持多种筛选条件和排序
     *
     * 查询条件收敛为 RoomQueryDTO，字段增减不再改动本方法签名
     * （写法参考同包 FavoriteQueryDTO 的查询 DTO 约定）
     *
     * @param query 房源列表查询条件（含筛选、排序、分页）
     * @return 分页后的房源列表
     */
    PageResult<RoomDetailVO> getRoomList(RoomQueryDTO query);
    
    /**
     * 获取房源详情
     * 
     * @param roomId 房间ID
     * @return 房源详情VO
     */
    RoomDetailVO getRoomDetail(Long roomId);
    
    /**
     * 获取推荐房源
     * 用于首页展示
     * 
     * @param limit 推荐数量
     * @return 推荐房源列表
     */
    List<RoomDetailVO> getRecommendRooms(int limit);
    
    /**
     * 添加浏览历史
     * 用户查看房源详情时自动记录
     * 
     * @param userId 用户ID
     * @param roomId 房源ID
     */
    void addBrowseHistory(Long userId, Long roomId);
    
    /**
     * 添加收藏
     * 
     * @param userId 用户ID
     * @param roomId 房源ID
     */
    void addFavorite(Long userId, Long roomId);
    
    /**
     * 取消收藏
     * 
     * @param userId 用户ID
     * @param roomId 房源ID
     */
    void removeFavorite(Long userId, Long roomId);
    
    /**
     * 获取用户收藏的房源ID列表
     * 
     * @param userId 用户ID
     * @return 收藏的房源ID列表
     */
    List<Long> getFavoriteIds(Long userId);

    com.baomidou.mybatisplus.core.metadata.IPage<Room> getAdminList(int page, int pageSize);

    Room create(Room room);

    Room update(Room room);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}