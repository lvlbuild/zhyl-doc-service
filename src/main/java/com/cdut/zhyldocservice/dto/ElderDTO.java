package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

/**
 * 老人档案请求DTO
 * 用于接收老人档案参数
 */
@Data
public class ElderDTO {
    
    /**
     * 老人ID（编辑时必填）
     */
    private Long elderId;
    
    /**
     * 用户ID（新增时必填）
     */
    private Long userId;
    
    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String name;
    
    /**
     * 性别
     * 0: 女
     * 1: 男
     */
    private Integer gender;
    
    /**
     * 出生日期
     */
    private LocalDate birthDate;
    
    /**
     * 地址
     */
    private String address;
    
    /**
     * 紧急联系人
     */
    private String emergencyContact;
    
    /**
     * 风险等级
     * LOW: 低风险
     * MEDIUM: 中风险
     * HIGH: 高风险
     */
    private String riskLevel;
}