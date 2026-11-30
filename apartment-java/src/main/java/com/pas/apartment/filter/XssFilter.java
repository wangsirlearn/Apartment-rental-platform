package com.pas.apartment.filter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * XSS 防护过滤器
 *
 * 作用：对所有入站请求进行包装，自动转义参数中的 HTML 特殊字符
 * 执行位置：在 DispatcherServlet 之前（Servlet Filter 链）
 * 执行时机：每个请求只执行一次（继承 OncePerRequestFilter）
 */
@Component
@Order(1)   // 高优先级，确保在其他 Filter/Interceptor 之前执行
public class XssFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 用包装后的 Request 替换原始 Request，后续所有代码拿到的都是转义后的参数
        filterChain.doFilter(new XssHttpServletRequestWrapper(request), response);
    }
}
