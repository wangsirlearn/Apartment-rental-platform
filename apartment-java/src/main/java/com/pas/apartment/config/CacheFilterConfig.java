package com.pas.apartment.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

/**
 * 【简版方案】HTTP 协商缓存（ShallowEtagHeaderFilter）。
 *
 * 与 CacheConfig（主流方案 @Cacheable + Redis）的关系：
 * ┌───────────────────────────────────────────────────────────────┐
 * │ 层级              │ 简版（本文件）     │ 主流（CacheConfig）       │
 * ├───────────────────────────────────────────────────────────────┤
 * │ 省什么            │ 下行带宽（body 不传） │ CPU + DB（SQL 不执行）    │
 * │ 是否执行 SQL      │ ✅ 每次都执行        │ ❌ 缓存命中则不执行      │
 * │ 存储位置          │ 无（纯计算 MD5）    │ Redis                    │
 * │ 失效策略          │ 无（每次重新算）    │ TTL + @CacheEvict       │
 * └───────────────────────────────────────────────────────────────┘
 *
 * 两者叠加后的完整流程：
 *   1) 浏览器 max-age=60 内 → 强缓存命中 → 不发请求（RoomController 的 Cache-Control）
 *   2) 60 秒后 → 请求到服务器 → @Cacheable 查 Redis 命中 → SQL 不执行（CacheConfig）
 *   3) 拿到缓存 body → ShallowEtagHeaderFilter 算 ETag → 比对 If-None-Match → 304（本文件）
 *
 * 效果：主流方案解决了“304 但 SQL 仍跑”的性能浪费，简版方案只负责省带宽。
 *
 * 参考：Spring Framework 官方 ShallowEtagHeaderFilter（“shallow” 指它不阻止请求处理，
 * 只缓存响应体字节算 MD5，省下行不省 CPU）。用 FilterRegistrationBean 限定只拦截房源列表，
 * 避免给带用户身份的详情/收藏等接口误加可缓存语义。
 */
@Configuration
public class CacheFilterConfig {

    @Bean
    public FilterRegistrationBean<ShallowEtagHeaderFilter> roomsEtagFilter() {
        FilterRegistrationBean<ShallowEtagHeaderFilter> bean =
                new FilterRegistrationBean<>(new ShallowEtagHeaderFilter());
        bean.addUrlPatterns("/rooms", "/rooms/recommend");
        bean.setName("roomsEtagFilter");
        return bean;
    }
}
