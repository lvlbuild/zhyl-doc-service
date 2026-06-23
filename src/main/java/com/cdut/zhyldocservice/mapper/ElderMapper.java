package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.vo.ElderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 老人Mapper接口
 * 提供老人表的数据库操作
 */
@Mapper
public interface ElderMapper {
    
    /**
     * 根据用户ID查询老人
     * @param userId 用户ID
     * @return 老人信息
     */
    Elder selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据老人ID查询老人
     * @param elderId 老人ID
     * @return 老人信息
     */
    Elder selectByElderId(@Param("elderId") Long elderId);
    
    /**
     * 插入新老人
     * @param elder 老人信息
     * @return 影响行数
     */
    int insert(Elder elder);
    
    /**
     * 更新老人信息
     * @param elder 老人信息
     * @return 影响行数
     */
    int update(Elder elder);
    
    /**
     * 分页查询老人列表（支持多条件检索）
     * @param name 姓名（模糊查询）
     * @param phone 联系方式
     * @param riskLevel 风险等级
     * @param doctorId 责任医生ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 老人列表
     */
    List<Elder> selectByCondition(@Param("name") String name, 
                                  @Param("phone") String phone,
                                  @Param("riskLevel") String riskLevel, 
                                  @Param("doctorId") Long doctorId,
                                  @Param("offset") Integer offset, 
                                  @Param("limit") Integer limit);
    
    /**
     * 查询满足条件的老人总数
     * @param name 姓名（模糊查询）
     * @param phone 联系方式
     * @param riskLevel 风险等级
     * @param doctorId 责任医生ID
     * @return 总数
     */
    int countByCondition(@Param("name") String name, 
                         @Param("phone") String phone,
                         @Param("riskLevel") String riskLevel, 
                         @Param("doctorId") Long doctorId);
    
    /**
     * 查询所有老人列表（用于导出）
     * @param name 姓名（模糊查询）
     * @param phone 联系方式
     * @param riskLevel 风险等级
     * @param doctorId 责任医生ID
     * @return 老人列表
     */
    List<Elder> selectAllByCondition(@Param("name") String name, 
                                     @Param("phone") String phone,
                                     @Param("riskLevel") String riskLevel, 
                                     @Param("doctorId") Long doctorId);
    
    /**
     * 根据老人ID查询老人（关联用户信息）
     * @param elderId 老人ID
     * @return 老人信息（包含用户信息）
     */
    ElderVO selectByElderIdWithUser(@Param("elderId") Long elderId);
    
    /**
     * 根据用户ID查询老人（关联用户信息）
     * @param userId 用户ID
     * @return 老人信息（包含用户信息）
     */
    ElderVO selectByUserIdWithUser(@Param("userId") Long userId);
    
    /**
     * 分页查询老人列表（关联用户信息）
     * @param name 姓名（模糊查询）
     * @param phone 联系方式
     * @param riskLevel 风险等级
     * @param doctorId 责任医生ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 老人列表（包含用户信息）
     */
    List<ElderVO> selectByConditionWithUser(@Param("name") String name, 
                                            @Param("phone") String phone,
                                            @Param("riskLevel") String riskLevel, 
                                            @Param("doctorId") Long doctorId,
                                            @Param("offset") Integer offset, 
                                            @Param("limit") Integer limit);
}