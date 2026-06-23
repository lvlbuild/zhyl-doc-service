package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.AssessmentQueryDTO;
import com.cdut.zhyldocservice.dto.HealthAssessmentDTO;
import com.cdut.zhyldocservice.entity.Doctor;
import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.entity.HealthAssessment;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.DoctorMapper;
import com.cdut.zhyldocservice.mapper.ElderMapper;
import com.cdut.zhyldocservice.mapper.HealthAssessmentMapper;
import com.cdut.zhyldocservice.service.HealthAssessmentService;
import com.cdut.zhyldocservice.util.ExcelUtil;
import com.cdut.zhyldocservice.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 健康评估服务实现类
 * 提供健康评估的增删改查和自动计算功能
 */
@Slf4j
@Service
public class HealthAssessmentServiceImpl implements HealthAssessmentService {
    
    @Resource
    private HealthAssessmentMapper healthAssessmentMapper;
    
    @Resource
    private ElderMapper elderMapper;
    
    @Resource
    private DoctorMapper doctorMapper;
    
    @Override
    @Transactional
    public Long createAssessment(HealthAssessmentDTO assessmentDTO) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(assessmentDTO.getElderId());
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        // 检查医生是否存在
        Doctor doctor = doctorMapper.selectByDoctorId(assessmentDTO.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        // 创建评估记录
        HealthAssessment assessment = new HealthAssessment();
        assessment.setElderId(assessmentDTO.getElderId());
        assessment.setDoctorId(assessmentDTO.getDoctorId());
        assessment.setAssessmentType(assessmentDTO.getAssessmentType());
        assessment.setRawScore(assessmentDTO.getRawScore());
        assessment.setCreatedAt(LocalDateTime.now());
        
        // 系统自动计算风险分数、生成评估结论和健康建议
        calculateAssessmentResult(assessment, assessmentDTO.getRawScore(), assessmentDTO.getMaxScore());
        
        int rows = healthAssessmentMapper.insert(assessment);
        if (rows <= 0) {
            throw new BusinessException("创建健康评估失败");
        }
        
        log.info("创建健康评估成功: assessmentId={}, elderId={}, type={}, riskLevel={}", 
                assessment.getAssessmentId(), assessment.getElderId(), 
                assessment.getAssessmentType(), assessment.getRiskLevel());
        return assessment.getAssessmentId();
    }
    
    @Override
    @Transactional
    public boolean updateAssessment(HealthAssessmentDTO assessmentDTO) {
        // 检查评估记录是否存在
        HealthAssessment existingAssessment = healthAssessmentMapper.selectByAssessmentId(assessmentDTO.getAssessmentId());
        if (existingAssessment == null) {
            throw new BusinessException("健康评估记录不存在");
        }
        
        // 更新评估记录
        HealthAssessment assessment = new HealthAssessment();
        assessment.setAssessmentId(assessmentDTO.getAssessmentId());
        assessment.setAssessmentType(assessmentDTO.getAssessmentType());
        assessment.setRawScore(assessmentDTO.getRawScore());
        
        // 重新计算风险分数
        calculateAssessmentResult(assessment, assessmentDTO.getRawScore(), assessmentDTO.getMaxScore());
        
        int rows = healthAssessmentMapper.update(assessment);
        if (rows <= 0) {
            throw new BusinessException("更新健康评估失败");
        }
        
        log.info("更新健康评估成功: assessmentId={}", assessment.getAssessmentId());
        return true;
    }
    
    @Override
    public HealthAssessmentVO getAssessmentDetail(Long assessmentId) {
        HealthAssessment assessment = healthAssessmentMapper.selectByAssessmentId(assessmentId);
        if (assessment == null) {
            throw new BusinessException("健康评估记录不存在");
        }
        
        return convertToVO(assessment);
    }
    
