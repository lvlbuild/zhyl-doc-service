package com.cdut.zhyldocservice.aspect;

import com.cdut.zhyldocservice.annotation.OperationLog;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 * 通过AOP记录用户操作日志
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 线程局部变量，记录操作开始时间
     */
    private static final ThreadLocal<Long> START_TIME = new ThreadLocal<>();
    
    /**
     * 线程局部变量，记录操作日志注解
     */
    private static final ThreadLocal<OperationLog> OPERATION_LOG = new ThreadLocal<>();
    
    /**
     * 前置通知：记录操作开始
     */
    @Before("@annotation(operationLog)")
    public void doBefore(JoinPoint joinPoint, OperationLog operationLog) {
        START_TIME.set(System.currentTimeMillis());
        OPERATION_LOG.set(operationLog);
        
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            
            HttpServletRequest request = attributes.getRequest();
            
            // 构建日志信息
            Map<String, Object> logInfo = new HashMap<>();
            logInfo.put("module", operationLog.module());
            logInfo.put("type", operationLog.type());
            logInfo.put("description", operationLog.description());
            logInfo.put("method", joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName());
            logInfo.put("requestMethod", request.getMethod());
            logInfo.put("requestUrl", request.getRequestURI());
            logInfo.put("clientIp", getClientIp(request));
            logInfo.put("operatorTime", LocalDateTime.now());
            
            // 是否保存请求参数
            if (operationLog.saveRequestData()) {
                Object[] args = joinPoint.getArgs();
                if (args != null && args.length > 0) {
                    // 过滤掉不可序列化的参数（如HttpServletRequest）
                    Object[] filteredArgs = filterSerializableArgs(args);
                    logInfo.put("requestParams", objectMapper.writeValueAsString(filteredArgs));
                }
            }
            
            log.info("操作日志 - 开始: {}", objectMapper.writeValueAsString(logInfo));
            
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage());
        }
    }
    
    /**
     * 返回通知：记录操作成功
     */
    @AfterReturning(pointcut = "@annotation(operationLog)", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, OperationLog operationLog, Object result) {
        try {
            long costTime = System.currentTimeMillis() - START_TIME.get();
            
            Map<String, Object> logInfo = new HashMap<>();
            logInfo.put("module", operationLog.module());
            logInfo.put("type", operationLog.type());
            logInfo.put("description", operationLog.description());
            logInfo.put("status", "SUCCESS");
            logInfo.put("costTime", costTime + "ms");
            
            // 是否保存响应数据
            if (operationLog.saveResponseData() && result != null) {
                String responseStr = objectMapper.writeValueAsString(result);
                // 限制响应数据长度
                if (responseStr.length() > 1000) {
                    responseStr = responseStr.substring(0, 1000) + "...";
                }
                logInfo.put("responseData", responseStr);
            }
            
            log.info("操作日志 - 成功: {}", objectMapper.writeValueAsString(logInfo));
            
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage());
        } finally {
            // 清除线程局部变量
            clearThreadLocal();
        }
    }
    
    /**
     * 异常通知：记录操作失败
     */
    @AfterThrowing(pointcut = "@annotation(operationLog)", throwing = "ex")
    public void doAfterThrowing(JoinPoint joinPoint, OperationLog operationLog, Exception ex) {
        try {
            long costTime = System.currentTimeMillis() - START_TIME.get();
            
            Map<String, Object> logInfo = new HashMap<>();
            logInfo.put("module", operationLog.module());
            logInfo.put("type", operationLog.type());
            logInfo.put("description", operationLog.description());
            logInfo.put("status", "FAIL");
            logInfo.put("costTime", costTime + "ms");
            logInfo.put("errorMsg", ex.getMessage());
            
            log.error("操作日志 - 失败: {}", objectMapper.writeValueAsString(logInfo));
            
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage());
        } finally {
            // 清除线程局部变量
            clearThreadLocal();
        }
    }
    
    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时，第一个IP为客户端真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    
    /**
     * 过滤不可序列化的参数
     */
    private Object[] filterSerializableArgs(Object[] args) {
        Object[] filtered = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            // 过滤掉HttpServletRequest、HttpServletResponse等不可序列化的对象
            if (args[i] instanceof HttpServletRequest) {
                filtered[i] = "[HttpServletRequest]";
            } else if (args[i] instanceof jakarta.servlet.http.HttpServletResponse) {
                filtered[i] = "[HttpServletResponse]";
            } else {
                filtered[i] = args[i];
            }
        }
        return filtered;
    }
    
    /**
     * 清除线程局部变量
     */
    private void clearThreadLocal() {
        START_TIME.remove();
        OPERATION_LOG.remove();
    }
}
