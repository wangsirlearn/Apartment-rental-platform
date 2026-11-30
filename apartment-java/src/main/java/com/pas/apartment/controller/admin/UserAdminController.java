package com.pas.apartment.controller.admin;

import com.pas.apartment.common.PageResult;
import com.pas.apartment.common.R;
import com.pas.apartment.dto.UserStatusDTO;
import com.pas.apartment.entity.User;
import com.pas.apartment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/admin/users")
public class UserAdminController {

    @Autowired
    private UserService userService;

    @GetMapping
    public R<PageResult<User>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int pageSize) {
        PageResult<User> result = userService.getAdminList(page, pageSize);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<User> getDetail(@PathVariable Long id) {
        User user = userService.getById(id);
        return R.ok(user);
    }

    @PutMapping("/{id}/status")
    /**
     * 请求体会自动转换为 UserStatusDTO 对象
     * 
     * fetch('http://localhost:8080/admin/users/123/status', {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer eyJhbGciOiJIUzI1NiJ9...'  // 管理员Token
            },
            body: JSON.stringify({
                status: 0   // 0=禁用, 1=启用
            })
        })
        body会自动转换为 UserStatusDTO 对象
     */
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody UserStatusDTO dto) {
        userService.updateStatus(id, dto.getStatus());
        return R.ok();
    }
}

