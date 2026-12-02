package com.pas.apartment.interceptor;

import com.pas.apartment.common.ForbiddenException;
import com.pas.apartment.common.UnauthorizedException;
import com.pas.apartment.entity.User;
import com.pas.apartment.mapper.UserMapper;
import com.pas.apartment.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

/**
 * JWT认证拦截器
 * 用于验证用户每次请求中的JWT Token,实现接口授权认证
 * 
 * 工作流程:
 * 1. 放行OPTIONS请求(预检请求)
 * 2. 从请求头获取Authorization token
 * 3. 验证token有效性(过期检查)
 * 4. 解析token获取用户ID和角色
 * 5. 校验用户账号状态（Redis缓存 + DB兜底）
 * 6. 将用户信息存入request供后续使用
 * 
 * 使用方式:
 * 在WebMvcConfig中配置,排除公开接口
 *
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /// Redis 中用户状态的缓存 key 前缀
    private static final String USER_STATUS_CACHE_PREFIX = "user:status:";
    /// 用户状态缓存过期时间（秒），5 分钟后重新从 DB 加载
    private static final long USER_STATUS_CACHE_TTL = 300;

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

        // 校验用户账号状态：Redis 缓存优先，减少 DB 查询
        // 当管理员禁用用户后，UserServiceImpl.updateStatus() 会清除该缓存
        checkUserStatus(userId);

        // 存入request属性,Controller可通过request.getAttribute("userId")获取
        request.setAttribute("userId", userId);

        // 解析Token获取角色
        String role = jwtUtil.getRole(token);
        // 存入request属性
        request.setAttribute("role", role);

        return true;
    }

    /**
     * 校验用户账号状态
     * 从 Redis 缓存获取用户状态，缓存未命中时查询数据库并回填缓存
     * 若用户已被禁用（status = 0），则禁止其继续访问
     */
    private void checkUserStatus(Long userId) {
        String cacheKey = USER_STATUS_CACHE_PREFIX + userId;

        // 1. 优先从 Redis 缓存获取用户状态（best-effort：Redis 不可用时视为缓存未命中，降级查库）
        //    参考 RoomServiceImpl 手动缓存的容错处理，DB 才是用户状态的权威来源
        String cachedStatus = null;
        try {
            cachedStatus = redisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {
            // 不打印每请求的 WARN，避免刷屏；降级后仍会走 DB 校验
        }
        if (cachedStatus != null) {
            if ("0".equals(cachedStatus)) {
                throw new ForbiddenException("账号已被禁用");
            }
            return;
        }

        // 2. 缓存未命中，从数据库查询
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new UnauthorizedException("用户不存在");
        }

        // 3. 将状态写入缓存，带 5 分钟过期时间（best-effort：Redis 不可用时忽略写入失败）
        //    管理员更新用户状态时，会主动清除此缓存
        String statusStr = String.valueOf(user.getStatus());
        try {
            redisTemplate.opsForValue().set(cacheKey, statusStr, USER_STATUS_CACHE_TTL, TimeUnit.SECONDS);
        } catch (Exception e) {
            // 忽略：不影响本次鉴权结果
        }

        // 4. 若用户已被禁用，禁止访问
        if (user.getStatus() == 0) {
            throw new ForbiddenException("账号已被禁用");
        }
    }
}