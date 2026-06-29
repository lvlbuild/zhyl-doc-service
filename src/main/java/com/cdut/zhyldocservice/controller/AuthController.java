package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.dto.LoginDTO;
import com.cdut.zhyldocservice.dto.RegisterDTO;
import com.cdut.zhyldocservice.dto.ResetPasswordDTO;
import com.cdut.zhyldocservice.service.AuthService;
import com.cdut.zhyldocservice.util.Result;
import com.cdut.zhyldocservice.vo.LoginVO;
import com.cdut.zhyldocservice.vo.RegisterVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Map;

/**
 * 认证控制器
 * 处理登录、找回密码等请求
 */
@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Resource
    private AuthService authService;
    
    /**
     * 用户登录
     * @param loginDTO 登录参数
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success(loginVO);
    }
    
    /**
     * 用户注册
     * @param registerDTO 注册参数
     * @return 注册结果（含自动登录Token）
     */
    @PostMapping("/register")
    public Result<RegisterVO> register(@Valid @RequestBody RegisterDTO registerDTO) {
        RegisterVO registerVO = authService.register(registerDTO);
        return Result.success(registerVO);
    }
    
    /**
     * 找回密码
     * @param resetPasswordDTO 找回密码参数
     * @return 是否成功
     */
    @PostMapping("/reset-password")
    public Result<Boolean> resetPassword(@Valid @RequestBody ResetPasswordDTO resetPasswordDTO) {
        boolean result = authService.resetPassword(resetPasswordDTO);
        return Result.success(result);
    }
    
    /**
     * 发送短信验证码
     * @param phone 手机号
     * @return 是否成功
     */
    @PostMapping("/send-sms-code")
    public Result<Boolean> sendSmsCode(@RequestParam String phone) {
        boolean result = authService.sendSmsCode(phone);
        return Result.success(result);
    }
    
    /**
     * 生成图形验证码
     * @return 验证码唯一标识及 base64 图片
     */
    @GetMapping("/captcha")
    public Result<Map<String, String>> generateCaptcha() {
        Map<String, String> data = authService.generateCaptcha();
        return Result.success(data);
    }
    
    /**
     * 验证图形验证码
     * @param captchaKey 验证码唯一标识
     * @param captchaCode 验证码
     * @return 是否验证成功
     */
    @PostMapping("/verify-captcha")
    public Result<Boolean> verifyCaptcha(@RequestParam String captchaKey, @RequestParam String captchaCode) {
        boolean result = authService.verifyCaptcha(captchaKey, captchaCode);
        return Result.success(result);
    }
}
