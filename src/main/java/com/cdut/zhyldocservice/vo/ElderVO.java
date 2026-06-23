package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.time.LocalDate;

/**
 * 老人档案响应VO
 * 用于返回老人档案信息
 */
@Data
public class ElderVO {
    
    /**
     * 老人ID
     */
    private Long elderId;
    
    /**
     * 用户ID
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
     * 性别描述
     */
    private String genderDesc;
    
    /**
     * 出生日期
     */
    private LocalDate birthDate;
    
    /**
     * 年龄
     */
    private Integer age;
    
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
     */
    private String riskLevel;
    
    /**
     * 风险等级描述
     */
    private String riskLevelDesc;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 用户状态
     */
    private Integer status;
    
    /**
     * 最新健康档案ID
     */
    private Long latestRecordId;
}