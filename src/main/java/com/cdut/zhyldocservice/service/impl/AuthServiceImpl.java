package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.LoginDTO;
import com.cdut.zhyldocservice.dto.ResetPasswordDTO;
import com.cdut.zhyldocservice.entity.Doctor;
import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.entity.User;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.DoctorMapper;
import com.cdut.zhyldocservice.mapper.ElderMapper;
import com.cdut.zhyldocservice.mapper.UserMapper;
import com.cdut.zhyldocservice.service.AuthService;
import com.cdut.zhyldocservice.util.JwtUtil;
import com.cdut.zhyldocservice.util.PasswordUtil;
import com.cdut.zhyldocservice.util.RedisUtil;
import com.cdut.zhyldocservice.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 * 实现登录、找回密码等功能
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private DoctorMapper doctorMapper;
    
    @Resource
    private ElderMapper elderMapper;
    
    @Resource
    private JwtUtil jwtUtil;
    
    @Resource
    private PasswordUtil passwordUtil;
    
    @Resource
    private RedisUtil redisUtil;
    
    /**
     * JWT过期时间（从配置文件读取）
     */
    @Value("${jwt.expiration}")
    private Long jwtExpiration;
    
    /**
     * 登录失败次数限制
     */
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    
    /**
     * 账号锁定时间（分钟）
     */
    private static final int LOCK_DURATION_MINUTES = 30;
    
    /**
     * 登录失败次数Redis键前缀
     */
    private static final String LOGIN_ATTEMPTS_PREFIX = "login:attempts:";
    
    /**
     * 账号锁定Redis键前缀
     */
    private static final String ACCOUNT_LOCK_PREFIX = "account:lock:";
    
    /**
     * 图形验证码Redis键前缀
     */
    private static final String CAPTCHA_PREFIX = "captcha:";
    
    /**
     * 短信验证码Redis键前缀
     */
    private static final String SMS_CODE_PREFIX = "sms:code:";
    
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        String username = loginDTO.getUsername();
        String password = loginDTO.getPassword();
        String captchaKey = loginDTO.getCaptchaKey();
        String captchaCode = loginDTO.getCaptchaCode();
        
        // 1. 验证图形验证码
        if (!verifyCaptcha(captchaKey, captchaCode)) {
            throw new BusinessException("验证码错误或已过期");
        }
        
        // 2. 检查账号是否被锁定
        String lockKey = ACCOUNT_LOCK_PREFIX + username;
        if (redisUtil.hasKey(lockKey)) {
            Long remainingTime = redisUtil.getExpire(lockKey);
            throw new BusinessException("账号已被锁定，请" + remainingTime + "秒后再试");
        }
        
        // 3. 根据用户名或手机号查询用户
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            user = userMapper.selectByPhone(username);
        }
        
        // 4. 验证用户是否存在
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        // 5. 验证账号状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        
        // 6. 验证密码
        if (!passwordUtil.matches(password, user.getPasswordHash())) {
            // 记录登录失败次数
            handleLoginFailure(username);
            throw new BusinessException("用户名或密码错误");
        }
        
        // 7. 登录成功，清除失败次数
        clearLoginAttempts(username);
        
        // 8. 生成JWT令牌
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());
        
        // 9. 构建登录响应
        LoginVO loginVO = new LoginVO();
        loginVO.setUserId(user.getUserId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRole(user.getRole());
        loginVO.setToken(token);
        loginVO.setExpiration(jwtExpiration);
        
        // 10. 根据角色获取详细信息
        if ("DOCTOR".equals(user.getRole())) {
            Doctor doctor = doctorMapper.selectByUserId(user.getUserId());
            if (doctor != null) {
                loginVO.setDoctorId(doctor.getDoctorId());
                loginVO.setDoctorName(doctor.getName());
            }
        } else if ("ELDER".equals(user.getRole())) {
            Elder elder = elderMapper.selectByUserId(user.getUserId());
            if (elder != null) {
                loginVO.setElderId(elder.getElderId());
                loginVO.setElderName(elder.getName());
            }
        }
        
        log.info("用户登录成功: {}", username);
        return loginVO;
    }
    
    @Override
    public boolean resetPassword(ResetPasswordDTO resetPasswordDTO) {
        String phone = resetPasswordDTO.getPhone();
        String smsCode = resetPasswordDTO.getSmsCode();
        String newPassword = resetPasswordDTO.getNewPassword();
        String confirmPassword = resetPasswordDTO.getConfirmPassword();
        
        // 1. 验证两次密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        // 2. 验证短信验证码
        if (!verifySmsCode(phone, smsCode)) {
            throw new BusinessException("验证码错误或已过期");
        }
        
        // 3. 根据手机号查询用户
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new BusinessException("该手机号未注册");
        }
        
        // 4. 加密新密码
        String encodedPassword = passwordUtil.encode(newPassword);
        
        // 5. 更新密码
        int rows = userMapper.updatePassword(user.getUserId(), encodedPassword);
        if (rows <= 0) {
            throw new BusinessException("密码重置失败");
        }
        
        log.info("用户密码重置成功: {}", phone);
        return true;
    }
    
    @Override
    public boolean sendSmsCode(String phone) {
        // 生成6位随机验证码
        String code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
        
        // 存储到Redis，有效期5分钟
        String key = SMS_CODE_PREFIX + phone;
        redisUtil.set(key, code, 5, TimeUnit.MINUTES);
        
        // TODO: 调用短信发送接口发送验证码
        // 这里只是模拟发送，实际项目中需要对接短信服务
        log.info("短信验证码已发送: {} -> {}", phone, code);
        
        return true;
    }
    
    @Override
    public boolean verifySmsCode(String phone, String code) {
        String key = SMS_CODE_PREFIX + phone;
        String storedCode = redisUtil.get(key, String.class);
        
        if (storedCode == null) {
            return false;
        }
        
        // 验证成功后删除验证码
        if (storedCode.equals(code)) {
            redisUtil.delete(key);
            return true;
        }
        
        return false;
    }
    
    @Override
    public String generateCaptcha() {
        // 生成唯一标识
        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        
        // 生成4位随机验证码
        String captchaCode = String.valueOf((int) ((Math.random() * 9 + 1) * 1000));
        
        // 存储到Redis，有效期5分钟
        String key = CAPTCHA_PREFIX + captchaKey;
        redisUtil.set(key, captchaCode, 5, TimeUnit.MINUTES);
        
        log.info("图形验证码已生成: {} -> {}", captchaKey, captchaCode);
        return captchaKey;
    }
    
    @Override
    public boolean verifyCaptcha(String captchaKey, String captchaCode) {
        String key = CAPTCHA_PREFIX + captchaKey;
        String storedCode = redisUtil.get(key, String.class);
        
        if (storedCode == null) {
            return false;
        }
        
        // 验证成功后删除验证码
        if (storedCode.equalsIgnoreCase(captchaCode)) {
            redisUtil.delete(key);
            return true;
        }
        
        return false;
    }
    
    /**
     * 处理登录失败
     * @param username 用户名
     */
    private void handleLoginFailure(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_PREFIX + username;
        
        // 增加失败次数
        Long attempts = redisUtil.increment(attemptsKey, 1);
        
        // 设置失败次数过期时间（1小时）
        if (attempts == 1) {
            redisUtil.expire(attemptsKey, 1, TimeUnit.HOURS);
        }
        
        // 检查是否达到最大失败次数
        if (attempts >= MAX_LOGIN_ATTEMPTS) {
            // 锁定账号
            String lockKey = ACCOUNT_LOCK_PREFIX + username;
            redisUtil.set(lockKey, "locked", LOCK_DURATION_MINUTES, TimeUnit.MINUTES);
            
            // 清除失败次数
            redisUtil.delete(attemptsKey);
            
            log.warn("账号已被锁定: {}", username);
        }
    }
    
    /**
     * 清除登录失败次数
     * @param username 用户名
     */
    private void clearLoginAttempts(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_PREFIX + username;
        redisUtil.delete(attemptsKey);
    }
}