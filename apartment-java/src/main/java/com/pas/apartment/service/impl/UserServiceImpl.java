package com.pas.apartment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pas.apartment.common.BusinessException;
import com.pas.apartment.common.NotFoundException;
import com.pas.apartment.common.PageResult;
import com.pas.apartment.constant.BusinessCode;
import com.pas.apartment.dto.LoginDTO;
import com.pas.apartment.entity.User;
import com.pas.apartment.mapper.UserMapper;
import com.pas.apartment.service.SmsCodeService;
import com.pas.apartment.service.UserService;
import com.pas.apartment.utils.JwtUtil;
import com.pas.apartment.vo.LoginVO;
import com.pas.apartment.vo.UserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.util.Date;

/**
 * 用户Service实现类
 * 负责用户注册、登录、验证码等业务逻辑
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SmsCodeService smsCodeService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        String phone = loginDTO.getPhone();
        String code = loginDTO.getCode();

        // 判断是验证码登录还是密码登录
        if (loginDTO.getPassword() != null && !loginDTO.getPassword().isEmpty()) {
            return loginByPassword(phone, loginDTO.getPassword());
        } else {
            return loginByCode(phone, code);
        }
    }

    private LoginVO loginByPassword(String phone, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new BusinessException(BusinessCode.PHONE_NOT_EXISTS, "用户不存在");
        }

        String dbPwd = user.getPassword();
        /**
         * 【旧代码】使用 MD5 加密后比对：
         *   boolean passwordValid = dbPwd != null && dbPwd.equals(encryptPassword(password));
         * 【修复】使用 matchesPassword()，先用 BCrypt 尝试匹配，失败后兼容旧 MD5 格式
         */
        boolean passwordValid = dbPwd != null && matchesPassword(password, dbPwd);
        
        if (!passwordValid) {
            throw new BusinessException(BusinessCode.INVALID_CODE, "密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(BusinessCode.FORBIDDEN, "账号已被禁用");
        }

        user.setLastLoginTime(new Date());
        userMapper.updateById(user);

        String role = user.getRole() != null ? user.getRole() : "USER";
        String token = jwtUtil.generateToken(user.getId(), role);
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setPhone(user.getPhone());
        loginVO.setNickname(user.getNickname());
        loginVO.setRole(role);
        return loginVO;
    }

    private LoginVO loginByCode(String phone, String code) {
        boolean valid = smsCodeService.verifyCode(phone, code);
        if (!valid) {
            throw new BusinessException(BusinessCode.INVALID_CODE, "验证码错误");
        }

        User user = getOrCreateUser(phone);

        user.setLastLoginTime(new Date());
        userMapper.updateById(user);

        String role = user.getRole() != null ? user.getRole() : "USER";
        String token = jwtUtil.generateToken(user.getId(), role);

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setPhone(user.getPhone());
        loginVO.setNickname(user.getNickname());
        loginVO.setRole(role);
        return loginVO;
    }

    /// ── 密码加密方法 ──
    /// 【旧代码】MD5 + 固定盐值 "pas_apartment"
    ///   return DigestUtils.md5DigestAsHex((password + "pas_apartment").getBytes());
    /// MD5 已被破解，固定盐值无法抵抗彩虹表和暴力破解。
    /// 【修复】使用 BCrypt，每次加密自动生成随机盐，计算成本可配置。
    /// 需要 pom.xml 中添加 spring-boot-starter-security 依赖。
    /// ============================================================
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private String encryptPassword(String password) {
        return passwordEncoder.encode(password);
    }

    private boolean matchesPassword(String rawPassword, String encodedPassword) {
        // 兼容旧数据：检测是否为 BCrypt 格式
        if (encodedPassword != null && encodedPassword.startsWith("$2a$")) {
            return passwordEncoder.matches(rawPassword, encodedPassword);
        }
        // 旧 MD5 格式兼容（迁移期间）
        String md5Password = DigestUtils.md5DigestAsHex((rawPassword + "pas_apartment").getBytes());
        return encodedPassword != null && encodedPassword.equals(md5Password);
    }

    private User getOrCreateUser(String phone) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(7));
            user.setStatus(1);
            userMapper.insert(user);
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(BusinessCode.FORBIDDEN, "账号已被禁用");
        }

        return user;
    }

    @Override
    @Transactional
    public UserVO registerByPassword(String phone, String password) {
        // 1. 校验手机号是否已注册
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        User existUser = userMapper.selectOne(wrapper);
        if (existUser != null) {
            throw new BusinessException(BusinessCode.PHONE_EXISTS, "手机号已注册");
        }

        // 2. 创建用户
        User user = new User();
        user.setPhone(phone);
        user.setPassword(encryptPassword(password));
        user.setNickname("用户" + phone.substring(7));
        user.setStatus(1);
        user.setRole("USER");
        user.setCreateTime(new Date());
        userMapper.insert(user);

        // 3. 返回注册后的用户信息（不含密码）
        return getUserById(user.getId());
    }

    @Override
    public UserVO getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new NotFoundException("用户不存在");
        }

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public UserVO updateUser(Long userId, UserVO userVO) {
        User user = new User();
        BeanUtils.copyProperties(userVO, user);
        user.setId(userId);
        userMapper.updateById(user);

        return getUserById(userId);
    }

    @Override
    public PageResult<User> getAdminList(int page, int pageSize) {
        com.baomidou.mybatisplus.core.metadata.IPage<User> pageResult = userMapper.selectPage(
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, pageSize),
            new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime));
        
        return new PageResult<>(
            pageResult.getRecords(),
            pageResult.getTotal(),
            page,
            pageSize
        );
    }

    @Override
    public User getById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    public void updateStatus(Long userId, Integer status) {
        User user = new User();
        user.setId(userId);
        user.setStatus(status);
        user.setUpdateTime(new Date());
        userMapper.updateById(user);

        // 清除该用户在 Redis 中的状态缓存
        // JwtInterceptor 下次请求时将重新从数据库加载最新状态
        // best-effort：Redis 不可用时忽略失效失败（DB 已更新，缓存本就不存在），参考 JwtInterceptor 的容错降级
        try {
            redisTemplate.delete("user:status:" + userId);
        } catch (Exception e) {
            log.warn("清除用户状态缓存失败，忽略: userId={}, err={}", userId, e.getMessage());
        }
    }
}