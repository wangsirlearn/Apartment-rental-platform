package com.pas.apartment.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 登录请求DTO
 * 支持手机号+密码登录和手机号+短信验证码登录
 *
 * 预留部分字段，后续根据需求添加 来登录
 */
@Data
public class LoginDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String code;

    @NotBlank(message = "密码不能为空", groups = RegisterGroup.class)
    private String password;

    /**
     * 校验分组：注册时密码必填，登录时密码和验证码二选一
     */
    public interface RegisterGroup {}
}