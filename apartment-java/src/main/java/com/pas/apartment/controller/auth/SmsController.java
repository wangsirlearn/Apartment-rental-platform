package com.pas.apartment.controller.auth;

import com.pas.apartment.common.R;
import com.pas.apartment.dto.SmsSendDTO;
import com.pas.apartment.service.SmsCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/sms")
@Validated
public class SmsController {

    @Autowired
    private SmsCodeService smsCodeService;

    @PostMapping("/send")
    public R<Void> send(@Valid @RequestBody SmsSendDTO smsSendDTO) {
        smsCodeService.sendCode(smsSendDTO.getPhone());
        return R.ok();
    }
}