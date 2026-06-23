package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.HealthAssessment;
import com.cdut.zhyldocservice.vo.HealthAssessmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 健康评估Mapper接口
 * 提供健康评估表的数据库操作
 */
@Mapper
public interface HealthAssessmentMapper {
    
    /**
     * 根据评估ID查询健康评估
     * @param assessmentId 评估ID
     * @return 健康评估信息
     */
    HealthAssessment selectByAssessmentId(@Param("assessmentId") Long assessmentId);
    
    /**
     * 根据老人ID查询健康评估列表（按时间倒序）
     * @param elderId 老人ID
     * @return 健康评估列表
     */
    List<HealthAssessment> selectByElderId(@Param("elderId") Long elderId);
    
    /**
     * 根据老人ID和评估类型查询健康评估列表
     * @param elderId 老人ID
     * @param assessmentType 评估类型
     * @return 健康评估列表
     */
    List<HealthAssessment> selectByElderAndType(@Param("elderId") Long elderId, 
                                                @Param("assessmentType") String assessmentType);
    
    /**
     * 根据医生ID查询健康评估列表
     * @param doctorId 医生ID
     * @return 健康评估列表
     */
    List<HealthAssessment> selectByDoctorId(@Param("doctorId") Long doctorId);
    
    /**
     * 根据条件分页查询健康评估
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param assessmentType 评估类型（可选）
     * @param riskLevel 风险等级（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 健康评估列表
     */
    List<HealthAssessment> selectByCondition(@Param("elderId") Long elderId, 
                                             @Param("doctorId") Long doctorId,
                                             @Param("assessmentType") String assessmentType,
                                             @Param("riskLevel") String riskLevel,
                                             @Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime,
                                             @Param("offset") Integer offset, 
                                             @Param("limit") Integer limit);
    
    /**
     * 根据条件查询健康评估总数
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param assessmentType 评估类型（可选）
     * @param riskLevel 风险等级（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 总数
     */
    long countByCondition(@Param("elderId") Long elderId, 
                          @Param("doctorId") Long doctorId,
                          @Param("assessmentType") String assessmentType,
                          @Param("riskLevel") String riskLevel,
                          @Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);
    
    /**
     * 插入健康评估
     * @param assessment 健康评估信息
     * @return 影响行数
     */
    int insert(HealthAssessment assessment);
    
    /**
     * 更新健康评估
     * @param assessment 健康评估信息
     * @return 影响行数
     */
    int update(HealthAssessment assessment);
    
    /**
     * 删除健康评估
     * @param assessmentId 评估ID
     * @return 影响行数
     */
    int delete(@Param("assessmentId") Long assessmentId);
    
    /**
     * 统计各风险等级数量
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @return 统计结果
     */
    List<Map<String, Object>> countByRiskLevel(@Param("elderId") Long elderId, 
                                               @Param("doctorId") Long doctorId);
    
    /**
     * 统计各评估类型数量
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @return 统计结果
     */
    List<Map<String, Object>> countByType(@Param("elderId") Long elderId, 
                                          @Param("doctorId") Long doctorId);
    
    /**
     * 统计医生本月评估数量
     * @param doctorId 医生ID
     * @param startTime 本月开始时间
     * @param endTime 本月结束时间
     * @return 本月评估数量
     */
    int countMonthlyByDoctorId(@Param("doctorId") Long doctorId,
                               @Param("startTime") LocalDateTime startTime,
                               @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据评估ID查询健康评估（关联老人和医生信息）
     * @param assessmentId 评估ID
     * @return 健康评估信息（包含老人和医生信息）
     */
    HealthAssessmentVO selectByAssessmentIdWithRelations(@Param("assessmentId") Long assessmentId);
    
    /**
     * 根据老人ID查询健康评估列表（关联老人和医生信息）
     * @param elderId 老人ID
     * @return 健康评估列表（包含老人和医生信息）
     */
    List<HealthAssessmentVO> selectByElderIdWithRelations(@Param("elderId") Long elderId);
    
    /**
     * 根据医生ID查询健康评估列表（关联老人和医生信息）
     * @param doctorId 医生ID
     * @return 健康评估列表（包含老人和医生信息）
     */
    List<HealthAssessmentVO> selectByDoctorIdWithRelations(@Param("doctorId") Long doctorId);
    
    /**
     * 根据条件分页查询健康评估（关联老人和医生信息）
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param assessmentType 评估类型（可选）
     * @param riskLevel 风险等级（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 健康评估列表（包含老人和医生信息）
     */
    List<HealthAssessmentVO> selectByConditionWithRelations(@Param("elderId") Long elderId, 
                                                            @Param("doctorId") Long doctorId,
                                                            @Param("assessmentType") String assessmentType,
                                                            @Param("riskLevel") String riskLevel,
                                                            @Param("startTime") LocalDateTime startTime,
                                                            @Param("endTime") LocalDateTime endTime,
                                                            @Param("offset") Integer offset, 
                                                            @Param("limit") Integer limit);
}