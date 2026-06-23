package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.ElderDTO;
import com.cdut.zhyldocservice.dto.ElderQueryDTO;
import com.cdut.zhyldocservice.dto.HealthRecordDTO;
import com.cdut.zhyldocservice.vo.ElderVO;
import com.cdut.zhyldocservice.vo.HealthRecordVO;
import com.cdut.zhyldocservice.vo.PageResult;

import java.util.List;

/**
 * 老人档案服务接口
 * 提供老人档案和健康档案管理功能
 */
public interface ElderService {
    
    /**
     * 新增老人档案
     * @param elderDTO 老人档案参数
     * @return 老人ID
     */
    Long addElder(ElderDTO elderDTO);
    
    /**
     * 编辑老人档案
     * @param elderDTO 老人档案参数
     * @return 是否成功
     */
    boolean updateElder(ElderDTO elderDTO);
    
    /**
     * 查询老人档案详情
     * @param elderId 老人ID
     * @return 老人档案信息
     */
    ElderVO getElderDetail(Long elderId);
    
    /**
     * 分页查询老人列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult<ElderVO> getElderPage(ElderQueryDTO queryDTO);
    
    /**
     * 导出老人列表Excel
     * @param queryDTO 查询参数
     * @return 老人列表
     */
    List<ElderVO> exportElderList(ElderQueryDTO queryDTO);
    
    /**
     * 新增健康档案
     * @param healthRecordDTO 健康档案参数
     * @return 档案ID
     */
    Long addHealthRecord(HealthRecordDTO healthRecordDTO);
    
    /**
     * 编辑健康档案
     * @param healthRecordDTO 健康档案参数
     * @return 是否成功
     */
    boolean updateHealthRecord(HealthRecordDTO healthRecordDTO);
    
    /**
     * 查询健康档案详情
     * @param recordId 档案ID
     * @return 健康档案信息
     */
    HealthRecordVO getHealthRecordDetail(Long recordId);
    
    /**
     * 查询老人健康档案列表（时间轴）
     * @param elderId 老人ID
     * @return 健康档案列表
     */
    List<HealthRecordVO> getHealthRecordTimeline(Long elderId);
    
    /**
     * 更新老人风险等级
     * @param elderId 老人ID
     * @param riskLevel 风险等级
     * @return 是否成功
     */
    boolean updateRiskLevel(Long elderId, String riskLevel);
    
    /**
     * 更新老人紧急联系人
     * @param elderId 老人ID
     * @param emergencyContact 紧急联系人
     * @return 是否成功
     */
    boolean updateEmergencyContact(Long elderId, String emergencyContact);
}