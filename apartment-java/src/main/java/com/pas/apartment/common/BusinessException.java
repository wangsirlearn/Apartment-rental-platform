package com.pas.apartment.common;

import com.pas.apartment.constant.BusinessCode;

public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        super(message);
        this.code = BusinessCode.SYSTEM_ERROR;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }
}