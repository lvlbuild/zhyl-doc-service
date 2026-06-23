package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.HealthAlertQueryDTO;
import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.entity.HealthAlert;
import com.cdut.zhyldocservice.entity.HealthRecord;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.ElderMapper;
import com.cdut.zhyldocservice.mapper.HealthAlertMapper;
import com.cdut.zhyldocservice.service.HealthAlertService;
import com.cdut.zhyldocservice.vo.AlertStatisticsVO;
import com.cdut.zhyldocservice.vo.HealthAlertVO;
import com.cdut.zhyldocservice.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 健康预警服务实现类
 * 实现健康预警管理功能
 */
@Slf4j
@Service
public class HealthAlertServiceImpl implements HealthAlertService {
    
    @Resource
    private HealthAlertMapper healthAlertMapper;
    
    @Resource
    private ElderMapper elderMapper;
    
    /**
     * 血压阈值
     */
    private static final int SYSTOLIC_HIGH = 140;
    private static final int SYSTOLIC_WARNING = 130;
    private static final int DIASTOLIC_HIGH = 90;
    private static final int DIASTOLIC_WARNING = 85;
    private static final int SYSTOLIC_LOW = 90;
    private static final int DIASTOLIC_LOW = 60;
    
    /**
     * 心率阈值
     */
    private static final int HEART_RATE_HIGH = 100;
    private static final int HEART_RATE_LOW = 60;
    private static final int HEART_RATE_DANGER_HIGH = 120;
    private static final int HEART_RATE_DANGER_LOW = 50;
    
    /**
     * 血糖阈值
     */
    private static final BigDecimal BLOOD_SUGAR_HIGH = new BigDecimal("6.1");
    private static final BigDecimal BLOOD_SUGAR_DANGER = new BigDecimal("7.0");
    private static final BigDecimal BLOOD_SUGAR_LOW = new BigDecimal("3.9");
    private static final BigDecimal BLOOD_SUGAR_DANGER_LOW = new BigDecimal("3.0");
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generateAlertsFromHealthRecord(HealthRecord healthRecord) {
        List<HealthAlert> alerts = new ArrayList<>();
        
        // 检查血压
        if (healthRecord.getSystolicPressure() != null && healthRecord.getDiastolicPressure() != null) {
            HealthAlert bloodPressureAlert = checkBloodPressure(healthRecord);
            if (bloodPressureAlert != null) {
                alerts.add(bloodPressureAlert);
            }
        }
        
        // 检查心率
        if (healthRecord.getHeartRate() != null) {
            HealthAlert heartRateAlert = checkHeartRate(healthRecord);
            if (heartRateAlert != null) {
                alerts.add(heartRateAlert);
            }
        }
        
        // 检查血糖
        if (healthRecord.getBloodSugar() != null) {
            HealthAlert bloodSugarAlert = checkBloodSugar(healthRecord);
            if (bloodSugarAlert != null) {
                alerts.add(bloodSugarAlert);
            }
        }
        
        // 插入预警记录
        int count = 0;
        for (HealthAlert alert : alerts) {
            int rows = healthAlertMapper.insert(alert);
            if (rows > 0) {
                count++;
                log.info("生成健康预警: elderId={}, alertType={}, alertLevel={}", 
                        alert.getElderId(), alert.getAlertType(), alert.getAlertLevel());
            }
        }
        
        return count;
    }
    
    @Override
    public HealthAlertVO getAlertDetail(Long alertId) {
        HealthAlert healthAlert = healthAlertMapper.selectByAlertId(alertId);
        if (healthAlert == null) {
            throw new BusinessException("预警记录不存在");
        }
        
        return convertToHealthAlertVO(healthAlert);
    }
    
    @Override
    public PageResult<HealthAlertVO> getAlertPage(HealthAlertQueryDTO queryDTO) {
        // 计算偏移量
        Integer offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        
        // 查询总数
        int total = healthAlertMapper.countByCondition(
                queryDTO.getElderId(),
                queryDTO.getAlertLevel(),
                queryDTO.getHandled(),
                queryDTO.getStartTime(),
                queryDTO.getEndTime()
        );
        
        // 查询列表
        List<HealthAlert> alertList = healthAlertMapper.selectByCondition(
                queryDTO.getElderId(),
                queryDTO.getAlertLevel(),
                queryDTO.getHandled(),
                queryDTO.getStartTime(),
                queryDTO.getEndTime(),
                offset,
                queryDTO.getPageSize()
        );
        
        // 转换为VO列表
        List<HealthAlertVO> voList = alertList.stream()
                .map(this::convertToHealthAlertVO)
                .collect(Collectors.toList());
        
        return new PageResult<>((long) total, queryDTO.getPageNum(), queryDTO.getPageSize(), voList);
    }
    
