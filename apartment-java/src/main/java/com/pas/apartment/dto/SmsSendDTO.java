package com.pas.apartment.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
/**
 * 短信发送DTO
 * 用于请求发送手机验证码
 */
public class SmsSendDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "手机号不能为空")
    private String phone;
}