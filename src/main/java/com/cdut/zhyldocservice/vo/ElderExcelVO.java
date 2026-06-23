package com.cdut.zhyldocservice.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 老人档案Excel导出VO
 * 用于Excel导出字段映射
 */
@Data
public class ElderExcelVO {
    
    /**
     * 老人ID
     */
    @ExcelProperty("老人ID")
    private Long elderId;
    
    /**
     * 姓名
     */
    @ExcelProperty("姓名")
    private String name;
    
    /**
     * 性别
     */
    @ExcelProperty("性别")
    private String genderDesc;
    
    /**
     * 年龄
     */
    @ExcelProperty("年龄")
    private Integer age;
    
    /**
     * 出生日期
     */
    @ExcelProperty("出生日期")
    private String birthDate;
    
    /**
     * 地址
     */
    @ExcelProperty("地址")
    private String address;
    
    /**
     * 手机号
     */
    @ExcelProperty("手机号")
    private String phone;
    
    /**
     * 紧急联系人
     */
    @ExcelProperty("紧急联系人")
    private String emergencyContact;
    
    /**
     * 风险等级
     */
    @ExcelProperty("风险等级")
    private String riskLevelDesc;
}