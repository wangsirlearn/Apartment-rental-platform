package com.pas.apartment.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration

/**
 * 引入 spring-boot-starter-data-redis 后，Spring Boot 自动配置已经提供了：
 * Bean	类型	是否自动提供
 * RedisConnectionFactory	连接工厂	✅ 自动
 * RedisTemplate<String, Object>	对象序列化	✅ 自动
 * StringRedisTemplate	字符串操作	✅ 自动
 *
 * 但是默认 RedisTemplate 难用、乱码、不能存对象；
 * 加 @Configuration 自定义配置，
 * 让 RedisTemplate 支持 JSON、不乱码、能存对象
 */
/**
 * 该项目中使用StringRedisTemplate就可以了，不需要使用RedisTemplate
 */
public class RedisConfig {

    /// /在配置类中定义 RedisTemplate  让 RedisTemplate 支持 JSON、不乱码、能存对象
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer<>(Object.class);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
        jackson2JsonRedisSerializer.setObjectMapper(objectMapper);

        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();

        template.setKeySerializer(stringRedisSerializer);
        template.setHashKeySerializer(stringRedisSerializer);
        template.setValueSerializer(jackson2JsonRedisSerializer);
        template.setHashValueSerializer(jackson2JsonRedisSerializer);
        template.afterPropertiesSet();
        return template;
    }
    /// 使用的是 StringRedisTemplate
    /**
     * StringRedisTemplate
     * 只支持字符串
     * 自动字符串序列化
     * 简单
     * 轻量，更快
     *
     *
     * StringRedisTemplate 的"自动"指的是
     * // StringRedisTemplate 只接受 String 类型
     * redisTemplate.opsForValue().set("key", "value");  // 直接存字符串，可以
     * // 如果你想存对象，必须手动转
     * redisTemplate.opsForValue().set("key", JSON.toJSONString(obj));  // 手动转
     * "自动" 的含义：
     * - 只能接受 String 类型
     * - 不需要像 RedisTemplate 那样配置 Jackson 序列化器
     * - 直接存 String 即可，不需要额外配置
     * 仍然需要手动的情况：
     * - 如果要存对象 → 手动 JSON.toJSONString(obj)
     * - 如果要取对象 → 手动 JSON.parseObject(str, clazz)
     * @param factory
     * @return
     */

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        StringRedisTemplate template = new StringRedisTemplate(factory);
        return template;
    }
}
/**
 * 方式	序列化方式	需要 Serializable？
 * JSON 字符串 (StringRedisTemplate)	JSON.toJSONString()	❌ 不需要
 * Jackson/RedisTemplate	Jackson2JsonRedisSerializer	❌ 不需要
 * Java 原生序列化	ObjectOutputStream	✅ 需要
 *
 *  JSON 序列化 不需要继承 Serializable
 * 手动 JSON 序列化（StringRedisTemplate） JSON.toJSONString() 字符串自动，对象存 JSON 字符串要手动转换
 * 适合理解底层原理：自己把对象转 JSON，存 Redis；取出来再转对象
 * 自动 JSON 序列化（RedisTemplate） Jackson2JsonRedisSerializer配置文件
 * 这是企业开发标准用法：通过 RedisConfig 配置 Jackson 自动序列化，不用手动转 JSON，直接存对象！
 *
 * JDK 原生序列化	 需要继承 Serializable
 */

/**
 * Serializable 到底是干嘛的？
 * 它是 Java 语言的「私有接口」
 * 专门给 JDK 原生序列化 用的，只服务于 Java 自己。
 * 唯一作用
 * 告诉 JVM：
 * 这个对象可以被你转换成 Java 专用的二进制字节流
 * 使用场景
 * 只有用 Java 原生的 ObjectOutputStream 做序列化时，才强制要求实现它。
 * 产物
 * 一串乱码二进制，只能 Java 识别，别的语言（Python/JS/Go）都看不懂
 */

/**
 * 模板	存储类型	Jackson 用法	Fastjson 用法	你的项目推荐
 * StringRedisTemplate	纯字符串	手动调用 writeValueAsString	手动调用 toJSONString	二选一
 * 配置后的 RedisTemplate	对象 / 任意类型	自动调用，无需手写代码	不推荐使用	✅ 首选这个
 */
/**
 * 一、StringRedisTemplate（value = 字符串）
 * 规则：只能存字符串 → 必须手动把对象转 JSON✅ Jackson 和 Fastjson 都可以用，任选其一
 * 1. 用 Jackson 手动序列化（Spring 内置）
 * java
 *
 * @Autowired
 * private StringRedisTemplate stringRedisTemplate;
 * private final ObjectMapper mapper = new ObjectMapper();
 *
 * // 存：手动序列化对象 → JSON
 * String json = mapper.writeValueAsString(history);
 * stringRedisTemplate.opsForValue().set("key", json);
 *
 * // 取：手动反序列化 JSON → 对象
 * String redisJson = stringRedisTemplate.opsForValue().get("key");
 * BrowseHistory h = mapper.readValue(redisJson, BrowseHistory.class);
 * 2. 用 Fastjson 手动序列化（代码更短）
 * java
 *
 * @Autowired
 * private StringRedisTemplate stringRedisTemplate;
 *
 * // 存
 * String json = JSON.toJSONString(history);
 * stringRedisTemplate.opsForValue().set("key", json);
 *
 * // 取
 * String redisJson = stringRedisTemplate.opsForValue().get("key");
 * BrowseHistory h = JSON.parseObject(redisJson, BrowseHistory.class);
 * 二、RedisTemplate（你项目配置版，自动 JSON 序列化）
 * 你写了 RedisConfig → 底层已经集成 Jackson✅ 完全不用手动调用 writeValueAsString /toJSONString✅ 直接存对象，自动序列化
 * 用法（零 JSON 代码，最优雅）
 * java
 * 运行
 * @Autowired
 * private RedisTemplate<String, Object> redisTemplate;
 *
 * // 存：直接丢对象 → 底层自动用Jackson序列化
 * redisTemplate.opsForValue().set("key", history);
 *
 * // 取：直接强转 → 底层自动用Jackson反序列化
 * BrowseHistory h = (BrowseHistory) redisTemplate.opsForValue().get("key");
 * ❌ 能不能给它用 Fastjson？
 * 能，但完全没必要：
 * 你已经配置好了 Jackson
 * 修改 RedisTemplate 为 Fastjson 反而增加工作量
 * 企业标准就是用 Spring 内置的 Jackson
 */