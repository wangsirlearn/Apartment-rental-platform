package com.pas.apartment.service;

import com.pas.apartment.common.PageResult;
import com.pas.apartment.dto.ContractCreateDTO;
import com.pas.apartment.entity.Contract;

import java.util.List;

/**
 * 租赁合同服务层接口
 * 定义合同相关的业务逻辑方法
 * 
 * 主要功能：
 * - 创建合同
 * - 获取用户合同列表
 * - 确认合同（用户）
 * - 审核合同（管理员）
 * - 解除合同
 * - 后台合同管理
 * 
 * 合同状态说明：
 * - 0: 待审核（用户发起，等待管理员审核）
 * - 1: 生效中（审核通过）
 * - 2: 已到期（租期结束）
 * - 3: 已解约（提前解约）
 * 
 * @author Pas
 * @since 2023-01
 */
public interface ContractService {
    
    /**
     * 创建合同
     * 用户发起签约请求
     * 
     * @param userId 用户ID
     * @param dto 合同信息
     * @return 创建的合同
     */
    Contract create(Long userId, ContractCreateDTO dto);
    
    /**
     * 获取用户的合同列表
     * 
     * @param userId 用户ID
     * @return 合同列表
     */
    List<Contract> getUserContracts(Long userId);
    
    /**
     * 根据ID获取合同详情
     * 
     * @param id 合同ID
     * @return 合同详情
     */
    Contract getById(Long id);
    
    /**
     * 用户确认合同
     * 用户确认签约（预留接口）
     * 
     * @param id 合同ID
     */
    void confirm(Long id);

    /**
     * 管理员审核通过
     * 管理员审核用户的签约请求
     * 
     * @param id 合同ID
     */
    void adminConfirm(Long id);

    /**
     * 解除合同
     * 管理员或用户解除合同
     * 
     * @param id 合同ID
     */
    void terminate(Long id);

    /**
     * 获取后台合同列表（管理员）
     * 
     * @param page 页码
     * @param pageSize 每页数量
     * @param status 状态筛选（可选）
     * @return 分页后的合同列表
     */
    PageResult<Contract> getAdminList(int page, int pageSize, Integer status);
}