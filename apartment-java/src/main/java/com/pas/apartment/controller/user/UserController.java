package com.pas.apartment.controller.user;

import com.pas.apartment.common.R;
import com.pas.apartment.service.UserService;
import com.pas.apartment.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    public R<UserVO> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserVO userVO = userService.getUserById(userId);
        return R.ok(userVO);
    }

    @PutMapping("/info")
    public R<UserVO> updateUserInfo(@RequestBody UserVO userVO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserVO result = userService.updateUser(userId, userVO);
        return R.ok(result);
    }
}