    @Override
    public PageResult<HealthAssessmentVO> getAssessmentPage(AssessmentQueryDTO queryDTO) {
        // 计算偏移量
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        
        // 查询总数
        long total = healthAssessmentMapper.countByCondition(
                queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getAssessmentType(),
                queryDTO.getRiskLevel(), queryDTO.getStartTime(), queryDTO.getEndTime());
        
        // 查询列表
        List<HealthAssessment> assessments = healthAssessmentMapper.selectByCondition(
                queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getAssessmentType(),
                queryDTO.getRiskLevel(), queryDTO.getStartTime(), queryDTO.getEndTime(),
                offset, queryDTO.getPageSize());
        
        // 转换为VO
        List<HealthAssessmentVO> voList = assessments.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(total, queryDTO.getPageNum(), queryDTO.getPageSize(), voList);
    }
    
    @Override
    public List<HealthAssessmentVO> getAssessmentTimeline(Long elderId) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(elderId);
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        List<HealthAssessment> assessments = healthAssessmentMapper.selectByElderId(elderId);
        return assessments.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<HealthAssessmentVO> getAssessmentsByType(Long elderId, String assessmentType) {
        List<HealthAssessment> assessments = healthAssessmentMapper.selectByElderAndType(elderId, assessmentType);
        return assessments.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public boolean deleteAssessment(Long assessmentId) {
        HealthAssessment assessment = healthAssessmentMapper.selectByAssessmentId(assessmentId);
        if (assessment == null) {
            throw new BusinessException("健康评估记录不存在");
        }
        
        int rows = healthAssessmentMapper.delete(assessmentId);
        if (rows <= 0) {
            throw new BusinessException("删除健康评估失败");
        }
        
        log.info("删除健康评估成功: assessmentId={}", assessmentId);
        return true;
    }
    
    @Override
    public AssessmentStatisticsVO getStatistics(Long elderId, Long doctorId) {
        AssessmentStatisticsVO statistics = new AssessmentStatisticsVO();
        
        // 统计各风险等级数量
        List<Map<String, Object>> riskLevelCounts = healthAssessmentMapper.countByRiskLevel(elderId, doctorId);
        Map<String, Integer> riskLevelStatistics = new HashMap<>();
        int totalCount = 0;
        
        for (Map<String, Object> riskLevelCount : riskLevelCounts) {
            String riskLevel = (String) riskLevelCount.get("risk_level");
            Integer count = ((Number) riskLevelCount.get("count")).intValue();
            riskLevelStatistics.put(riskLevel, count);
            totalCount += count;
        }
        
        statistics.setTotalCount(totalCount);
        statistics.setRiskLevelStatistics(riskLevelStatistics);
        
        // 统计各评估类型数量
        List<Map<String, Object>> typeCounts = healthAssessmentMapper.countByType(elderId, doctorId);
        Map<String, Integer> typeStatistics = new HashMap<>();
        for (Map<String, Object> typeCount : typeCounts) {
            String type = (String) typeCount.get("assessment_type");
            Integer count = ((Number) typeCount.get("count")).intValue();
            typeStatistics.put(type, count);
        }
        statistics.setTypeStatistics(typeStatistics);
        
        return statistics;
    }
    
    @Override
    public void exportAssessmentReport(AssessmentQueryDTO queryDTO, HttpServletResponse response) {
        // 查询评估列表
        List<HealthAssessment> assessments = healthAssessmentMapper.selectByCondition(
                queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getAssessmentType(),
                queryDTO.getRiskLevel(), queryDTO.getStartTime(), queryDTO.getEndTime(),
                0, 1000); // 最多导出1000条
        
        // 转换为Excel导出VO
        List<AssessmentExcelVO> excelList = assessments.stream().map(assessment -> {
            AssessmentExcelVO excelVO = new AssessmentExcelVO();
            excelVO.setAssessmentId(assessment.getAssessmentId());
            excelVO.setAssessmentTypeDesc(getAssessmentTypeDesc(assessment.getAssessmentType()));
            excelVO.setRawScore(assessment.getRawScore());
            excelVO.setRiskScore(assessment.getRiskScore());
            excelVO.setRiskLevelDesc(getRiskLevelDesc(assessment.getRiskLevel()));
            excelVO.setResult(assessment.getResult());
            excelVO.setAdvice(assessment.getAdvice());
            
            // 设置老人姓名
            Elder elder = elderMapper.selectByElderId(assessment.getElderId());
            if (elder != null) {
                excelVO.setElderName(elder.getName());
            }
            
            // 格式化时间
            if (assessment.getCreatedAt() != null) {
                excelVO.setCreatedAt(assessment.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            
            return excelVO;
        }).collect(Collectors.toList());
        
        // 导出Excel
        ExcelUtil.export(response, "健康评估报告", "评估记录", AssessmentExcelVO.class, excelList);
    }
    
    /**
     * 系统自动计算风险分数，生成评估结论与健康建议
     * @param assessment 评估实体
     * @param rawScore 原始得分
     * @param maxScore 最高分
     */
    private void calculateAssessmentResult(HealthAssessment assessment, Integer rawScore, Integer maxScore) {
        String type = assessment.getAssessmentType();
        int riskScore;
        String riskLevel;
        String result;
        String advice;
        
        switch (type) {
            case "ADL": // 日常生活自理能力评估（满分100，分数越高越独立）
                riskScore = 100 - (rawScore * 100 / maxScore); // 转换为风险分（越高越危险）
                if (rawScore >= 80) {
                    riskLevel = "LOW";
                    result = "自理能力良好，日常生活基本独立";
                    advice = "继续保持现有生活方式，适当锻炼";
                } else if (rawScore >= 40) {
                    riskLevel = "MEDIUM";
                    result = "自理能力中等，部分活动需要协助";
                    advice = "建议家人协助日常生活，定期评估";
                } else {
                    riskLevel = "HIGH";
                    result = "自理能力较差，需要全面照护";
                    advice = "建议专业护理介入，加强照护";
                }
                break;
                
            case "MMSE": // 简易智力状态检查（满分30，分数越高认知越好）
                riskScore = 100 - (rawScore * 100 / maxScore);
                if (rawScore >= 27) {
                    riskLevel = "LOW";
                    result = "认知功能正常";
                    advice = "保持社交活动，继续认知训练";
                } else if (rawScore >= 21) {
                    riskLevel = "MEDIUM";
                    result = "轻度认知障碍";
                    advice = "建议认知训练，定期复查，关注记忆力变化";
                } else {
                    riskLevel = "HIGH";
                    result = "中重度认知障碍";
                    advice = "建议专科就诊，加强安全防护，家属陪伴";
                }
                break;
                
            case "FALL_RISK": // 跌倒风险评估（分数越高风险越高）
                riskScore = rawScore * 100 / maxScore;
                if (rawScore <= maxScore * 0.25) {
                    riskLevel = "LOW";
                    result = "跌倒风险较低";
                    advice = "注意日常防滑，适当运动增强平衡能力";
                } else if (rawScore <= maxScore * 0.5) {
                    riskLevel = "MEDIUM";
                    result = "跌倒风险中等";
                    advice = "建议使用助行器，改善家居环境，避免独自外出";
                } else {
                    riskLevel = "HIGH";
                    result = "跌倒风险较高";
                    advice = "强烈建议专人陪护，使用轮椅，消除环境隐患";
                }
                break;
                
            case "NUTRITION": // 营养状况评估（分数越低营养越差）
                riskScore = 100 - (rawScore * 100 / maxScore);
                if (rawScore >= maxScore * 0.8) {
                    riskLevel = "LOW";
                    result = "营养状况良好";
                    advice = "保持均衡饮食，适量补充蛋白质和维生素";
                } else if (rawScore >= maxScore * 0.5) {
                    riskLevel = "MEDIUM";
                    result = "有营养不良风险";
                    advice = "建议营养师指导，增加高蛋白食物摄入";
                } else {
                    riskLevel = "HIGH";
                    result = "营养不良";
                    advice = "建议营养干预，必要时肠内营养支持";
                }
                break;
                
            case "DEPRESSION": // 抑郁评估（分数越高抑郁越严重）
                riskScore = rawScore * 100 / maxScore;
                if (rawScore <= maxScore * 0.25) {
                    riskLevel = "LOW";
                    result = "无明显抑郁症状";
                    advice = "保持社交活动，家人多陪伴关心";
                } else if (rawScore <= maxScore * 0.5) {
                    riskLevel = "MEDIUM";
                    result = "轻度抑郁倾向";
                    advice = "建议心理咨询，增加户外活动，关注情绪变化";
                } else {
                    riskLevel = "HIGH";
                    result = "中重度抑郁";
                    advice = "建议精神科就诊，必要时药物治疗，加强监护";
                }
                break;
                
            case "PRESSURE_SORE": // 压疮风险评估（分数越高风险越高）
                riskScore = rawScore * 100 / maxScore;
                if (rawScore <= maxScore * 0.25) {
                    riskLevel = "LOW";
                    result = "压疮风险较低";
                    advice = "定时翻身，保持皮肤清洁干燥";
                } else if (rawScore <= maxScore * 0.5) {
                    riskLevel = "MEDIUM";
                    result = "压疮风险中等";
                    advice = "建议每2小时翻身，使用气垫床，加强营养";
                } else {
                    riskLevel = "HIGH";
                    result = "压疮风险较高";
                    advice = "建议专业护理，定时翻身，使用防压疮床垫";
                }
                break;
                
            case "PAIN": // 疼痛评估（分数越高疼痛越严重）
                riskScore = rawScore * 100 / maxScore;
                if (rawScore <= maxScore * 0.25) {
                    riskLevel = "LOW";
                    result = "轻微疼痛";
                    advice = "注意休息，可适当热敷缓解";
                } else if (rawScore <= maxScore * 0.5) {
                    riskLevel = "MEDIUM";
                    result = "中度疼痛";
                    advice = "建议药物止痛，物理治疗，定期评估";
                } else {
                    riskLevel = "HIGH";
                    result = "重度疼痛";
                    advice = "建议专科治疗，调整止痛方案，关注生活质量";
                }
                break;
                
            default:
                riskScore = rawScore * 100 / maxScore;
                riskLevel = riskScore <= 40 ? "LOW" : (riskScore <= 70 ? "MEDIUM" : "HIGH");
                result = "评估完成";
                advice = "请根据评估结果采取相应措施";
                break;
        }
        
        assessment.setRiskScore(riskScore);
        assessment.setRiskLevel(riskLevel);
        assessment.setResult(result);
        assessment.setAdvice(advice);
    }
    
    /**
     * 将评估实体转换为VO
     * @param assessment 评估实体
     * @return 评估VO
     */
    private HealthAssessmentVO convertToVO(HealthAssessment assessment) {
        HealthAssessmentVO vo = new HealthAssessmentVO();
        BeanUtils.copyProperties(assessment, vo);
        
        // 设置评估类型描述
        vo.setAssessmentTypeDesc(getAssessmentTypeDesc(assessment.getAssessmentType()));
        
        // 设置风险等级描述
        vo.setRiskLevelDesc(getRiskLevelDesc(assessment.getRiskLevel()));
        
        // 设置老人姓名
        Elder elder = elderMapper.selectByElderId(assessment.getElderId());
        if (elder != null) {
            vo.setElderName(elder.getName());
        }
        
        // 设置医生姓名
        Doctor doctor = doctorMapper.selectByDoctorId(assessment.getDoctorId());
        if (doctor != null) {
            vo.setDoctorName(doctor.getName());
        }
        
        return vo;
    }
    
    /**
     * 获取评估类型描述
     * @param type 评估类型
     * @return 类型描述
     */
    private String getAssessmentTypeDesc(String type) {
        if (type == null) {
            return "未知";
        }
        switch (type) {
            case "ADL": return "日常生活自理能力评估";
            case "MMSE": return "简易智力状态检查";
            case "FALL_RISK": return "跌倒风险评估";
            case "NUTRITION": return "营养状况评估";
            case "DEPRESSION": return "抑郁评估";
            case "PRESSURE_SORE": return "压疮风险评估";
            case "PAIN": return "疼痛评估";
            default: return type;
        }
    }
    
    /**
     * 获取风险等级描述
     * @param level 风险等级
     * @return 等级描述
     */
    private String getRiskLevelDesc(String level) {
        if (level == null) {
            return "未知";
        }
        switch (level) {
            case "LOW": return "低风险";
            case "MEDIUM": return "中风险";
            case "HIGH": return "高风险";
            default: return level;
        }
    }
}