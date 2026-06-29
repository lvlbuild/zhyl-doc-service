package com.cdut.zhyldocservice.entity;

import lombok.Data;

/**
 * 医生实体类
 * 对应数据库表：doctor
 */
@Data
public class Doctor {
    
    /**
     * 医生ID（主键）
     */
    private Long doctorId;
    
    /**
     * 用户ID（外键，关联user表）
     */
    private Long userId;
    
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
     * 头像URL
     */
    private String avatar;
}
