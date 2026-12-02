package com.pas.apartment.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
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

    private static final Logger log = LoggerFactory.getLogger(CacheConfig.class);

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // Redis 不可用时降级为本地内存缓存，避免 @Cacheable 直接抛 RedisConnectionFailureException。
        // 参考 RoomServiceImpl.warmUpRecommendCache 的容错思路（Redis 挂了不影响主流程）。
        // 注意：此为启动时一次性探测，恢复 Redis 后需重启应用才会切回 RedisCacheManager。
        if (!isRedisAvailable(connectionFactory)) {
            log.warn("Redis 不可用，@Cacheable 降级为本地内存缓存(roomList/roomRecommend)；恢复 Redis 后请重启应用");
            return new ConcurrentMapCacheManager("roomList", "roomRecommend");
        }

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
     * 启动时探测 Redis 是否可用（执行一次 PING）。连不上或超时都视为不可用。
     */
    private boolean isRedisAvailable(RedisConnectionFactory connectionFactory) {
        try (RedisConnection connection = connectionFactory.getConnection()) {
            // RedisConnection.ping() 返回 String("PONG") 而非 boolean，故比较状态值
            return "PONG".equals(connection.ping());
        } catch (Exception e) {
            log.warn("探测 Redis 连接失败: {}", e.getMessage());
            return false;
        }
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
