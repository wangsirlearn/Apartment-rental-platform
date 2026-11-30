package com.pas.apartment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.cache.CacheManager;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Spring Cache 声明式缓存配置（主流方案，与 CacheFilterConfig 的 ShallowEtagHeaderFilter 简版方案共存对比）。
 *
 * 参考：RoomServiceImpl.getRoomDetail 中已有的手动 Redis 缓存（redisTemplateTrue.opsForValue().set + TTL），
 * 本配置将其升级为 @Cacheable 声明式，统一管理 TTL、key 序列化、缓存名。
 *
 * 两层缓存各自职责：
 *   - 本配置（@Cacheable + Redis）：服务端方法级缓存，命中时 SQL 不执行，省 CPU + DB 负载
 *   - CacheFilterConfig（ShallowEtagHeaderFilter）：HTTP 协商缓存，省下行带宽（不省 SQL）
 *   - RoomController（Cache-Control: max-age=60）：浏览器强缓存，max-age 内请求不到服务器
 *
 * 三者叠加效果：60秒内浏览器不发请求 → 60秒后请求到服务器 → @Cacheable 命中 Redis → SQL 不跑 →
 * ShallowEtagHeaderFilter 拿缓存 body 算 ETag → 304 → 省带宽。
 */
@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 默认配置：60秒 TTL（适合房源列表这类读多写少、允许短暂不一致的数据）
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(60))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();

        // 按缓存名分别配置 TTL
        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        // roomList：房源列表查询结果，60 秒（与 HTTP Cache-Control max-age 对齐）
        cacheConfigs.put("roomList", defaultConfig.entryTtl(Duration.ofSeconds(60)));
        // roomRecommend：推荐房源，120 秒（变化频率更低）
        cacheConfigs.put("roomRecommend", defaultConfig.entryTtl(Duration.ofSeconds(120)));

        return RedisCacheManager.builder(RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory))
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }

    /**
     * 自定义 Key 生成器：将方法参数拼接为缓存 key（适合 getRoomList 这种多参数查询方法）。
     * 参考 SimpleKeyGenerator，但用 ":" 分隔便于 Redis 中查看和管理。
     */
    @Bean
    public KeyGenerator roomListKeyGenerator() {
        return (target, method, params) -> {
            StringBuilder sb = new StringBuilder();
            sb.append(method.getName()).append(":");
            for (Object param : params) {
                sb.append(param == null ? "null" : param.toString()).append(":");
            }
            return sb.toString();
        };
    }
}
