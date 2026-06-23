package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.ElderDTO;
import com.cdut.zhyldocservice.dto.ElderQueryDTO;
import com.cdut.zhyldocservice.dto.HealthRecordDTO;
import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.entity.HealthRecord;
import com.cdut.zhyldocservice.entity.User;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.ElderMapper;
import com.cdut.zhyldocservice.mapper.HealthRecordMapper;
import com.cdut.zhyldocservice.mapper.UserMapper;
import com.cdut.zhyldocservice.service.ElderService;
import com.cdut.zhyldocservice.service.HealthAlertService;
import com.cdut.zhyldocservice.vo.ElderVO;
import com.cdut.zhyldocservice.vo.HealthRecordVO;
import com.cdut.zhyldocservice.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 老人档案服务实现类
 * 实现老人档案和健康档案管理功能
 */
@Slf4j
@Service
public class ElderServiceImpl implements ElderService {
    
    @Resource
    private ElderMapper elderMapper;
    
    @Resource
    private HealthRecordMapper healthRecordMapper;
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private HealthAlertService healthAlertService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addElder(ElderDTO elderDTO) {
        // 创建老人实体
        Elder elder = new Elder();
        BeanUtils.copyProperties(elderDTO, elder);
        
        // 设置默认风险等级
        if (elder.getRiskLevel() == null) {
            elder.setRiskLevel("LOW");
        }
        
        // 插入老人记录
        int rows = elderMapper.insert(elder);
        if (rows <= 0) {
            throw new BusinessException("新增老人档案失败");
        }
        
        log.info("新增老人档案成功: elderId={}, name={}", elder.getElderId(), elder.getName());
        return elder.getElderId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateElder(ElderDTO elderDTO) {
        // 检查老人是否存在
        Elder existingElder = elderMapper.selectByElderId(elderDTO.getElderId());
        if (existingElder == null) {
            throw new BusinessException("老人档案不存在");
        }
        
        // 更新老人信息
        Elder elder = new Elder();
        BeanUtils.copyProperties(elderDTO, elder);
        
        int rows = elderMapper.update(elder);
        if (rows <= 0) {
            throw new BusinessException("更新老人档案失败");
        }
        
        log.info("更新老人档案成功: elderId={}", elder.getElderId());
        return true;
    }
    
    @Override
    public ElderVO getElderDetail(Long elderId) {
        // 查询老人信息
        Elder elder = elderMapper.selectByElderId(elderId);
        if (elder == null) {
            throw new BusinessException("老人档案不存在");
        }
        
        // 转换为VO
        ElderVO elderVO = convertToElderVO(elder);
        
        // 查询最新健康档案
        HealthRecord latestRecord = healthRecordMapper.selectLatestByElderId(elderId);
        if (latestRecord != null) {
            elderVO.setLatestRecordId(latestRecord.getRecordId());
        }
        
        return elderVO;
    }
    
    @Override
    public PageResult<ElderVO> getElderPage(ElderQueryDTO queryDTO) {
        // 计算偏移量
        Integer offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        
        // 查询总数
        int total = elderMapper.countByCondition(
                queryDTO.getName(),
                queryDTO.getPhone(),
                queryDTO.getRiskLevel(),
                queryDTO.getDoctorId()
        );
        
        // 查询列表
        List<Elder> elderList = elderMapper.selectByCondition(
                queryDTO.getName(),
                queryDTO.getPhone(),
                queryDTO.getRiskLevel(),
                queryDTO.getDoctorId(),
                offset,
                queryDTO.getPageSize()
        );
        
        // 转换为VO列表
        List<ElderVO> voList = elderList.stream()
                .map(this::convertToElderVO)
                .collect(Collectors.toList());
        
        return new PageResult<>((long) total, queryDTO.getPageNum(), queryDTO.getPageSize(), voList);
    }
    
    @Override
    public List<ElderVO> exportElderList(ElderQueryDTO queryDTO) {
        // 查询所有满足条件的老人
        List<Elder> elderList = elderMapper.selectAllByCondition(
                queryDTO.getName(),
                queryDTO.getPhone(),
                queryDTO.getRiskLevel(),
                queryDTO.getDoctorId()
        );
        
        // 转换为VO列表
        return elderList.stream()
                .map(this::convertToElderVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addHealthRecord(HealthRecordDTO healthRecordDTO) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(healthRecordDTO.getElderId());
        if (elder == null) {
            throw new BusinessException("老人档案不存在");
        }
        
        // 创建健康档案实体
        HealthRecord healthRecord = new HealthRecord();
        BeanUtils.copyProperties(healthRecordDTO, healthRecord);
        
        // 设置记录时间（如果未设置）
        if (healthRecord.getRecordTime() == null) {
            healthRecord.setRecordTime(java.time.LocalDateTime.now());
        }
        
        // 插入健康档案
        int rows = healthRecordMapper.insert(healthRecord);
        if (rows <= 0) {
            throw new BusinessException("新增健康档案失败");
        }
        
        // 自动生成健康预警
        int alertCount = healthAlertService.generateAlertsFromHealthRecord(healthRecord);
        if (alertCount > 0) {
            log.info("自动生成健康预警: recordId={}, alertCount={}", healthRecord.getRecordId(), alertCount);
        }
        
        log.info("新增健康档案成功: recordId={}, elderId={}", healthRecord.getRecordId(), healthRecord.getElderId());
        return healthRecord.getRecordId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateHealthRecord(HealthRecordDTO healthRecordDTO) {
        // 检查健康档案是否存在
        HealthRecord existingRecord = healthRecordMapper.selectByRecordId(healthRecordDTO.getRecordId());
        if (existingRecord == null) {
            throw new BusinessException("健康档案不存在");
        }
        
        // 更新健康档案
        HealthRecord healthRecord = new HealthRecord();
        BeanUtils.copyProperties(healthRecordDTO, healthRecord);
        
        int rows = healthRecordMapper.update(healthRecord);
        if (rows <= 0) {
            throw new BusinessException("更新健康档案失败");
        }
        
        log.info("更新健康档案成功: recordId={}", healthRecord.getRecordId());
        return true;
    }
    
    @Override
    public HealthRecordVO getHealthRecordDetail(Long recordId) {
        // 查询健康档案
        HealthRecord healthRecord = healthRecordMapper.selectByRecordId(recordId);
        if (healthRecord == null) {
            throw new BusinessException("健康档案不存在");
        }
        
        // 转换为VO
        return convertToHealthRecordVO(healthRecord);
    }
    
    @Override
    public List<HealthRecordVO> getHealthRecordTimeline(Long elderId) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(elderId);
        if (elder == null) {
            throw new BusinessException("老人档案不存在");
        }
        
        // 查询健康档案列表
        List<HealthRecord> recordList = healthRecordMapper.selectByElderId(elderId);
        
        // 转换为VO列表
        return recordList.stream()
                .map(this::convertToHealthRecordVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRiskLevel(Long elderId, String riskLevel) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(elderId);
        if (elder == null) {
            throw new BusinessException("老人档案不存在");
        }
        
        // 验证风险等级
        if (!"LOW".equals(riskLevel) && !"MEDIUM".equals(riskLevel) && !"HIGH".equals(riskLevel)) {
            throw new BusinessException("无效的风险等级");
        }
        
        // 更新风险等级
        Elder updateElder = new Elder();
        updateElder.setElderId(elderId);
        updateElder.setRiskLevel(riskLevel);
        
        int rows = elderMapper.update(updateElder);
        if (rows <= 0) {
            throw new BusinessException("更新风险等级失败");
        }
        
        log.info("更新老人风险等级成功: elderId={}, riskLevel={}", elderId, riskLevel);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateEmergencyContact(Long elderId, String emergencyContact) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(elderId);
        if (elder == null) {
            throw new BusinessException("老人档案不存在");
        }
        
        // 更新紧急联系人
        Elder updateElder = new Elder();
        updateElder.setElderId(elderId);
        updateElder.setEmergencyContact(emergencyContact);
        
        int rows = elderMapper.update(updateElder);
        if (rows <= 0) {
            throw new BusinessException("更新紧急联系人失败");
        }
        
        log.info("更新老人紧急联系人成功: elderId={}", elderId);
        return true;
    }
    
    /**
     * 将Elder实体转换为ElderVO
     * @param elder 老人实体
     * @return 老人VO
     */
    private ElderVO convertToElderVO(Elder elder) {
        ElderVO vo = new ElderVO();
        BeanUtils.copyProperties(elder, vo);
        
        // 设置性别描述
        if (elder.getGender() != null) {
            vo.setGenderDesc(elder.getGender() == 1 ? "男" : "女");
        }
        
        // 计算年龄
        if (elder.getBirthDate() != null) {
            vo.setAge(Period.between(elder.getBirthDate(), LocalDate.now()).getYears());
        }
        
        // 设置风险等级描述
        if (elder.getRiskLevel() != null) {
            switch (elder.getRiskLevel()) {
                case "LOW":
                    vo.setRiskLevelDesc("低风险");
                    break;
                case "MEDIUM":
                    vo.setRiskLevelDesc("中风险");
                    break;
                case "HIGH":
                    vo.setRiskLevelDesc("高风险");
                    break;
                default:
                    vo.setRiskLevelDesc("未知");
            }
        }
        
        // 查询用户手机号
        if (elder.getUserId() != null) {
            User user = userMapper.selectByUserId(elder.getUserId());
            if (user != null) {
                vo.setPhone(user.getPhone());
            }
        }
        
        return vo;
    }
    
    /**
     * 将HealthRecord实体转换为HealthRecordVO
     * @param healthRecord 健康档案实体
     * @return 健康档案VO
     */
    private HealthRecordVO convertToHealthRecordVO(HealthRecord healthRecord) {
        HealthRecordVO vo = new HealthRecordVO();
        BeanUtils.copyProperties(healthRecord, vo);
        
        // 查询老人姓名
        Elder elder = elderMapper.selectByElderId(healthRecord.getElderId());
        if (elder != null) {
            vo.setElderName(elder.getName());
        }
        
        // 计算BMI指数
        if (healthRecord.getHeight() != null && healthRecord.getWeight() != null 
                && healthRecord.getHeight().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal heightInMeters = healthRecord.getHeight().divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            BigDecimal bmi = healthRecord.getWeight().divide(heightInMeters.multiply(heightInMeters), 1, RoundingMode.HALF_UP);
            vo.setBmi(bmi);
        }
        
        // 评估血压状态
        if (healthRecord.getSystolicPressure() != null && healthRecord.getDiastolicPressure() != null) {
            vo.setBloodPressureStatus(evaluateBloodPressure(healthRecord.getSystolicPressure(), healthRecord.getDiastolicPressure()));
        }
        
        // 评估心率状态
        if (healthRecord.getHeartRate() != null) {
            vo.setHeartRateStatus(evaluateHeartRate(healthRecord.getHeartRate()));
        }
        
        // 评估血糖状态
        if (healthRecord.getBloodSugar() != null) {
            vo.setBloodSugarStatus(evaluateBloodSugar(healthRecord.getBloodSugar()));
        }
        
        // 标记异常指标
        List<String> abnormalIndicators = new ArrayList<>();
        if (healthRecord.getSystolicPressure() != null && healthRecord.getDiastolicPressure() != null) {
            if (!"正常".equals(vo.getBloodPressureStatus())) {
                abnormalIndicators.add("血压异常");
            }
        }
        if (healthRecord.getHeartRate() != null) {
            if (!"正常".equals(vo.getHeartRateStatus())) {
                abnormalIndicators.add("心率异常");
            }
        }
        if (healthRecord.getBloodSugar() != null) {
            if (!"正常".equals(vo.getBloodSugarStatus())) {
                abnormalIndicators.add("血糖异常");
            }
        }
        vo.setAbnormalIndicators(abnormalIndicators);
        
        return vo;
    }
    
    /**
     * 评估血压状态
     * @param systolicPressure 收缩压
     * @param diastolicPressure 舒张压
     * @return 血压状态
     */
    private String evaluateBloodPressure(Integer systolicPressure, Integer diastolicPressure) {
        if (systolicPressure < 90 || diastolicPressure < 60) {
            return "偏低";
        } else if (systolicPressure >= 140 || diastolicPressure >= 90) {
            return "偏高";
        } else if (systolicPressure >= 130 || diastolicPressure >= 85) {
            return "正常高值";
        } else {
            return "正常";
        }
    }
    
    /**
     * 评估心率状态
     * @param heartRate 心率
     * @return 心率状态
     */
    private String evaluateHeartRate(Integer heartRate) {
        if (heartRate < 60) {
            return "偏低";
        } else if (heartRate > 100) {
            return "偏高";
        } else {
            return "正常";
        }
    }
    
    /**
     * 评估血糖状态
     * @param bloodSugar 血糖
     * @return 血糖状态
     */
    private String evaluateBloodSugar(BigDecimal bloodSugar) {
        if (bloodSugar.compareTo(new BigDecimal("3.9")) < 0) {
            return "偏低";
        } else if (bloodSugar.compareTo(new BigDecimal("6.1")) > 0) {
            return "偏高";
        } else {
            return "正常";
        }
    }
}