package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 医生个人信息修改DTO
 * 用于接收医生个人信息修改参数
 */
@Data
public class DoctorProfileDTO {
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 医生姓名
     */
    @NotBlank(message = "姓名不能为空")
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
}