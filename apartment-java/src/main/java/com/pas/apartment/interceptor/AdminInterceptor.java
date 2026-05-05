package com.pas.apartment.interceptor;

import com.pas.apartment.common.ForbiddenException;
import com.pas.apartment.constant.Role;
import com.pas.apartment.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String role = jwtUtil.getRole(token);
        if (!Role.ADMIN.equals(role)) {
            throw new ForbiddenException("无权限访问");
        }
        return true;
    }
}