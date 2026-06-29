package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.dto.ChangePasswordDTO;
import com.cdut.zhyldocservice.dto.ChangePhoneDTO;
import com.cdut.zhyldocservice.dto.DoctorProfileDTO;
import com.cdut.zhyldocservice.dto.TransactionQueryDTO;
import com.cdut.zhyldocservice.security.JwtInterceptor;
import com.cdut.zhyldocservice.service.DoctorService;
import com.cdut.zhyldocservice.service.FileService;
import com.cdut.zhyldocservice.util.Result;
import com.cdut.zhyldocservice.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

/**
 * 医生个人中心控制器
 * 处理医生个人信息管理、工作台统计、密码修改、手机号更换等请求
 */
@Slf4j
@RestController
@RequestMapping("/doctor")
public class DoctorController {
    
    @Resource
    private DoctorService doctorService;
    
    @Resource
    private FileService fileService;
    
    /**
     * 查询医生个人信息
     * 从JWT Token中获取当前登录医生的信息
     * @param request HTTP请求（携带JWT用户信息）
     * @return 医生个人信息
     */
    @GetMapping("/profile")
    public Result<DoctorProfileVO> getDoctorProfile(HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的userId（由JWT拦截器设置）
        Long userId = (Long) request.getAttribute(JwtInterceptor.USER_ID_ATTR);
        DoctorProfileVO profileVO = doctorService.getDoctorProfileByUserId(userId);
        return Result.success(profileVO);
    }
    
    /**
     * 修改医生个人信息
     * 可修改：姓名、职称、科室、所属机构
     * @param profileDTO 个人信息参数
     * @param request HTTP请求（携带JWT用户信息）
     * @return 是否修改成功
     */
    @PutMapping("/profile/update")
    public Result<Boolean> updateDoctorProfile(@Valid @RequestBody DoctorProfileDTO profileDTO,
                                               HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的userId
        Long userId = (Long) request.getAttribute(JwtInterceptor.USER_ID_ATTR);
        
        // 如果DTO中未传doctorId，通过userId查询医生ID
        if (profileDTO.getDoctorId() == null) {
            DoctorProfileVO profile = doctorService.getDoctorProfileByUserId(userId);
            profileDTO.setDoctorId(profile.getDoctorId());
        }
        
        boolean success = doctorService.updateDoctorProfile(profileDTO);
        return Result.success(success, "个人信息修改成功");
    }
    
    /**
     * 修改登录密码
     * 需要验证原密码，新密码与确认密码必须一致
     * @param passwordDTO 密码修改参数
     * @param request HTTP请求（携带JWT用户信息）
     * @return 是否修改成功
     */
    @PutMapping("/password/change")
    public Result<Boolean> changePassword(@Valid @RequestBody ChangePasswordDTO passwordDTO,
                                          HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的userId
        Long userId = (Long) request.getAttribute(JwtInterceptor.USER_ID_ATTR);
        passwordDTO.setUserId(userId);
        
        boolean success = doctorService.changePassword(passwordDTO);
        return Result.success(success, "密码修改成功");
    }
    
    /**
     * 更换绑定手机号
     * 需要短信验证码验证，新手机号不能已被其他用户绑定
     * @param phoneDTO 手机号更换参数
     * @param request HTTP请求（携带JWT用户信息）
     * @return 是否更换成功
     */
    @PutMapping("/phone/change")
    public Result<Boolean> changePhone(@Valid @RequestBody ChangePhoneDTO phoneDTO,
                                       HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的userId
        Long userId = (Long) request.getAttribute(JwtInterceptor.USER_ID_ATTR);
        phoneDTO.setUserId(userId);
        
        boolean success = doctorService.changePhone(phoneDTO);
        return Result.success(success, "手机号更换成功");
    }
    
    /**
     * 获取医生工作台统计数据
     * 包含：负责老人总数、今日随访数量、待处理预警数量、本月评估数量等
     * @param request HTTP请求（携带JWT用户信息）
     * @return 工作台统计数据
     */
    @GetMapping("/dashboard")
    public Result<DoctorDashboardVO> getDoctorDashboard(HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的userId
        Long userId = (Long) request.getAttribute(JwtInterceptor.USER_ID_ATTR);
        
        // 通过userId查询医生ID
        DoctorProfileVO profile = doctorService.getDoctorProfileByUserId(userId);
        DoctorDashboardVO dashboard = doctorService.getDoctorDashboard(profile.getDoctorId());
        return Result.success(dashboard);
    }
    
    /**
     * 上传医生头像
     * @param file 头像文件
     * @param request HTTP请求（携带JWT用户信息）
     * @return 头像访问URL
     */
    @PostMapping("/avatar/upload")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(JwtInterceptor.USER_ID_ATTR);
        
        // 1. 上传文件
        String avatarUrl = fileService.uploadAvatar(file);
        
        // 2. 更新医生表头像
        DoctorProfileVO profile = doctorService.getDoctorProfileByUserId(userId);
        DoctorProfileDTO profileDTO = new DoctorProfileDTO();
        profileDTO.setDoctorId(profile.getDoctorId());
        profileDTO.setName(profile.getName());
        profileDTO.setTitle(profile.getTitle());
        profileDTO.setDepartment(profile.getDepartment());
        profileDTO.setInstitution(profile.getInstitution());
        doctorService.updateDoctorProfile(profileDTO);
        
        return Result.success(avatarUrl);
    }
    
    /**
     * 查询医生账户绩效流水
     * 支持按交易类型、时间范围筛选，分页查询
     * @param queryDTO 查询参数（页码、页大小、交易类型、时间范围）
     * @param request HTTP请求（携带JWT用户信息）
     * @return 流水分页结果
     */
    @GetMapping("/transaction/page")
    public Result<PageResult<AccountTransactionVO>> getDoctorTransactionPage(
            TransactionQueryDTO queryDTO, HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的userId
        Long userId = (Long) request.getAttribute(JwtInterceptor.USER_ID_ATTR);
        
        // 通过userId查询医生ID
        DoctorProfileVO profile = doctorService.getDoctorProfileByUserId(userId);
        PageResult<AccountTransactionVO> pageResult = doctorService.getDoctorTransactionPage(
                profile.getDoctorId(), queryDTO);
        return Result.success(pageResult);
    }
}
