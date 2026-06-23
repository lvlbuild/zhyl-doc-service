package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.dto.HealthAlertQueryDTO;
import com.cdut.zhyldocservice.service.HealthAlertService;
import com.cdut.zhyldocservice.util.Result;
import com.cdut.zhyldocservice.vo.AlertStatisticsVO;
import com.cdut.zhyldocservice.vo.HealthAlertVO;
import com.cdut.zhyldocservice.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康预警控制器
 * 处理健康预警相关请求
 */
@Slf4j
@RestController
@RequestMapping("/health-alert")
public class HealthAlertController {
    
    @Resource
    private HealthAlertService healthAlertService;
    
    /**
     * 查询预警详情
     * @param alertId 预警ID
     * @return 预警信息
     */
    @GetMapping("/detail/{alertId}")
    public Result<HealthAlertVO> getAlertDetail(@PathVariable Long alertId) {
        HealthAlertVO healthAlertVO = healthAlertService.getAlertDetail(alertId);
        return Result.success(healthAlertVO);
    }
    
    /**
     * 分页查询预警列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<HealthAlertVO>> getAlertPage(HealthAlertQueryDTO queryDTO) {
        PageResult<HealthAlertVO> pageResult = healthAlertService.getAlertPage(queryDTO);
        return Result.success(pageResult);
    }
    
    /**
     * 查询未处理的预警列表（工作台展示）
     * @return 预警列表
     */
    @GetMapping("/unhandled")
    public Result<List<HealthAlertVO>> getUnhandledAlerts() {
        List<HealthAlertVO> list = healthAlertService.getUnhandledAlerts();
        return Result.success(list);
    }
    
    /**
     * 标记预警为已处理
     * @param alertId 预警ID
     * @return 是否成功
     */
    @PutMapping("/handle/{alertId}")
    public Result<Boolean> markAsHandled(@PathVariable Long alertId) {
        boolean result = healthAlertService.markAsHandled(alertId);
        return Result.success(result);
    }
    
    /**
     * 忽略预警
     * @param alertId 预警ID
     * @return 是否成功
     */
    @PutMapping("/ignore/{alertId}")
    public Result<Boolean> ignoreAlert(@PathVariable Long alertId) {
        boolean result = healthAlertService.ignoreAlert(alertId);
        return Result.success(result);
    }
    
    /**
     * 转诊预警
     * @param alertId 预警ID
     * @param message 转诊说明
     * @return 是否成功
     */
    @PutMapping("/referral/{alertId}")
    public Result<Boolean> referralAlert(@PathVariable Long alertId, @RequestParam String message) {
        boolean result = healthAlertService.referralAlert(alertId, message);
        return Result.success(result);
    }
    
    /**
     * 按时间段统计预警数量
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @GetMapping("/statistics")
    public Result<AlertStatisticsVO> getAlertStatistics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        AlertStatisticsVO statisticsVO = healthAlertService.getAlertStatistics(startTime, endTime);
        return Result.success(statisticsVO);
    }
}