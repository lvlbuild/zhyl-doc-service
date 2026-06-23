package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.InterventionQueryDTO;
import com.cdut.zhyldocservice.dto.InterventionRecordDTO;
import com.cdut.zhyldocservice.entity.Doctor;
import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.entity.FollowupRecord;
import com.cdut.zhyldocservice.entity.InterventionRecord;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.DoctorMapper;
import com.cdut.zhyldocservice.mapper.ElderMapper;
import com.cdut.zhyldocservice.mapper.FollowupRecordMapper;
import com.cdut.zhyldocservice.mapper.InterventionRecordMapper;
import com.cdut.zhyldocservice.service.InterventionService;
import com.cdut.zhyldocservice.vo.InterventionRecordVO;
import com.cdut.zhyldocservice.vo.InterventionStatisticsVO;
import com.cdut.zhyldocservice.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 干预记录服务实现类
 * 提供干预记录的增删改查功能
 */
@Slf4j
@Service
public class InterventionServiceImpl implements InterventionService {
    
    @Resource
    private InterventionRecordMapper interventionRecordMapper;
    
    @Resource
    private FollowupRecordMapper followupRecordMapper;
    
    @Resource
    private ElderMapper elderMapper;
    
    @Resource
    private DoctorMapper doctorMapper;
    
    @Override
    @Transactional
    public Long createIntervention(InterventionRecordDTO recordDTO) {
        // 检查随访记录是否存在
        FollowupRecord followupRecord = followupRecordMapper.selectByRecordId(recordDTO.getRecordId());
        if (followupRecord == null) {
            throw new BusinessException("随访记录不存在");
        }
        
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(recordDTO.getElderId());
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        // 检查医生是否存在
        Doctor doctor = doctorMapper.selectByDoctorId(recordDTO.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        // 创建干预记录
        InterventionRecord record = new InterventionRecord();
        BeanUtils.copyProperties(recordDTO, record);
        record.setCreatedAt(LocalDateTime.now());
        
        int rows = interventionRecordMapper.insert(record);
        if (rows <= 0) {
            throw new BusinessException("创建干预记录失败");
        }
        
        log.info("创建干预记录成功: interventionId={}, elderId={}, type={}", 
                record.getInterventionId(), record.getElderId(), record.getInterventionType());
        return record.getInterventionId();
    }
    
    @Override
    @Transactional
    public boolean updateIntervention(InterventionRecordDTO recordDTO) {
        // 检查干预记录是否存在
        InterventionRecord existingRecord = interventionRecordMapper.selectByInterventionId(recordDTO.getInterventionId());
        if (existingRecord == null) {
            throw new BusinessException("干预记录不存在");
        }
        
        // 更新干预记录
        InterventionRecord record = new InterventionRecord();
        BeanUtils.copyProperties(recordDTO, record);
        
        int rows = interventionRecordMapper.update(record);
        if (rows <= 0) {
            throw new BusinessException("更新干预记录失败");
        }
        
        log.info("更新干预记录成功: interventionId={}", record.getInterventionId());
        return true;
    }
    
    @Override
    public InterventionRecordVO getInterventionDetail(Long interventionId) {
        InterventionRecord record = interventionRecordMapper.selectByInterventionId(interventionId);
        if (record == null) {
            throw new BusinessException("干预记录不存在");
        }
        
        return convertToVO(record);
    }
    
    @Override
    public PageResult<InterventionRecordVO> getInterventionPage(InterventionQueryDTO queryDTO) {
        // 计算偏移量
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        
        // 查询总数
        long total = interventionRecordMapper.countByCondition(
                queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getRecordId(),
                queryDTO.getInterventionType(), queryDTO.getStartTime(), queryDTO.getEndTime());
        
        // 查询列表
        List<InterventionRecord> records = interventionRecordMapper.selectByCondition(
                queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getRecordId(),
                queryDTO.getInterventionType(), queryDTO.getStartTime(), queryDTO.getEndTime(),
                offset, queryDTO.getPageSize());
        
        // 转换为VO
        List<InterventionRecordVO> voList = records.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(total, queryDTO.getPageNum(), queryDTO.getPageSize(), voList);
    }
    
    @Override
    public List<InterventionRecordVO> getInterventionsByElderId(Long elderId) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(elderId);
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        List<InterventionRecord> records = interventionRecordMapper.selectByElderId(elderId);
        return records.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<InterventionRecordVO> getInterventionsByRecordId(Long recordId) {
        List<InterventionRecord> records = interventionRecordMapper.selectByRecordId(recordId);
        return records.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public boolean deleteIntervention(Long interventionId) {
        InterventionRecord record = interventionRecordMapper.selectByInterventionId(interventionId);
        if (record == null) {
            throw new BusinessException("干预记录不存在");
        }
        
        int rows = interventionRecordMapper.delete(interventionId);
        if (rows <= 0) {
            throw new BusinessException("删除干预记录失败");
        }
        
        log.info("删除干预记录成功: interventionId={}", interventionId);
        return true;
    }
    
    @Override
    public InterventionStatisticsVO getStatistics(Long elderId, Long doctorId) {
        InterventionStatisticsVO statistics = new InterventionStatisticsVO();
        
        // 统计各类型数量
        List<Map<String, Object>> typeCounts = interventionRecordMapper.countByType(elderId, doctorId);
        Map<String, Integer> typeStatistics = new HashMap<>();
        int totalCount = 0;
        
        for (Map<String, Object> typeCount : typeCounts) {
            String type = (String) typeCount.get("intervention_type");
            Integer count = ((Number) typeCount.get("count")).intValue();
            typeStatistics.put(type, count);
            totalCount += count;
        }
        
        statistics.setTotalCount(totalCount);
        statistics.setTypeStatistics(typeStatistics);
        
        return statistics;
    }
    
    /**
     * 将干预记录实体转换为VO
     * @param record 干预记录实体
     * @return 干预记录VO
     */
    private InterventionRecordVO convertToVO(InterventionRecord record) {
        InterventionRecordVO vo = new InterventionRecordVO();
        BeanUtils.copyProperties(record, vo);
        
        // 设置干预类型描述
        vo.setInterventionTypeDesc(getInterventionTypeDesc(record.getInterventionType()));
        
        // 设置随访内容摘要
        FollowupRecord followupRecord = followupRecordMapper.selectByRecordId(record.getRecordId());
        if (followupRecord != null) {
            String content = followupRecord.getContent();
            vo.setFollowupContent(content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content);
        }
        
        // 设置老人姓名
        Elder elder = elderMapper.selectByElderId(record.getElderId());
        if (elder != null) {
            vo.setElderName(elder.getName());
        }
        
        // 设置医生姓名
        Doctor doctor = doctorMapper.selectByDoctorId(record.getDoctorId());
        if (doctor != null) {
            vo.setDoctorName(doctor.getName());
        }
        
        return vo;
    }
    
    /**
     * 获取干预类型描述
     * @param type 干预类型
     * @return 类型描述
     */
    private String getInterventionTypeDesc(String type) {
        if (type == null) {
            return "未知";
        }
        switch (type) {
            case "MEDICATION":
                return "用药调整";
            case "DIET":
                return "饮食指导";
            case "PSYCHOLOGICAL":
                return "心理干预";
            case "REHABILITATION":
                return "康复指导";
            case "REFERRAL":
                return "转诊建议";
            default:
                return type;
        }
    }
}