package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求DTO
 * 用于接收登录参数
 */
@Data
public class LoginDTO {
    
    /**
     * 用户名或手机号
     */
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 图形验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String captchaCode;
    
    /**
     * 验证码唯一标识（Redis中存储的key）
     */
    @NotBlank(message = "验证码标识不能为空")
    private String captchaKey;
    
    /**
     * 是否记住登录
     */
    private Boolean rememberMe;
}