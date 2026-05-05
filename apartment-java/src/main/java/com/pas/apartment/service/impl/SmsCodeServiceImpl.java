package com.pas.apartment.service.impl;

import com.pas.apartment.common.BusinessException;
import com.pas.apartment.constant.BusinessCode;
import com.pas.apartment.entity.SmsCode;
import com.pas.apartment.mapper.SmsCodeMapper;
import com.pas.apartment.service.SmsCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Random;

/**
 * 短信验证码Service实现类
 * 负责短信验证码发送和验证的业务逻辑
 */
@Service
public class SmsCodeServiceImpl implements SmsCodeService {

    @Autowired
    private SmsCodeMapper smsCodeMapper;

    private static final long CODE_EXPIRE_MINUTES = 5;
    private static final Random RANDOM = new Random();

    @Override
    public void sendCode(String phone) {
        String code = generateCode();

        SmsCode smsCode = new SmsCode();
        smsCode.setPhone(phone);
        smsCode.setCode(code);
        smsCode.setType("LOGIN");
        smsCode.setExpireTime(new Date(System.currentTimeMillis() + CODE_EXPIRE_MINUTES * 60 * 1000));
        smsCode.setStatus(0);
        smsCode.setCreateTime(new Date());
        smsCodeMapper.insert(smsCode);
    }

    @Override
    public boolean verifyCode(String phone, String code) {
        SmsCode smsCode = smsCodeMapper.findValidCode(phone, code);

        if (smsCode == null) {
            throw new BusinessException(BusinessCode.INVALID_CODE, "验证码错误");
        }

        if (smsCode.getExpireTime().before(new Date())) {
            throw new BusinessException(BusinessCode.CODE_EXPIRED, "验证码已过期");
        }

        smsCode.setStatus(1);
        smsCodeMapper.updateById(smsCode);

        return true;
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}