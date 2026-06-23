package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 医生个人信息响应VO
 * 用于返回医生个人信息
 */
@Data
public class DoctorProfileVO {
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 医生姓名
     */
    private String name;
    
    /**
     * 职称
     */
    private String title;
    
    /**
     * 科室
     */
    private String department;
    
    /**
     * 所属机构
     */
    private String institution;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 账号状态
     * 1: 正常
     * 0: 禁用
     */
    private Integer status;
    
    /**
     * 账号状态描述
     */
    private String statusDesc;
    
    /**
     * 注册时间
     */
    private LocalDateTime createdAt;
}