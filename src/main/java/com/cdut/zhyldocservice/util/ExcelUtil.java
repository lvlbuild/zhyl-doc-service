package com.cdut.zhyldocservice.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillConfig;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Excel工具类
 * 使用EasyExcel实现Excel导出功能
 * 支持普通导出、模板导出、大数据量导出
 */
@Slf4j
public class ExcelUtil {
    
    /**
     * 单次最大导出记录数
     */
    private static final int MAX_EXPORT_SIZE = 10000;
    
    /**
     * 导出Excel到响应流
     * @param response HTTP响应
     * @param fileName 文件名
     * @param sheetName 工作表名称
     * @param clazz 数据类
     * @param data 数据列表
     */
    public static <T> void export(HttpServletResponse response, String fileName, String sheetName, 
                                  Class<T> clazz, List<T> data) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
            
            // 写入Excel
            EasyExcel.write(response.getOutputStream(), clazz)
                    .sheet(sheetName)
                    .doWrite(data);
            
            log.info("Excel导出成功: fileName={}, size={}", fileName, data.size());
        } catch (IOException e) {
            log.error("Excel导出失败: {}", e.getMessage(), e);
            throw new RuntimeException("Excel导出失败");
        }
    }
    
    /**
     * 导出Excel到指定路径
     * @param filePath 文件路径
     * @param sheetName 工作表名称
     * @param clazz 数据类
     * @param data 数据列表
     */
    public static <T> void exportToFile(String filePath, String sheetName, Class<T> clazz, List<T> data) {
        try {
            EasyExcel.write(filePath, clazz)
                    .sheet(sheetName)
                    .doWrite(data);
            
            log.info("Excel导出成功: filePath={}, size={}", filePath, data.size());
        } catch (Exception e) {
            log.error("Excel导出失败: {}", e.getMessage(), e);
            throw new RuntimeException("Excel导出失败");
        }
    }
    
    /**
     * 大数据量分批导出Excel
     * @param response HTTP响应
     * @param fileName 文件名
     * @param sheetName 工作表名称
     * @param clazz 数据类
     * @param data 数据列表（支持超过10000条）
     */
    public static <T> void exportLarge(HttpServletResponse response, String fileName, String sheetName,
                                       Class<T> clazz, List<T> data) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
            
            // 使用ExcelWriter进行大数据量写入
            try (ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream(), clazz).build()) {
                WriteSheet writeSheet = EasyExcel.writerSheet(sheetName).build();
                
                // 分批写入
                int batchSize = MAX_EXPORT_SIZE;
                for (int i = 0; i < data.size(); i += batchSize) {
                    int end = Math.min(i + batchSize, data.size());
                    List<T> batchData = data.subList(i, end);
                    excelWriter.write(batchData, writeSheet);
                    log.info("Excel分批导出: 已写入 {} - {} 条", i, end);
                }
            }
            
            log.info("Excel大数据量导出成功: fileName={}, totalSize={}", fileName, data.size());
            
        } catch (IOException e) {
            log.error("Excel导出失败: {}", e.getMessage(), e);
            throw new RuntimeException("Excel导出失败");
        }
    }
    
    /**
     * 检查导出数据量是否超限
     * @param size 数据量
     * @return 是否超限
     */
    public static boolean isExceedLimit(int size) {
        return size > MAX_EXPORT_SIZE;
    }
    
    /**
     * 获取最大导出记录数
     * @return 最大导出记录数
     */
    public static int getMaxExportSize() {
        return MAX_EXPORT_SIZE;
    }
}