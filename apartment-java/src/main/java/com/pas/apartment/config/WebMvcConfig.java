package com.pas.apartment.config;

import com.pas.apartment.interceptor.AdminInterceptor;
import com.pas.apartment.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 实现 WebMvcConfigurer 接口，Spring 自动调用
 * 应用启动时，自动加载该类，配置跨域请求和拦截器
 * 
 * 
 * 也可以使用过滤器实现跨域请求和认证拦截
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Override
    // 配置跨域请求允许所有来源、所有方法、所有头、不包含凭证、最大缓存时间 1 小时
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false) //不允许携带凭证(cookie)，因为不需要cookie登录
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/**",
                        "/sms/**",
                        "/rooms",
                        "/rooms/*",
                        "/rooms/recommend",
                        "/apartments",
                        "/apartments/*"
                );

        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**");

        // 安全响应头拦截器：防止 XSS、点击劫持等攻击
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public void afterCompletion(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Object handler, Exception ex) {
                // XSS 防护：启用浏览器内置的 XSS 过滤器，检测到攻击时阻止页面渲染
                response.setHeader("X-XSS-Protection", "1; mode=block");

                // 点击劫持防护：禁止页面被嵌入到 iframe 中
                response.setHeader("X-Frame-Options", "DENY");

                // MIME 类型嗅探防护：强制浏览器使用声明的 Content-Type
                response.setHeader("X-Content-Type-Options", "nosniff");

                // 内容安全策略：限制页面可加载的资源来源
                response.setHeader("Content-Security-Policy", "default-src 'self'");
            }
        }).addPathPatterns("/**");
    }
}
/**
 * 只有拦截器类	不会生效，没被注册
 * 只有 WebMvcConfig	没有拦截逻辑可执行
 * 两者配合	拦截器被注册并按配置工作
 */

/**
 * WebMvcConfig 何时执行？	应用启动时执行一次
 * 拦截器何时执行？	每次请求时执行
 * 谁先执行？	先启动应用，后处理请求
 *
 * [应用启动时]                [每个请求到达时]
 *       ↓                           ↓
 * WebMvcConfig                    请求进来
 * (注册拦截器)                     ↓
 *       ↓                   JwtInterceptor.preHandle()
 *       ↓                           ↓
 * 应用启动完成                  AdminInterceptor.preHandle()
 *       ↓                           ↓
 * ...等待请求...                  Controller 处理
 *                                    ↓
 *                               拦截器 postHandle
 *
 *
 * - WebMvcConfig：启动时配置拦截器，不是处理请求
 * - 拦截器：请求到达时工作，真正拦截检查
 * - 关系：WebMvcConfig 在请求之前配置好拦截器，之后拦截器才能工作
 */