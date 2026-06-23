package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.InterventionRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 干预记录Mapper接口
 * 提供干预记录表的数据库操作
 */
@Mapper
public interface InterventionRecordMapper {
    
    /**
     * 根据干预ID查询干预记录
     * @param interventionId 干预ID
     * @return 干预记录信息
     */
    InterventionRecord selectByInterventionId(@Param("interventionId") Long interventionId);
    
    /**
     * 根据随访记录ID查询干预记录列表
     * @param recordId 随访记录ID
     * @return 干预记录列表
     */
    List<InterventionRecord> selectByRecordId(@Param("recordId") Long recordId);
    
    /**
     * 根据老人ID查询干预记录列表（按时间倒序）
     * @param elderId 老人ID
     * @return 干预记录列表
     */
    List<InterventionRecord> selectByElderId(@Param("elderId") Long elderId);
    
    /**
     * 根据医生ID查询干预记录列表（按时间倒序）
     * @param doctorId 医生ID
     * @return 干预记录列表
     */
    List<InterventionRecord> selectByDoctorId(@Param("doctorId") Long doctorId);
    
    /**
     * 根据条件分页查询干预记录
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param recordId 随访记录ID（可选）
     * @param interventionType 干预类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 干预记录列表
     */
    List<InterventionRecord> selectByCondition(@Param("elderId") Long elderId, 
                                               @Param("doctorId") Long doctorId,
                                               @Param("recordId") Long recordId,
                                               @Param("interventionType") String interventionType,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime,
                                               @Param("offset") Integer offset, 
                                               @Param("limit") Integer limit);
    
    /**
     * 根据条件查询干预记录总数
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param recordId 随访记录ID（可选）
     * @param interventionType 干预类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 总数
     */
    long countByCondition(@Param("elderId") Long elderId, 
                          @Param("doctorId") Long doctorId,
                          @Param("recordId") Long recordId,
                          @Param("interventionType") String interventionType,
                          @Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);
    
    /**
     * 插入干预记录
     * @param record 干预记录信息
     * @return 影响行数
     */
    int insert(InterventionRecord record);
    
    /**
     * 更新干预记录
     * @param record 干预记录信息
     * @return 影响行数
     */
    int update(InterventionRecord record);
    
    /**
     * 删除干预记录
     * @param interventionId 干预ID
     * @return 影响行数
     */
    int delete(@Param("interventionId") Long interventionId);
    
    /**
     * 统计各类型干预记录数量
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @return 统计结果，key: intervention_type, value: count
     */
    List<Map<String, Object>> countByType(@Param("elderId") Long elderId, 
                                          @Param("doctorId") Long doctorId);
}