package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 医生Mapper接口
 * 提供医生表的数据库操作
 */
@Mapper
public interface DoctorMapper {
    
    /**
     * 根据用户ID查询医生
     * @param userId 用户ID
     * @return 医生信息
     */
    Doctor selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据医生ID查询医生
     * @param doctorId 医生ID
     * @return 医生信息
     */
    Doctor selectByDoctorId(@Param("doctorId") Long doctorId);
    
    /**
     * 插入新医生
     * @param doctor 医生信息
     * @return 影响行数
     */
    int insert(Doctor doctor);
    
    /**
     * 更新医生信息
     * @param doctor 医生信息
     * @return 影响行数
     */
    int update(Doctor doctor);
    
    /**
     * 统计医生负责的老人数量
     * 通过随访计划关联统计
     * @param doctorId 医生ID
     * @return 老人数量
     */
    int countEldersByDoctorId(@Param("doctorId") Long doctorId);
    
    /**
     * 统计医生今日随访数量
     * @param doctorId 医生ID
     * @param startTime 今日开始时间
     * @param endTime 今日结束时间
     * @return 今日随访数量
     */
    int countTodayFollowups(@Param("doctorId") Long doctorId, 
                           @Param("startTime") LocalDateTime startTime, 
                           @Param("endTime") LocalDateTime endTime);
    
    /**
     * 更新医生头像
     * @param doctorId 医生ID
     * @param avatar 头像URL
     * @return 影响行数
     */
    int updateAvatar(@Param("doctorId") Long doctorId, @Param("avatar") String avatar);
}
