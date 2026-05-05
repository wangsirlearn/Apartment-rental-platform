package com.pas.apartment.service;

import com.pas.apartment.entity.BrowseHistory;
import com.pas.apartment.vo.RoomVO;

import java.util.List;

/**
 * 浏览历史服务层接口
 * 定义用户浏览历史相关的业务逻辑方法
 * 
 * 主要功能：
 * - 记录浏览历史
 * - 获取用户浏览历史列表
 * - 清空浏览历史
 * - 删除单条浏览历史
 * 
 * @author Pas
 * @since 2023-01
 */
public interface BrowseHistoryService {
    
    /**
     * 添加浏览历史
     * 用户查看房源详情时自动记录浏览历史
     * 如果之前已记录，则更新浏览时间
     * 
     * @param userId 用户ID
     * @param roomId 房源ID
     */
    void add(Long userId, Long roomId);

    /**
     * 获取用户的浏览历史列表
     * 
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 浏览的房源列表
     */
    List<RoomVO> getUserHistory(Long userId, int page, int pageSize);

    /**
     * 清空用户的浏览历史
     * 
     * @param userId 用户ID
     */
    void clear(Long userId);

    /**
     * 删除单条浏览历史
     * 
     * @param userId 用户ID
     * @param roomId 房源ID
     */
    void remove(Long userId, Long roomId);
}