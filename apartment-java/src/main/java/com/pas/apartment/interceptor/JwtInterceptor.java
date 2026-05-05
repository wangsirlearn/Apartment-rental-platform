package com.pas.apartment.interceptor;

import com.pas.apartment.common.UnauthorizedException;
import com.pas.apartment.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT认证拦截器
 * 用于验证用户请求中的JWT Token,实现接口授权认证
 * 
 * 工作流程:
 * 1. 放行OPTIONS请求(预检请求)
 * 2. 从请求头获取Authorization token
 * 3. 验证token有效性(过期检查)
 * 4. 解析token获取用户ID和角色
 * 5. 将用户信息存入request供后续使用
 * 
 * 使用方式:
 * 在WebMvcConfig中配置,排除公开接口
 *
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 请求前置处理
     * 验证JWT Token并提取用户信息
     * 
     * @param request HTTP请求
     * @param response HTTP响应
     * @param handler 处理器
     * @return true继续执行,false终止请求
     * @throws Exception 认证失败抛出UnauthorizedException
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS预检请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 从请求头获取Token
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            throw new UnauthorizedException("未提供认证令牌");
        }

        // 去除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 检查Token是否过期
        if (jwtUtil.isTokenExpired(token)) {
            throw new UnauthorizedException("认证令牌已过期");
        }

        // 解析Token获取用户ID
        Long userId = jwtUtil.getUserId(token);
        // 存入request属性,Controller可通过request.getAttribute("userId")获取
        request.setAttribute("userId", userId);

        // 解析Token获取角色
        String role = jwtUtil.getRole(token);
        // 存入request属性
        request.setAttribute("role", role);

        return true;
    }
}