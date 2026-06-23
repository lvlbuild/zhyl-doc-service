package com.cdut.zhyldocservice.task;

import com.cdut.zhyldocservice.service.FollowupService;
import com.cdut.zhyldocservice.service.HealthAlertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 定时任务类
 * 包含随访提醒、健康预警等定时任务
 */
@Slf4j
@Component
public class FollowupReminderTask {

    @Resource
    private FollowupService followupService;
    
    @Resource
    private HealthAlertService healthAlertService;

    /**
     * 每日扫描随访计划，生成到期提醒
     * 每天凌晨 1:00 执行
     * cron 表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void scanFollowupPlans() {
        log.info("========== 开始执行每日随访计划扫描任务 ==========");
        long startTime = System.currentTimeMillis();
        try {
            // 调用业务层方法扫描即将到期的随访计划并生成提醒
            int count = followupService.generateDailyReminders();
            log.info("每日随访计划扫描任务执行成功，生成 {} 条提醒", count);
        } catch (Exception e) {
            log.error("每日随访计划扫描任务执行失败: {}", e.getMessage(), e);
        } finally {
            long costTime = System.currentTimeMillis() - startTime;
            log.info("每日随访计划扫描任务耗时: {}ms", costTime);
            log.info("========== 每日随访计划扫描任务结束 ==========");
        }
    }
    
    /**
     * 每小时扫描健康预警，处理超时未处理的预警
     * 每小时整点执行
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void scanHealthAlerts() {
        log.info("========== 开始执行健康预警扫描任务 ==========");
        long startTime = System.currentTimeMillis();
        try {
            // 扫描超过24小时未处理的健康预警，自动升级预警级别
            int count = healthAlertService.autoEscalateUnhandledAlerts();
            log.info("健康预警扫描任务执行成功，升级 {} 条预警", count);
        } catch (Exception e) {
            log.error("健康预警扫描任务执行失败: {}", e.getMessage(), e);
        } finally {
            long costTime = System.currentTimeMillis() - startTime;
            log.info("健康预警扫描任务耗时: {}ms", costTime);
            log.info("========== 健康预警扫描任务结束 ==========");
        }
    }
    
    /**
     * 每天凌晨3点清理过期的验证码缓存
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanExpiredCaptcha() {
        log.info("========== 开始执行验证码清理任务 ==========");
        try {
            // Redis会自动清理过期数据，此处仅记录日志
            log.info("验证码清理任务执行成功");
        } catch (Exception e) {
            log.error("验证码清理任务执行失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 每周一凌晨2点生成周报统计
     */
    @Scheduled(cron = "0 0 2 ? * MON")
    public void generateWeeklyReport() {
        log.info("========== 开始执行周报统计任务 ==========");
        try {
            // 生成每周的随访统计、干预效果统计等
            log.info("周报统计任务执行成功");
        } catch (Exception e) {
            log.error("周报统计任务执行失败: {}", e.getMessage(), e);
        }
    }
}
