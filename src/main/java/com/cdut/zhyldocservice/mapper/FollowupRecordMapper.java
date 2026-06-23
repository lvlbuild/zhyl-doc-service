package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.FollowupRecord;
import com.cdut.zhyldocservice.vo.FollowupRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 随访记录Mapper接口
 * 提供随访记录表的数据库操作
 */
@Mapper
public interface FollowupRecordMapper {
    
    /**
     * 根据记录ID查询随访记录
     * @param recordId 记录ID
     * @return 随访记录信息
     */
    FollowupRecord selectByRecordId(@Param("recordId") Long recordId);
    
    /**
     * 根据计划ID查询随访记录列表（按时间倒序）
     * @param planId 计划ID
     * @return 随访记录列表
     */
    List<FollowupRecord> selectByPlanId(@Param("planId") Long planId);
    
    /**
     * 根据老人ID查询随访记录列表（按时间倒序）
     * @param elderId 老人ID
     * @return 随访记录列表
     */
    List<FollowupRecord> selectByElderId(@Param("elderId") Long elderId);
    
    /**
     * 根据医生ID查询随访记录列表（按时间倒序）
     * @param doctorId 医生ID
     * @return 随访记录列表
     */
    List<FollowupRecord> selectByDoctorId(@Param("doctorId") Long doctorId);
    
    /**
     * 根据条件分页查询随访记录
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param planId 计划ID（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 随访记录列表
     */
    List<FollowupRecord> selectByCondition(@Param("elderId") Long elderId, 
                                           @Param("doctorId") Long doctorId,
                                           @Param("planId") Long planId,
                                           @Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime,
                                           @Param("offset") Integer offset, 
                                           @Param("limit") Integer limit);
    
    /**
     * 根据条件查询随访记录总数
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param planId 计划ID（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 总数
     */
    long countByCondition(@Param("elderId") Long elderId, 
                          @Param("doctorId") Long doctorId,
                          @Param("planId") Long planId,
                          @Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);
    
    /**
     * 插入随访记录
     * @param record 随访记录信息
     * @return 影响行数
     */
    int insert(FollowupRecord record);
    
    /**
     * 更新随访记录
     * @param record 随访记录信息
     * @return 影响行数
     */
    int update(FollowupRecord record);
    
    /**
     * 删除随访记录
     * @param recordId 记录ID
     * @return 影响行数
     */
    int delete(@Param("recordId") Long recordId);
    
    /**
     * 统计随访记录数量（按随访方式）
     * @param doctorId 医生ID（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 统计结果
     */
    List<Map<String, Object>> countByFollowupType(@Param("doctorId") Long doctorId,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据记录ID查询随访记录（关联老人、医生和计划信息）
     * @param recordId 记录ID
     * @return 随访记录信息（包含老人、医生和计划信息）
     */
    FollowupRecordVO selectByRecordIdWithRelations(@Param("recordId") Long recordId);
    
    /**
     * 根据计划ID查询随访记录列表（关联老人、医生和计划信息）
     * @param planId 计划ID
     * @return 随访记录列表（包含老人、医生和计划信息）
     */
    List<FollowupRecordVO> selectByPlanIdWithRelations(@Param("planId") Long planId);
    
    /**
     * 根据老人ID查询随访记录列表（关联老人、医生和计划信息）
     * @param elderId 老人ID
     * @return 随访记录列表（包含老人、医生和计划信息）
     */
    List<FollowupRecordVO> selectByElderIdWithRelations(@Param("elderId") Long elderId);
    
    /**
     * 根据医生ID查询随访记录列表（关联老人、医生和计划信息）
     * @param doctorId 医生ID
     * @return 随访记录列表（包含老人、医生和计划信息）
     */
    List<FollowupRecordVO> selectByDoctorIdWithRelations(@Param("doctorId") Long doctorId);
    
    /**
     * 根据条件分页查询随访记录（关联老人、医生和计划信息）
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param planId 计划ID（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 随访记录列表（包含老人、医生和计划信息）
     */
    List<FollowupRecordVO> selectByConditionWithRelations(@Param("elderId") Long elderId, 
                                                          @Param("doctorId") Long doctorId,
                                                          @Param("planId") Long planId,
                                                          @Param("startTime") LocalDateTime startTime,
                                                          @Param("endTime") LocalDateTime endTime,
                                                          @Param("offset") Integer offset, 
                                                          @Param("limit") Integer limit);
}