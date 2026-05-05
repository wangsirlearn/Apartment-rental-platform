package com.pas.apartment.controller.auth;

import com.pas.apartment.common.R;
import com.pas.apartment.dto.LoginDTO;
import com.pas.apartment.dto.SmsSendDTO;
import com.pas.apartment.service.SmsCodeService;
import com.pas.apartment.service.UserService;
import com.pas.apartment.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/auth")
@Validated
/**
 * @Validated 是类级别的注解，用于启用参数校验
 *
 * 嵌套校验时必须用 @Valid 如果 DTO 中有嵌套对象需要校验
 */

public class AuthController {

//    @Autowired
//    private SmsCodeService smsCodeService;

    @Autowired
    private UserService userService;

    /**
     *  LoginDTO 类 - 定义校验规则
     *  校验注解	作用
     * @NotNull 不能为 null
     * @NotBlank 不能为空字符串
     * @NotEmpty 不能为 null 或空集合
     * @Size(min, max)	长度范围
     * @Pattern(regexp) 正则匹配
     * @Min / @Max	数值范围
     * @Email 邮箱格式
     * @Length 字符串长度
     *
     *  @Valid 用于参数校验，自动验证请求参数是否符合注解定义的规则。
     * @param loginDTO
     * @return
     */
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        // 如果校验失败，会抛出 MethodArgumentNotValidException
        // 被 GlobalExceptionHandler 捕获，返回错误信息
        LoginVO loginVO = userService.login(loginDTO);
        return R.ok(loginVO);
    }

    @GetMapping("/logout")
    public R<Void> logout(HttpServletRequest request) {
        return R.ok();
    }
}