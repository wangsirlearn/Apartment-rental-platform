package com.pas.apartment.service;

import com.pas.apartment.common.PageResult;
import com.pas.apartment.dto.AppointmentCreateDTO;
import com.pas.apartment.entity.Appointment;

import java.util.List;

/**
 * 预约看房服务层接口
 * 定义预约相关的业务逻辑方法
 * 
 * 主要功能：
 * - 创建预约
 * - 获取用户预约列表
 * - 取消预约
 * - 确认/完成预约（管理员）
 * - 后台预约管理
 * 
 * 预约状态说明：
 * - 0: 待确认（用户发起，等待管理员审核）
 * - 1: 已确认（管理员确认）
 * - 2: 已完成（看房完成）
 * - 3: 已取消（用户取消或管理员拒绝）
 * 
 * @author Pas
 * @since 2023-01
 */
public interface AppointmentService {
    
    /**
     * 创建预约
     * 用户发起预约看房请求
     * 
     * @param userId 用户ID
     * @param dto 预约信息
     * @return 创建的预约记录
     */
    Appointment create(Long userId, AppointmentCreateDTO dto);
    
    /**
     * 获取用户的预约列表
     * 
     * @param userId 用户ID
     * @return 预约列表
     */
    List<Appointment> getUserAppointments(Long userId);
    
    /**
     * 根据ID获取预约详情
     * 
     * @param id 预约ID
     * @return 预约详情
     */
    Appointment getById(Long id);
    
    /**
     * 取消预约
     * 用户取消自己的预约
     * 
     * @param userId 用户ID
     * @param id 预约ID
     */
    void cancel(Long userId, Long id);
    
    /**
     * 确认预约
     * 管理员确认用户的预约请求
     * 
     * @param id 预约ID
     */
    void confirm(Long id);
    
    /**
     * 标记完成
     * 管理员标记预约已看房完成
     * 
     * @param id 预约ID
     */
    void complete(Long id);

    /**
     * 拒绝预约
     * 管理员拒绝用户的预约请求
     * 
     * @param id 预约ID
     */
    void reject(Long id);

    /**
     * 获取后台预约列表（管理员）
     * 
     * @param page 页码
     * @param pageSize 每页数量
     * @param status 状态筛选（可选）
     * @return 分页后的预约列表
     */
    PageResult<Appointment> getAdminList(int page, int pageSize, Integer status);
}