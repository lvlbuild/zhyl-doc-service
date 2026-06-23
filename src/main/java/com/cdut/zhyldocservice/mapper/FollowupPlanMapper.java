package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.FollowupPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 随访计划Mapper接口
 * 提供随访计划表的数据库操作
 */
@Mapper
public interface FollowupPlanMapper {
    
    /**
     * 根据计划ID查询随访计划
     * @param planId 计划ID
     * @return 随访计划信息
     */
    FollowupPlan selectByPlanId(@Param("planId") Long planId);
    
    /**
     * 根据老人ID查询随访计划列表
     * @param elderId 老人ID
     * @return 随访计划列表
     */
    List<FollowupPlan> selectByElderId(@Param("elderId") Long elderId);
    
    /**
     * 根据医生ID查询随访计划列表
     * @param doctorId 医生ID
     * @return 随访计划列表
     */
    List<FollowupPlan> selectByDoctorId(@Param("doctorId") Long doctorId);
    
    /**
     * 根据条件分页查询随访计划
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param status 计划状态（可选）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 随访计划列表
     */
    List<FollowupPlan> selectByCondition(@Param("elderId") Long elderId, 
                                         @Param("doctorId") Long doctorId,
                                         @Param("status") String status,
                                         @Param("offset") Integer offset, 
                                         @Param("limit") Integer limit);
    
    /**
     * 根据条件查询随访计划总数
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @param status 计划状态（可选）
     * @return 总数
     */
    long countByCondition(@Param("elderId") Long elderId, 
                          @Param("doctorId") Long doctorId,
                          @Param("status") String status);
    
    /**
     * 查询即将到期的随访计划（3天内）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 即将到期的计划列表
     */
    List<FollowupPlan> selectExpiringPlans(@Param("startDate") LocalDate startDate, 
                                           @Param("endDate") LocalDate endDate);
    
    /**
     * 插入随访计划
     * @param plan 随访计划信息
     * @return 影响行数
     */
    int insert(FollowupPlan plan);
    
    /**
     * 更新随访计划
     * @param plan 随访计划信息
     * @return 影响行数
     */
    int update(FollowupPlan plan);
    
    /**
     * 删除随访计划
     * @param planId 计划ID
     * @return 影响行数
     */
    int delete(@Param("planId") Long planId);
    
    /**
     * 统计各状态随访计划数量
     * @param doctorId 医生ID（可选）
     * @return 统计结果，key: status, value: count
     */
    List<Map<String, Object>> countByStatus(@Param("doctorId") Long doctorId);
    
    /**
     * 统计医生进行中的随访计划数量
     * @param doctorId 医生ID
     * @return 进行中的计划数量
     */
    int countActiveByDoctorId(@Param("doctorId") Long doctorId);
}