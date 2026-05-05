package com.pas.apartment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户实体类
 * 对应数据库表：t_user
 *
 */
@Data
@TableName("t_user")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 手机号（登录账号） */
    private String phone;

    /** 密码（MD5加密存储） */
    private String password;

    /** 用户昵称 */
    private String nickname;

    /** 头像URL */
    private String avatar;

    /** 性别：0-未知, 1-男, 2-女 */
    private Integer gender;

    /** 账号状态：0-禁用, 1-正常 */
    private Integer status;

    /** 角色：USER-普通用户, ADMIN-管理员 */
    private String role;

    /** 最后登录时间 */
    private Date lastLoginTime;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 逻辑删除标记：0-未删除, 1-已删除 */
    @TableLogic
    private Integer isDeleted;
}