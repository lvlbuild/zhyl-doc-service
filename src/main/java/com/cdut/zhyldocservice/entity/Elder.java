package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.time.LocalDate;

/**
 * 老人实体类
 * 对应数据库表：elder
 */
@Data
public class Elder {
    
    /**
     * 老人ID（主键）
     */
    private Long elderId;
    
    /**
     * 用户ID（外键，关联user表）
     */
    private Long userId;
    
    /**
     * 姓名
     */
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