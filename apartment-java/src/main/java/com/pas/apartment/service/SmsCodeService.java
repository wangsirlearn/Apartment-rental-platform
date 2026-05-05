package com.pas.apartment.service;

public interface SmsCodeService {
    void sendCode(String phone);
    
    boolean verifyCode(String phone, String code);
}