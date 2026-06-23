package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.HealthAlert;
import com.cdut.zhyldocservice.vo.HealthAlertVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 健康预警Mapper接口
 * 提供健康预警表的数据库操作
 */
@Mapper
public interface HealthAlertMapper {
    
    /**
     * 根据预警ID查询预警
     * @param alertId 预警ID
     * @return 预警信息
     */
    HealthAlert selectByAlertId(@Param("alertId") Long alertId);
    
    /**
     * 根据老人ID查询预警列表（按时间倒序）
     * @param elderId 老人ID
     * @return 预警列表
     */
    List<HealthAlert> selectByElderId(@Param("elderId") Long elderId);
    
    /**
     * 查询未处理的预警列表（按时间倒序）
     * @return 预警列表
     */
    List<HealthAlert> selectUnhandledAlerts();
    
    /**
     * 查询指定时间之前创建的未处理预警列表
     * @param thresholdTime 阈值时间
     * @return 预警列表
     */
    List<HealthAlert> selectUnhandledAlertsBefore(@Param("thresholdTime") LocalDateTime thresholdTime);
    
    /**
     * 分页查询预警列表（支持多条件检索）
     * @param elderId 老人ID
     * @param alertLevel 预警级别
     * @param handled 处理状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 预警列表
     */
    List<HealthAlert> selectByCondition(@Param("elderId") Long elderId,
                                        @Param("alertLevel") String alertLevel,
                                        @Param("handled") Integer handled,
                                        @Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime,
                                        @Param("offset") Integer offset,
                                        @Param("limit") Integer limit);
    
    /**
     * 查询满足条件的预警总数
     * @param elderId 老人ID
     * @param alertLevel 预警级别
     * @param handled 处理状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 总数
     */
    int countByCondition(@Param("elderId") Long elderId,
                         @Param("alertLevel") String alertLevel,
                         @Param("handled") Integer handled,
                         @Param("startTime") LocalDateTime startTime,
                         @Param("endTime") LocalDateTime endTime);
    
    /**
     * 插入预警记录
     * @param healthAlert 预警信息
     * @return 影响行数
     */
    int insert(HealthAlert healthAlert);
    
    /**
     * 更新预警记录
     * @param healthAlert 预警信息
     * @return 影响行数
     */
    int update(HealthAlert healthAlert);
    
    /**
     * 标记预警为已处理
     * @param alertId 预警ID
     * @return 影响行数
     */
    int markAsHandled(@Param("alertId") Long alertId);
    
    /**
     * 按时间段统计预警数量
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果（包含alert_level和count）
     */
    List<Map<String, Object>> countByTimeRange(@Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);
    
    /**
     * 按老人统计预警数量
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果（包含elder_id和count）
     */
    List<Map<String, Object>> countByElder(@Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计医生负责的未处理预警数量
     * 通过老人关联医生的随访计划统计
     * @param doctorId 医生ID
     * @return 未处理预警数量
     */
    int countUnhandledByDoctorId(@Param("doctorId") Long doctorId);
    
    /**
     * 根据预警ID查询预警（关联老人信息）
     * @param alertId 预警ID
     * @return 预警信息（包含老人姓名）
     */
    HealthAlertVO selectByAlertIdWithRelations(@Param("alertId") Long alertId);
    
    /**
     * 根据老人ID查询预警列表（关联老人信息）
     * @param elderId 老人ID
     * @return 预警列表（包含老人姓名）
     */
    List<HealthAlertVO> selectByElderIdWithRelations(@Param("elderId") Long elderId);
    
    /**
     * 查询未处理的预警列表（关联老人信息）
     * @return 预警列表（包含老人姓名）
     */
    List<HealthAlertVO> selectUnhandledAlertsWithRelations();
    
    /**
     * 分页查询预警列表（关联老人信息）
     * @param elderId 老人ID
     * @param alertLevel 预警级别
     * @param handled 处理状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 预警列表（包含老人姓名）
     */
    List<HealthAlertVO> selectByConditionWithRelations(@Param("elderId") Long elderId,
                                                       @Param("alertLevel") String alertLevel,
                                                       @Param("handled") Integer handled,
                                                       @Param("startTime") LocalDateTime startTime,
                                                       @Param("endTime") LocalDateTime endTime,
                                                       @Param("offset") Integer offset,
                                                       @Param("limit") Integer limit);
}