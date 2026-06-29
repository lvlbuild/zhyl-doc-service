package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 文件服务实现类
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {
    
    /**
     * 文件上传根路径（从配置文件读取）
     */
    @Value("${file.upload.path}")
    private String uploadPath;
    
    /**
     * 允许的图片格式
     */
    private static final Set<String> ALLOWED_AVATAR_TYPES = new HashSet<>(
            Arrays.asList("image/jpeg", "image/png", "image/jpg")
    );
    
    /**
     * 头像最大文件大小（2MB）
     */
    private static final long MAX_AVATAR_SIZE = 2 * 1024 * 1024;
    
    @Override
    public String uploadAvatar(MultipartFile file) {
        return uploadFile(file, "avatar");
    }
    
    @Override
    public String uploadFile(MultipartFile file, String subDir) {
        // 1. 校验文件是否为空
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        
        // 2. 校验文件格式
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_AVATAR_TYPES.contains(contentType)) {
            throw new BusinessException("仅支持JPG/PNG格式的图片");
        }
        
        // 3. 校验文件大小
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BusinessException("图片大小不能超过2MB");
        }
        
        // 4. 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        // 防止路径穿越攻击：只使用扩展名，不使用原始文件名
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;
        
        // 5. 创建目标目录
        String targetDir = uploadPath + File.separator + subDir;
        File dir = new File(targetDir);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                log.error("创建上传目录失败: {}", targetDir);
                throw new BusinessException("文件上传失败，请稍后重试");
            }
        }
        
        // 6. 保存文件
        File targetFile = new File(targetDir, newFilename);
        try {
            file.transferTo(targetFile);
        } catch (IOException e) {
            log.error("文件保存失败: {}", e.getMessage(), e);
            throw new BusinessException("文件上传失败，请稍后重试");
        }
        
        // 7. 返回文件访问路径
        String fileUrl = "/api/file/view/" + subDir + "/" + newFilename;
        log.info("文件上传成功: {} -> {}", originalFilename, fileUrl);
        return fileUrl;
    }
}