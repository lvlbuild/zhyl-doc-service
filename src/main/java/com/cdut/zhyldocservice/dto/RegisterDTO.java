package com.cdut.zhyldocservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求DTO
 */
@Data
public class RegisterDTO {
    
    /**
     * 用户名（必填，3-30字符，字母数字下划线）
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 30, message = "用户名长度必须在3-30个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]{3,30}$", message = "用户名只能包含字母、数字和下划线")
    private String username;
    
    /**
     * 密码（必填，8-30字符，需包含大小写字母和数字）
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 30, message = "密码长度必须在8-30个字符之间")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,30}$", message = "密码必须包含大小写字母和数字")
    private String password;
    
    /**
     * 确认密码（必填，需与password一致）
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    
    /**
     * 手机号（必填，11位手机号）
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    /**
     * 医生姓名（必填）
     */
    @NotBlank(message = "姓名不能为空")
    @Size(min = 2, max = 50, message = "姓名长度必须在2-50个字符之间")
    private String name;
    
    /**
     * 短信验证码（必填，注册时需要验证手机号）
     */
    @NotBlank(message = "短信验证码不能为空")
    private String smsCode;
    
    /**
     * 用户角色（可选，默认DOCTOR）
     */
    private String role = "DOCTOR";
}
