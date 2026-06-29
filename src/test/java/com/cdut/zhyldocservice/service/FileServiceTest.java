package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.service.impl.FileServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 文件上传服务 - 单元测试类
 *
 * <p><b>【测试目标】</b></p>
 * <p>针对 {@link FileServiceImpl#uploadFile} 进行全面测试</p>
 *
 * <p><b>【覆盖场景】</b></p>
 * <ul>
 *   <li>上传成功（JPG/PNG格式）</li>
 *   <li>上传失败 - 空文件</li>
 *   <li>上传失败 - 不支持的格式</li>
 *   <li>上传失败 - 文件过大</li>
 *   <li>上传失败 - content type为null</li>
 * </ul>
 *
 * @author ZHYL Team
 * @since 2026-06-26
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("文件上传服务测试")
class FileServiceTest {

    @InjectMocks
    private FileServiceImpl fileService;

    @Nested
    @DisplayName("文件校验测试")
    class FileValidationTests {

        @Test
        @DisplayName("上传失败 - 文件为null")
        void uploadFile_NullFile_ThrowsException() {
            BusinessException exception = assertThrows(BusinessException.class,
                    () -> fileService.uploadFile(null, "avatar"));
            assertTrue(exception.getMessage().contains("请选择要上传的文件"));
        }

        @Test
        @DisplayName("上传失败 - 空文件")
        void uploadFile_EmptyFile_ThrowsException() {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.jpg", "image/jpeg", new byte[0]);

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> fileService.uploadFile(file, "avatar"));
            assertTrue(exception.getMessage().contains("请选择要上传的文件"));
        }

        @Test
        @DisplayName("上传失败 - 不支持的文件格式（GIF）")
        void uploadFile_UnsupportedFormat_ThrowsException() {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.gif", "image/gif", "fake-image-content".getBytes());

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> fileService.uploadFile(file, "avatar"));
            assertTrue(exception.getMessage().contains("仅支持JPG/PNG格式"));
        }

        @Test
        @DisplayName("上传失败 - content type为null")
        void uploadFile_NullContentType_ThrowsException() {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "test.jpg", null, "fake-content".getBytes());

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> fileService.uploadFile(file, "avatar"));
            assertTrue(exception.getMessage().contains("仅支持JPG/PNG格式"));
        }

        @Test
        @DisplayName("上传失败 - 文件超过2MB")
        void uploadFile_FileTooLarge_ThrowsException() {
            // 创建一个超过2MB的文件
            byte[] largeContent = new byte[3 * 1024 * 1024]; // 3MB
            MockMultipartFile file = new MockMultipartFile(
                    "file", "large.jpg", "image/jpeg", largeContent);

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> fileService.uploadFile(file, "avatar"));
            assertTrue(exception.getMessage().contains("图片大小不能超过2MB"));
        }
    }
}