package com.pas.apartment.service;

import com.pas.apartment.entity.Favorite;
import com.pas.apartment.vo.RoomVO;

import java.util.List;

/**
 * 收藏服务层接口
 * 定义房源收藏相关的业务逻辑方法
 * 
 * 主要功能：
 * - 添加收藏
 * - 取消收藏
 * - 获取用户收藏列表
 * - 检查是否已收藏
 * 
 * @author Pas
 * @since 2023-01
 */
public interface FavoriteService {
    
    /**
     * 添加收藏
     * 用户收藏房源
     * 
     * @param userId 用户ID
     * @param roomId 房源ID
     */
    void add(Long userId, Long roomId);

    /**
     * 取消收藏
     * 用户取消收藏的房源
     * 
     * @param userId 用户ID
     * @param roomId 房源ID
     */
    void remove(Long userId, Long roomId);

    /**
     * 获取用户的收藏列表
     * 
     * @param userId 用户ID
     * @return 收藏的房源列表
     */
    List<RoomVO> getUserFavorites(Long userId);

    /**
     * 检查是否已收藏
     * 检查指定房源是否已被用户收藏
     * 
     * @param userId 用户ID
     * @param roomId 房源ID
     * @return 是否已收藏
     */
    boolean isFavorited(Long userId, Long roomId);
}