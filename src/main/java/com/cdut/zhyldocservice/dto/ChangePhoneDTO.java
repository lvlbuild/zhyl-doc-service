package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 更换手机号请求DTO
 * 用于接收更换手机号参数
 */
@Data
public class ChangePhoneDTO {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 新手机号
     */
    @NotBlank(message = "新手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String newPhone;
    
    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String smsCode;
}