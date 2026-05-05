package com.pas.apartment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pas.apartment.entity.SmsCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SmsCodeMapper extends BaseMapper<SmsCode> {
    SmsCode findValidCode(@Param("phone") String phone, @Param("code") String code);
}