package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.ChangePasswordDTO;
import com.cdut.zhyldocservice.dto.ChangePhoneDTO;
import com.cdut.zhyldocservice.dto.DoctorProfileDTO;
import com.cdut.zhyldocservice.dto.TransactionQueryDTO;
import com.cdut.zhyldocservice.vo.*;

import java.util.List;

/**
 * 医生个人中心服务接口
 * 提供医生个人信息管理、工作台统计等功能
 */
public interface DoctorService {
    
    /**
     * 查询医生个人信息
     * @param doctorId 医生ID
     * @return 医生个人信息
     */
    DoctorProfileVO getDoctorProfile(Long doctorId);
    
    /**
     * 根据用户ID查询医生个人信息
     * @param userId 用户ID
     * @return 医生个人信息
     */
    DoctorProfileVO getDoctorProfileByUserId(Long userId);
    
    /**
     * 修改医生个人信息
     * @param profileDTO 个人信息参数
     * @return 是否成功
     */
    boolean updateDoctorProfile(DoctorProfileDTO profileDTO);
    
    /**
     * 修改登录密码
     * @param passwordDTO 密码参数
     * @return 是否成功
     */
    boolean changePassword(ChangePasswordDTO passwordDTO);
    
    /**
     * 更换绑定手机号
     * @param phoneDTO 手机号参数
     * @return 是否成功
     */
    boolean changePhone(ChangePhoneDTO phoneDTO);
    
    /**
     * 获取医生工作台统计数据
     * @param doctorId 医生ID
     * @return 工作台统计数据
     */
    DoctorDashboardVO getDoctorDashboard(Long doctorId);
    
    /**
     * 查询医生账户绩效流水
     * @param doctorId 医生ID
     * @param queryDTO 查询参数
     * @return 流水分页结果
     */
    PageResult<AccountTransactionVO> getDoctorTransactionPage(Long doctorId, TransactionQueryDTO queryDTO);
}