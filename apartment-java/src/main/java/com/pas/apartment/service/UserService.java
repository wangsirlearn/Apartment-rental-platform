package com.pas.apartment.service;

import com.pas.apartment.common.PageResult;
import com.pas.apartment.dto.LoginDTO;
import com.pas.apartment.vo.LoginVO;
import com.pas.apartment.vo.UserVO;
import com.pas.apartment.entity.User;

/**
 * 用户服务层接口
 * 定义用户相关的业务逻辑方法
 * 
 * 主要功能：
 * - 用户登录（密码登录/验证码登录）
 * - 获取用户信息
 * - 更新用户信息
 * - 后台用户管理（用户列表、状态管理）
 * 
 * @author Pas
 * @since 2023-01
 */
public interface UserService {
    
    /**
     * 用户登录
     * 支持密码登录和验证码登录两种方式
     * 
     * @param loginDTO 登录参数（手机号、密码/验证码）
     * @return 登录结果（token、用户信息、角色）
     */
    LoginVO login(LoginDTO loginDTO);
    
    /**
     * 根据ID获取用户信息
     * 
     * @param userId 用户ID
     * @return 用户信息VO
     */
    UserVO getUserById(Long userId);
    
    /**
     * 更新用户信息
     * 
     * @param userId 用户ID
     * @param userVO 用户信息
     * @return 更新后的用户信息
     */
    UserVO updateUser(Long userId, UserVO userVO);
    
    /**
     * 获取后台用户列表（管理员）
     * 
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页后的用户列表
     */
    PageResult<User> getAdminList(int page, int pageSize);
    
    /**
     * 根据ID获取用户信息（管理员用）
     * 
     * @param userId 用户ID
     * @return 用户实体
     */
    User getById(Long userId);
    
    /**
     * 更新用户状态（禁用/启用）
     *
     * @param userId 用户ID
     * @param status 状态（0-禁用，1-正常）
     */
    void updateStatus(Long userId, Integer status);

    /**
     * 用户注册（密码方式）
     *
     * @param phone 手机号
     * @param password 密码
     * @return 注册后的用户信息
     */
    UserVO registerByPassword(String phone, String password);
}