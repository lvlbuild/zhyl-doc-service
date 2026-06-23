package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.HealthRecord;
import com.cdut.zhyldocservice.vo.HealthRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 健康档案Mapper接口
 * 提供健康档案表的数据库操作
 */
@Mapper
public interface HealthRecordMapper {
    
    /**
     * 根据档案ID查询健康档案
     * @param recordId 档案ID
     * @return 健康档案信息
     */
    HealthRecord selectByRecordId(@Param("recordId") Long recordId);
    
    /**
     * 根据老人ID查询健康档案列表（按时间倒序）
     * @param elderId 老人ID
     * @return 健康档案列表
     */
    List<HealthRecord> selectByElderId(@Param("elderId") Long elderId);
    
    /**
     * 根据老人ID查询最新的健康档案
     * @param elderId 老人ID
     * @return 最新的健康档案
     */
    HealthRecord selectLatestByElderId(@Param("elderId") Long elderId);
    
    /**
     * 插入健康档案
     * @param healthRecord 健康档案信息
     * @return 影响行数
     */
    int insert(HealthRecord healthRecord);
    
    /**
     * 更新健康档案
     * @param healthRecord 健康档案信息
     * @return 影响行数
     */
    int update(HealthRecord healthRecord);
    
    /**
     * 删除健康档案
     * @param recordId 档案ID
     * @return 影响行数
     */
    int deleteByRecordId(@Param("recordId") Long recordId);
    
    /**
     * 根据档案ID查询健康档案（关联老人信息）
     * @param recordId 档案ID
     * @return 健康档案信息（包含老人姓名）
     */
    HealthRecordVO selectByRecordIdWithRelations(@Param("recordId") Long recordId);
    
    /**
     * 根据老人ID查询健康档案列表（关联老人信息）
     * @param elderId 老人ID
     * @return 健康档案列表（包含老人姓名）
     */
    List<HealthRecordVO> selectByElderIdWithRelations(@Param("elderId") Long elderId);
    
    /**
     * 根据老人ID查询最新的健康档案（关联老人信息）
     * @param elderId 老人ID
     * @return 最新的健康档案（包含老人姓名）
     */
    HealthRecordVO selectLatestByElderIdWithRelations(@Param("elderId") Long elderId);
}