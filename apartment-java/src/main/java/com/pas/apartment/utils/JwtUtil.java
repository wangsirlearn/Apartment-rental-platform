package com.pas.apartment.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-time}")
    /**
     * 这是 Spring 框架的 @Value 注解，用于从配置文件（如 application.properties 或 application.yml）中读取属性值。
     * - @Value("${jwt.secret}") - 注入配置属性 jwt.secret 的值到 secret 字段
     * - @Value("${jwt.expire-time}") - 注入配置属性 jwt.expire-time 的值到 expireTime 字段
     * 通常在 application.properties 中这样配置：
     * jwt.secret=your-secret-key
     * jwt.expire-time=3600000
     * 这样 Spring 会自动将配置值注入到对应字段中
     */
    private long expireTime;

    /**
     * 核心问题是 @Value 不能直接注入静态字段，只能注入非静态字段。
     * 所以需要依赖注入来使用
     */
    public String generateToken(Long userId, String role) {
        Date expiration = new Date(System.currentTimeMillis() + expireTime);
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);

        /**
         * Header.Payload.Signature 格式生成 JWT 令牌
         * - Header：JWT 令牌头，包含 JWT 的 alg（算法）、typ（类型）和 kid（密钥 ID）字段。
         * - Payload：JWT 令牌有效载荷，包含 JWT 的实际数据，通常包含用户信息。
         * - Signature：JWT 令牌签名，使用算法和密钥对有效载荷进行签名，确保令牌的完整性和真实性。
         */
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(String.valueOf(userId))
                .setIssuedAt(new Date())
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    /**
     * parseToken() 返回的是 Claims 对象 ——即 JWT 的 Payload（载荷）部分 ，
     * 里面存放了生成 Token 时写入的自定义数据
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    public String getRole(String token) {
        Claims claims = parseToken(token);
        return (String) claims.get("role");
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}