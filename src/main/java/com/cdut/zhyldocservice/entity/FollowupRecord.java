package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 随访记录实体类
 * 对应数据库表：followup_record
 */
@Data
public class FollowupRecord {
    
    /**
     * 记录ID（主键）
     */
    private Long recordId;
    
    /**
     * 随访计划ID（外键，关联followup_plan表）
     */
    private Long planId;
    
    /**
     * 老人ID（外键，关联elder表）
     */
    private Long elderId;
    
    /**
     * 医生ID（外键，关联doctor表）
     */
    private Long doctorId;
    
    /**
     * 随访内容
     */
    private String content;
    
    /**
     * 随访结果
     */
    private String result;
    
    /**
     * 随访时间
     */
    private LocalDateTime followupTime;
}