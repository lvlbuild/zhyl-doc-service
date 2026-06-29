package com.cdut.zhyldocservice.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 * 提供文件上传、下载等功能
 */
public interface FileService {
    
    /**
     * 上传头像文件
     * @param file 文件
     * @return 文件访问URL
     */
    String uploadAvatar(MultipartFile file);
    
    /**
     * 上传通用文件
     * @param file 文件
     * @param subDir 子目录
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file, String subDir);
}