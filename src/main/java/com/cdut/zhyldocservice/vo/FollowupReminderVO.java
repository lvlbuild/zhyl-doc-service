package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.util.List;

/**
 * 随访提醒VO
 * 用于返回待办随访任务
 */
@Data
public class FollowupReminderVO {
    
    /**
     * 计划ID
     */
    private Long planId;
    
    /**
     * 老人ID
     */
    private Long elderId;
    
    /**
     * 老人姓名
     */
    private String elderName;
    
    /**
     * 老人联系电话
     */
    private String elderPhone;
    
    /**
     * 随访类型
     */
    private String planType;
    
    /**
     * 随访频率
     */
    private String frequency;
    
    /**
     * 计划结束日期
     */
    private String endDate;
    
    /**
     * 距离到期天数
     */
    private Integer daysUntilExpiry;
    
    /**
     * 提醒消息
     */
    private String reminderMessage;
}