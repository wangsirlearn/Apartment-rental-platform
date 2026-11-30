package com.pas.apartment.controller.auth;

import com.pas.apartment.common.R;
import com.pas.apartment.dto.LoginDTO;
import com.pas.apartment.dto.SmsSendDTO;
import com.pas.apartment.service.SmsCodeService;
import com.pas.apartment.service.UserService;
import com.pas.apartment.vo.LoginVO;
import com.pas.apartment.vo.UserVO;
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
 * 嵌套校验时必须用 @Valid   如果 DTO 中有嵌套对象需要校验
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
     *  
     * @param loginDTO
     * @return
     */
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        // 如果校验失败，会抛出 MethodArgumentNotValidException
        // 被 GlobalExceptionHandler 捕获，返回错误信息
        LoginVO loginVO = userService.login(loginDTO);
        return R.ok("登录成功", loginVO);
    }

    /**
     * 退出登录
     */
    @GetMapping("/logout")
    public R<Void> logout(HttpServletRequest request) {
        return R.ok();
    }

    /**
     * 用户注册（手机号+密码）
     * 使用 RegisterGroup 分组校验：注册时密码必填、手机号格式校验
     */
    @PostMapping("/register")
    public R<UserVO> register(@Validated(LoginDTO.RegisterGroup.class) @RequestBody LoginDTO loginDTO) {
        UserVO userVO = userService.registerByPassword(loginDTO.getPhone(), loginDTO.getPassword());
        return R.ok("注册成功", userVO);
    }
}