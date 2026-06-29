package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 找回密码请求DTO
 * 用于接收找回密码参数
 */
@Data
public class ResetPasswordDTO {
    
    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    /**
     * 短信验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String smsCode;
    
    /**
     * 新密码（8-30字符，需包含大小写字母和数字）
     */
    @NotBlank(message = "新密码不能为空")
    @jakarta.validation.constraints.Size(min = 8, max = 30, message = "密码长度必须在8-30个字符之间")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,30}$", message = "密码必须包含大小写字母和数字")
    private String newPassword;
    
    /**
     * 确认密码
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}