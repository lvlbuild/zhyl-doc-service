package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.LoginDTO;
import com.cdut.zhyldocservice.dto.RegisterDTO;
import com.cdut.zhyldocservice.dto.ResetPasswordDTO;
import com.cdut.zhyldocservice.vo.LoginVO;
import com.cdut.zhyldocservice.vo.RegisterVO;

import java.util.Map;

/**
 * 认证服务接口
 * 提供登录、找回密码等功能
 */
public interface AuthService {
    
    /**
     * 用户登录
     * @param loginDTO 登录参数
     * @return 登录结果
     */
    LoginVO login(LoginDTO loginDTO);
    
    /**
     * 找回密码
     * @param resetPasswordDTO 找回密码参数
     * @return 是否成功
     */
    boolean resetPassword(ResetPasswordDTO resetPasswordDTO);
    
    /**
     * 发送短信验证码
     * @param phone 手机号
     * @return 是否成功
     */
    boolean sendSmsCode(String phone);
    
    /**
     * 验证短信验证码
     * @param phone 手机号
     * @param code 验证码
     * @return 是否验证成功
     */
    boolean verifySmsCode(String phone, String code);
    
    /**
     * 生成图形验证码
     * @return 包含 captchaKey（唯一标识）和 captchaImage（base64图片）的Map
     */
    Map<String, String> generateCaptcha();
    
    /**
     * 验证图形验证码
     * @param captchaKey 验证码唯一标识
     * @param captchaCode 验证码
     * @return 是否验证成功
     */
    boolean verifyCaptcha(String captchaKey, String captchaCode);
    
    /**
     * 用户注册
     * @param registerDTO 注册参数
     * @return 注册结果（含自动登录Token）
     */
    RegisterVO register(RegisterDTO registerDTO);
}
