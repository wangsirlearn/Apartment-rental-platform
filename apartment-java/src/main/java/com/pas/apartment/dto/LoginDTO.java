package com.pas.apartment.dto;

import java.io.Serializable;

/**
 * 登录请求DTO
 * 支持手机号+密码登录和手机号+短信验证码登录
 *
 * 预留部分字段，后续根据需求添加 来登录
 */
public class LoginDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String phone;
    private String code;
    private String password;

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}