    @Override
    public List<HealthAlertVO> getUnhandledAlerts() {
        List<HealthAlert> alertList = healthAlertMapper.selectUnhandledAlerts();
        return alertList.stream()
                .map(this::convertToHealthAlertVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsHandled(Long alertId) {
        // 检查预警是否存在
        HealthAlert healthAlert = healthAlertMapper.selectByAlertId(alertId);
        if (healthAlert == null) {
            throw new BusinessException("预警记录不存在");
        }
        
        // 标记为已处理
        int rows = healthAlertMapper.markAsHandled(alertId);
        if (rows <= 0) {
            throw new BusinessException("标记处理失败");
        }
        
        log.info("预警已标记为处理: alertId={}", alertId);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean ignoreAlert(Long alertId) {
        // 检查预警是否存在
        HealthAlert healthAlert = healthAlertMapper.selectByAlertId(alertId);
        if (healthAlert == null) {
            throw new BusinessException("预警记录不存在");
        }
        
        // 更新预警消息，添加忽略标记
        HealthAlert updateAlert = new HealthAlert();
        updateAlert.setAlertId(alertId);
        updateAlert.setMessage(healthAlert.getMessage() + " [已忽略]");
        updateAlert.setHandled(1);
        
        int rows = healthAlertMapper.update(updateAlert);
        if (rows <= 0) {
            throw new BusinessException("忽略预警失败");
        }
        
        log.info("预警已忽略: alertId={}", alertId);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean referralAlert(Long alertId, String message) {
        // 检查预警是否存在
        HealthAlert healthAlert = healthAlertMapper.selectByAlertId(alertId);
        if (healthAlert == null) {
            throw new BusinessException("预警记录不存在");
        }
        
        // 更新预警消息，添加转诊说明
        HealthAlert updateAlert = new HealthAlert();
        updateAlert.setAlertId(alertId);
        updateAlert.setMessage(healthAlert.getMessage() + " [转诊说明: " + message + "]");
        updateAlert.setHandled(1);
        
        int rows = healthAlertMapper.update(updateAlert);
        if (rows <= 0) {
            throw new BusinessException("转诊预警失败");
        }
        
        log.info("预警已转诊: alertId={}, message={}", alertId, message);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoEscalateUnhandledAlerts() {
        // 计算24小时前的时间点
        LocalDateTime thresholdTime = LocalDateTime.now().minusHours(24);
        
        // 查询超过24小时未处理的预警
        List<HealthAlert> unhandledAlerts = healthAlertMapper.selectUnhandledAlertsBefore(thresholdTime);
        
        if (unhandledAlerts == null || unhandledAlerts.isEmpty()) {
            log.info("没有超过24小时未处理的预警需要升级");
            return 0;
        }
        
        int escalatedCount = 0;
        for (HealthAlert alert : unhandledAlerts) {
            String currentLevel = alert.getAlertLevel();
            String newLevel = getEscalatedLevel(currentLevel);
            
            // 只有级别发生变化时才更新
            if (!newLevel.equals(currentLevel)) {
                HealthAlert updateAlert = new HealthAlert();
                updateAlert.setAlertId(alert.getAlertId());
                updateAlert.setAlertLevel(newLevel);
                updateAlert.setMessage(alert.getMessage() + " [自动升级: 超过24小时未处理]");
                
                int rows = healthAlertMapper.update(updateAlert);
                if (rows > 0) {
                    escalatedCount++;
                    log.info("预警自动升级: alertId={}, {} -> {}", alert.getAlertId(), currentLevel, newLevel);
                }
            }
        }
        
        log.info("自动升级预警完成，共升级{}条预警", escalatedCount);
        return escalatedCount;
    }
    
    /**
     * 获取升级后的预警级别
     * INFO -> WARNING -> DANGER
     * @param currentLevel 当前级别
     * @return 升级后的级别
     */
    private String getEscalatedLevel(String currentLevel) {
        switch (currentLevel) {
            case "INFO":
                return "WARNING";
            case "WARNING":
                return "DANGER";
            case "DANGER":
                return "DANGER"; // 已经是最高级别
            default:
                return "WARNING";
        }
    }
    
    @Override
    public AlertStatisticsVO getAlertStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        AlertStatisticsVO statisticsVO = new AlertStatisticsVO();
        
        // 查询总数
        int totalCount = healthAlertMapper.countByCondition(null, null, null, startTime, endTime);
        statisticsVO.setTotalCount(totalCount);
        
        // 查询未处理数
        int unhandledCount = healthAlertMapper.countByCondition(null, null, 0, startTime, endTime);
        statisticsVO.setUnhandledCount(unhandledCount);
        
        // 查询已处理数
        int handledCount = healthAlertMapper.countByCondition(null, null, 1, startTime, endTime);
        statisticsVO.setHandledCount(handledCount);
        
        // 按预警级别统计
        List<Map<String, Object>> levelStats = healthAlertMapper.countByTimeRange(startTime, endTime);
        Map<String, Integer> levelStatistics = new HashMap<>();
        for (Map<String, Object> stat : levelStats) {
            String level = (String) stat.get("alert_level");
            Integer count = ((Number) stat.get("count")).intValue();
            levelStatistics.put(level, count);
        }
        statisticsVO.setLevelStatistics(levelStatistics);
        
        // 按老人统计（预警数量前10）
        List<Map<String, Object>> elderStats = healthAlertMapper.countByElder(startTime, endTime);
        Map<Long, Integer> elderStatistics = new HashMap<>();
        int limit = Math.min(elderStats.size(), 10);
        for (int i = 0; i < limit; i++) {
            Map<String, Object> stat = elderStats.get(i);
            Long elderId = ((Number) stat.get("elder_id")).longValue();
            Integer count = ((Number) stat.get("count")).intValue();
            elderStatistics.put(elderId, count);
        }
        statisticsVO.setElderStatistics(elderStatistics);
        
        return statisticsVO;
    }
    
    /**
     * 检查血压并生成预警
     * @param healthRecord 健康档案
     * @return 预警信息（如果没有预警则返回null）
     */
    private HealthAlert checkBloodPressure(HealthRecord healthRecord) {
        int systolic = healthRecord.getSystolicPressure();
        int diastolic = healthRecord.getDiastolicPressure();
        
        // 收缩压或舒张压过低
        if (systolic < SYSTOLIC_LOW || diastolic < DIASTOLIC_LOW) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("BLOOD_PRESSURE");
            alert.setAlertLevel("WARNING");
            alert.setMessage(String.format("血压偏低: 收缩压%dmmHg, 舒张压%dmmHg", systolic, diastolic));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        // 收缩压或舒张压过高（紧急）
        if (systolic >= SYSTOLIC_HIGH || diastolic >= DIASTOLIC_HIGH) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("BLOOD_PRESSURE");
            alert.setAlertLevel("DANGER");
            alert.setMessage(String.format("血压过高: 收缩压%dmmHg, 舒张压%dmmHg", systolic, diastolic));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        // 收缩压或舒张压偏高（警告）
        if (systolic >= SYSTOLIC_WARNING || diastolic >= DIASTOLIC_WARNING) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("BLOOD_PRESSURE");
            alert.setAlertLevel("INFO");
            alert.setMessage(String.format("血压偏高: 收缩压%dmmHg, 舒张压%dmmHg", systolic, diastolic));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        return null;
    }
    
    /**
     * 检查心率并生成预警
     * @param healthRecord 健康档案
     * @return 预警信息（如果没有预警则返回null）
     */
    private HealthAlert checkHeartRate(HealthRecord healthRecord) {
        int heartRate = healthRecord.getHeartRate();
        
        // 心率过低（紧急）
        if (heartRate < HEART_RATE_DANGER_LOW) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("HEART_RATE");
            alert.setAlertLevel("DANGER");
            alert.setMessage(String.format("心率过低: %d次/分钟", heartRate));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        // 心率过高（紧急）
        if (heartRate > HEART_RATE_DANGER_HIGH) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("HEART_RATE");
            alert.setAlertLevel("DANGER");
            alert.setMessage(String.format("心率过高: %d次/分钟", heartRate));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        // 心率偏低（警告）
        if (heartRate < HEART_RATE_LOW) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("HEART_RATE");
            alert.setAlertLevel("WARNING");
            alert.setMessage(String.format("心率偏低: %d次/分钟", heartRate));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        // 心率偏高（警告）
        if (heartRate > HEART_RATE_HIGH) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("HEART_RATE");
            alert.setAlertLevel("WARNING");
            alert.setMessage(String.format("心率偏高: %d次/分钟", heartRate));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        return null;
    }
    
    /**
     * 检查血糖并生成预警
     * @param healthRecord 健康档案
     * @return 预警信息（如果没有预警则返回null）
     */
    private HealthAlert checkBloodSugar(HealthRecord healthRecord) {
        BigDecimal bloodSugar = healthRecord.getBloodSugar();
        
        // 血糖过低（紧急）
        if (bloodSugar.compareTo(BLOOD_SUGAR_DANGER_LOW) < 0) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("BLOOD_SUGAR");
            alert.setAlertLevel("DANGER");
            alert.setMessage(String.format("血糖过低: %smmol/L", bloodSugar));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        // 血糖过高（紧急）
        if (bloodSugar.compareTo(BLOOD_SUGAR_DANGER) > 0) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("BLOOD_SUGAR");
            alert.setAlertLevel("DANGER");
            alert.setMessage(String.format("血糖过高: %smmol/L", bloodSugar));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        // 血糖偏低（警告）
        if (bloodSugar.compareTo(BLOOD_SUGAR_LOW) < 0) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("BLOOD_SUGAR");
            alert.setAlertLevel("WARNING");
            alert.setMessage(String.format("血糖偏低: %smmol/L", bloodSugar));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        // 血糖偏高（警告）
        if (bloodSugar.compareTo(BLOOD_SUGAR_HIGH) > 0) {
            HealthAlert alert = new HealthAlert();
            alert.setElderId(healthRecord.getElderId());
            alert.setAlertType("BLOOD_SUGAR");
            alert.setAlertLevel("WARNING");
            alert.setMessage(String.format("血糖偏高: %smmol/L", bloodSugar));
            alert.setHandled(0);
            alert.setCreatedAt(LocalDateTime.now());
            return alert;
        }
        
        return null;
    }
    
    /**
     * 将HealthAlert实体转换为HealthAlertVO
     * @param healthAlert 预警实体
     * @return 预警VO
     */
    private HealthAlertVO convertToHealthAlertVO(HealthAlert healthAlert) {
        HealthAlertVO vo = new HealthAlertVO();
        BeanUtils.copyProperties(healthAlert, vo);
        
        // 查询老人姓名
        Elder elder = elderMapper.selectByElderId(healthAlert.getElderId());
        if (elder != null) {
            vo.setElderName(elder.getName());
        }
        
        // 设置预警类型描述
        if (healthAlert.getAlertType() != null) {
            switch (healthAlert.getAlertType()) {
                case "BLOOD_PRESSURE":
                    vo.setAlertTypeDesc("血压异常");
                    break;
                case "HEART_RATE":
                    vo.setAlertTypeDesc("心率异常");
                    break;
                case "BLOOD_SUGAR":
                    vo.setAlertTypeDesc("血糖异常");
                    break;
                default:
                    vo.setAlertTypeDesc("其他");
            }
        }
        
        // 设置预警级别描述
        if (healthAlert.getAlertLevel() != null) {
            switch (healthAlert.getAlertLevel()) {
                case "INFO":
                    vo.setAlertLevelDesc("普通");
                    break;
                case "WARNING":
                    vo.setAlertLevelDesc("警告");
                    break;
                case "DANGER":
                    vo.setAlertLevelDesc("紧急");
                    break;
                default:
                    vo.setAlertLevelDesc("未知");
            }
        }
        
        // 设置处理状态描述
        if (healthAlert.getHandled() != null) {
            vo.setHandledDesc(healthAlert.getHandled() == 1 ? "已处理" : "未处理");
        }
        
        return vo;
    }
}