package com.cdut.zhyldocservice.dto;

import lombok.Data;

/**
 * 老人查询DTO
 * 用于接收分页查询参数
 */
@Data
public class ElderQueryDTO {
    
    /**
     * 页码（默认1）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页数量（默认10）
     */
    private Integer pageSize = 10;
    
    /**
     * 姓名（模糊查询）
     */
    private String name;
    
    /**
     * 联系方式
     */
    private String phone;
    
    /**
     * 风险等级
     */
    private String riskLevel;
    
    /**
     * 责任医生ID
     */
    private Long doctorId;
}