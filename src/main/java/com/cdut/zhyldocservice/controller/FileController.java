package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.service.FileService;
import com.cdut.zhyldocservice.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件控制器
 * 处理文件上传和下载请求
 */
@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {
    
    @Autowired
    private FileService fileService;
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    /**
     * 上传头像
     * @param file 头像文件
     * @return 文件访问URL
     */
    @PostMapping("/upload/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = fileService.uploadAvatar(file);
        return Result.success(url);
    }
    
    /**
     * 通用文件上传
     * @param file 文件
     * @param subDir 子目录
     * @return 文件访问URL
     */
    @PostMapping("/upload")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file,
                                     @RequestParam(value = "subDir", defaultValue = "common") String subDir) {
        String url = fileService.uploadFile(file, subDir);
        return Result.success(url);
    }
    
    /**
     * 允许的子目录白名单
     */
    private static final java.util.Set<String> ALLOWED_SUB_DIRS = java.util.Set.of(
            "avatar", "common", "health", "report", "document"
    );
    
    /**
     * 文件预览/下载
     * @param subDir 子目录
     * @param filename 文件名
     * @return 文件资源
     */
    @GetMapping("/view/{subDir}/{filename}")
    public ResponseEntity<org.springframework.core.io.Resource> viewFile(
            @PathVariable String subDir, @PathVariable String filename) {
        // 【安全加固】子目录白名单校验
        if (!ALLOWED_SUB_DIRS.contains(subDir)) {
            throw new BusinessException("非法的子目录");
        }
        
        // 【安全加固】文件名校验：只允许字母数字下划线中划线点
        if (!filename.matches("^[a-zA-Z0-9_\\-\\.]+$")) {
            throw new BusinessException("非法的文件名");
        }
        
        // 【安全加固】使用Path.normalize()防止路径穿越
        Path basePath = Paths.get(uploadPath).toAbsolutePath().normalize();
        Path filePath = basePath.resolve(subDir).resolve(filename).normalize();
        
        // 确保解析后的路径仍在上传目录内
        if (!filePath.startsWith(basePath)) {
            throw new BusinessException("非法的文件路径");
        }
        
        File file = filePath.toFile();
        
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        
        // 根据文件扩展名设置Content-Type
        String contentType = determineContentType(filename);
        
        org.springframework.core.io.Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }
    
    /**
     * 根据文件名确定Content-Type
     */
    private String determineContentType(String filename) {
        String lowerFilename = filename.toLowerCase();
        if (lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerFilename.endsWith(".png")) {
            return "image/png";
        } else if (lowerFilename.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerFilename.endsWith(".pdf")) {
            return "application/pdf";
        } else if (lowerFilename.endsWith(".doc")) {
            return "application/msword";
        } else if (lowerFilename.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        } else if (lowerFilename.endsWith(".xls")) {
            return "application/vnd.ms-excel";
        } else if (lowerFilename.endsWith(".xlsx")) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        } else {
            return "application/octet-stream";
        }
    }
}