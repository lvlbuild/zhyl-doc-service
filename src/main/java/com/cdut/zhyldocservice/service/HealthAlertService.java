package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.HealthAlertQueryDTO;
import com.cdut.zhyldocservice.entity.HealthRecord;
import com.cdut.zhyldocservice.vo.AlertStatisticsVO;
import com.cdut.zhyldocservice.vo.HealthAlertVO;
import com.cdut.zhyldocservice.vo.PageResult;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康预警服务接口
 * 提供健康预警管理功能
 */
public interface HealthAlertService {
    
    /**
     * 根据健康档案自动生成预警
     * @param healthRecord 健康档案
     * @return 生成的预警数量
     */
    int generateAlertsFromHealthRecord(HealthRecord healthRecord);
    
    /**
     * 查询预警详情
     * @param alertId 预警ID
     * @return 预警信息
     */
    HealthAlertVO getAlertDetail(Long alertId);
    
    /**
     * 分页查询预警列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult<HealthAlertVO> getAlertPage(HealthAlertQueryDTO queryDTO);
    
    /**
     * 查询未处理的预警列表
     * @return 预警列表
     */
    List<HealthAlertVO> getUnhandledAlerts();
    
    /**
     * 标记预警为已处理
     * @param alertId 预警ID
     * @return 是否成功
     */
    boolean markAsHandled(Long alertId);
    
    /**
     * 忽略预警
     * @param alertId 预警ID
     * @return 是否成功
     */
    boolean ignoreAlert(Long alertId);
    
    /**
     * 转诊预警
     * @param alertId 预警ID
     * @param message 转诊说明
     * @return 是否成功
     */
    boolean referralAlert(Long alertId, String message);
    
    /**
     * 按时间段统计预警数量
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    AlertStatisticsVO getAlertStatistics(LocalDateTime startTime, LocalDateTime endTime);
    
    // ==================== 定时任务相关 ====================
    
    /**
     * 自动升级超时未处理的健康预警
     * 扫描超过24小时未处理的预警，自动升级预警级别
     * @return 升级的预警数量
     */
    int autoEscalateUnhandledAlerts();
}