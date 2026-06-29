package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.LoginDTO;
import com.cdut.zhyldocservice.dto.RegisterDTO;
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
import com.cdut.zhyldocservice.vo.RegisterVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.util.*;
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
        
        // 1.5. 校验密码复杂度
        if (newPassword.length() < 8 || !newPassword.matches(".*[A-Z].*") || 
            !newPassword.matches(".*[a-z].*") || !newPassword.matches(".*\\d.*")) {
            throw new BusinessException("密码至少8位，且包含大小写字母和数字");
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
        // 生成6位随机验证码（使用SecureRandom替代Math.random()）
        SecureRandom secureRandom = new SecureRandom();
        String code = String.valueOf(secureRandom.nextInt(900000) + 100000);
        
        // 存储到Redis，有效期5分钟
        String key = SMS_CODE_PREFIX + phone;
        redisUtil.set(key, code, 5, TimeUnit.MINUTES);
        
        // TODO: 调用短信发送接口发送验证码
        // 这里只是模拟发送，实际项目中需要对接短信服务
        // 【安全修复】不再将验证码明文打印到日志
        log.info("短信验证码已发送: {}", phone);
        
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
    public Map<String, String> generateCaptcha() {
        // 生成唯一标识
        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        
        // 生成4位随机验证码（使用SecureRandom替代Math.random()防止可预测）
        SecureRandom secureRandom = new SecureRandom();
        String captchaCode = String.valueOf(secureRandom.nextInt(9000) + 1000);
        
        // 存储到Redis，有效期5分钟
        String key = CAPTCHA_PREFIX + captchaKey;
        redisUtil.set(key, captchaCode, 5, TimeUnit.MINUTES);
        
        // 生成验证码图片
        String base64Image = generateCaptchaImage(captchaCode);
        
        // 【安全修复】不再将验证码明文打印到日志
        log.info("图形验证码已生成: key={}", captchaKey);
        
        Map<String, String> result = new HashMap<>();
        result.put("captchaKey", captchaKey);
        result.put("captchaImage", base64Image);
        return result;
    }
    
    /**
     * 生成验证码图片并转为 base64 字符串
     * @param captchaCode 验证码文本
     * @return base64 编码的图片字符串（含 data:image/png;base64, 前缀）
     */
    private String generateCaptchaImage(String captchaCode) {
        int width = 120;
        int height = 40;
        
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        
        // 开启抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // 填充背景色（浅灰色）
        g.setColor(new Color(240, 240, 240));
        g.fillRect(0, 0, width, height);
        
        // 绘制干扰线
        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            g.drawLine(x1, y1, x2, y2);
        }
        
        // 绘制干扰点
        for (int i = 0; i < 30; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            g.fillOval(x, y, 2, 2);
        }
        
        // 绘制验证码字符
        g.setFont(new Font("Arial", Font.BOLD, 28));
        for (int i = 0; i < captchaCode.length(); i++) {
            g.setColor(new Color(random.nextInt(100), random.nextInt(100), random.nextInt(100) + 50));
            // 添加随机旋转
            double theta = Math.toRadians(random.nextInt(30) - 15);
            int x = 10 + i * 25;
            int y = 28 + random.nextInt(6) - 3;
            g.rotate(theta, x, y);
            g.drawString(String.valueOf(captchaCode.charAt(i)), x, y);
            g.rotate(-theta, x, y);
        }
        
        g.dispose();
        
        // 转为 base64
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            byte[] bytes = baos.toByteArray();
            String base64 = Base64.getEncoder().encodeToString(bytes);
            return "data:image/png;base64," + base64;
        } catch (Exception e) {
            log.error("生成验证码图片失败", e);
            return "";
        }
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
    
    @Override
    public RegisterVO register(RegisterDTO registerDTO) {
        String username = registerDTO.getUsername();
        String password = registerDTO.getPassword();
        String confirmPassword = registerDTO.getConfirmPassword();
        String phone = registerDTO.getPhone();
        String name = registerDTO.getName();
        String role = registerDTO.getRole();
        
        // 1. 校验两次密码是否一致
        if (!password.equals(confirmPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        // 2. 校验密码复杂度：至少8位，包含大小写字母和数字
        if (password.length() < 8 || !password.matches(".*[A-Z].*") || 
            !password.matches(".*[a-z].*") || !password.matches(".*\\d.*")) {
            throw new BusinessException("密码至少8位，且包含大小写字母和数字");
        }
        
        // 3. 校验短信验证码
        if (registerDTO.getSmsCode() == null || registerDTO.getSmsCode().isEmpty()) {
            throw new BusinessException("请输入短信验证码");
        }
        if (!verifySmsCode(phone, registerDTO.getSmsCode())) {
            throw new BusinessException("验证码错误或已过期");
        }
        
        // 4. 检查用户名是否已存在
        if (userMapper.countByUsername(username) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        // 5. 检查手机号是否已被绑定
        if (userMapper.selectByPhone(phone) != null) {
            throw new BusinessException("该手机号已被其他账号绑定");
        }
        
        // 6. 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordUtil.encode(password));
        user.setRole(role != null ? role : "DOCTOR");
        user.setPhone(phone);
        user.setStatus(1);
        user.setCreatedAt(java.time.LocalDateTime.now());
        
        int userRows = userMapper.insert(user);
        if (userRows <= 0) {
            throw new BusinessException("注册失败，请稍后重试");
        }
        
        // 7. 如果是医生角色，创建医生档案
        Long doctorId = null;
        String doctorName = null;
        if ("DOCTOR".equals(user.getRole())) {
            Doctor doctor = new Doctor();
            doctor.setUserId(user.getUserId());
            doctor.setName(name);
            int doctorRows = doctorMapper.insert(doctor);
            if (doctorRows <= 0) {
                throw new BusinessException("创建医生档案失败");
            }
            doctorId = doctor.getDoctorId();
            doctorName = doctor.getName();
        }
        
        // 8. 生成JWT令牌（注册成功后自动登录）
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());
        
        // 9. 构建注册响应
        RegisterVO registerVO = new RegisterVO();
        registerVO.setUserId(user.getUserId());
        registerVO.setUsername(user.getUsername());
        registerVO.setRole(user.getRole());
        registerVO.setToken(token);
        registerVO.setExpiration(jwtExpiration);
        registerVO.setDoctorId(doctorId);
        registerVO.setDoctorName(doctorName);
        
        log.info("用户注册成功: {}", username);
        return registerVO;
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