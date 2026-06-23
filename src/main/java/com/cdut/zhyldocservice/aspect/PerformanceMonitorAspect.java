package com.cdut.zhyldocservice.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 性能监控切面
 * 记录接口响应时间，超过阈值时告警
 */
@Slf4j
@Aspect
@Component
public class PerformanceMonitorAspect {
    
    /**
     * 登录接口响应时间阈值（3秒）
     */
    private static final long LOGIN_THRESHOLD = 3000;
    
    /**
     * 普通查询接口响应时间阈值（5秒）
     */
    private static final long QUERY_THRESHOLD = 5000;
    
    /**
     * 报表导出接口响应时间阈值（15秒）
     */
    private static final long EXPORT_THRESHOLD = 15000;
    
    /**
     * 切入点：所有Controller方法
     */
    @Pointcut("execution(* com.cdut.zhyldocservice.controller..*.*(..))")
    public void controllerPointcut() {
        // 切入点定义
    }
    
    /**
     * 环绕通知：监控接口性能
     */
    @Around("controllerPointcut()")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName();
        
        try {
            // 执行目标方法
            Object result = joinPoint.proceed();
            
            long costTime = System.currentTimeMillis() - startTime;
            
            // 根据接口类型判断是否超时
            checkPerformance(methodName, costTime);
            
            return result;
            
        } catch (Throwable e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("接口执行异常: {}, 耗时: {}ms, 错误: {}", methodName, costTime, e.getMessage());
            throw e;
        }
    }
    
    /**
     * 检查性能是否达标
     */
    private void checkPerformance(String methodName, long costTime) {
        // 登录接口
        if (methodName.contains("AuthController") && methodName.contains("login")) {
            if (costTime > LOGIN_THRESHOLD) {
                log.warn("登录接口响应超时: {}, 耗时: {}ms, 阈值: {}ms", methodName, costTime, LOGIN_THRESHOLD);
            } else {
                log.info("登录接口响应正常: {}, 耗时: {}ms", methodName, costTime);
            }
            return;
        }
        
        // 报表导出接口
        if (methodName.contains("export") || methodName.contains("Export")) {
            if (costTime > EXPORT_THRESHOLD) {
                log.warn("报表导出接口响应超时: {}, 耗时: {}ms, 阈值: {}ms", methodName, costTime, EXPORT_THRESHOLD);
            } else {
                log.info("报表导出接口响应正常: {}, 耗时: {}ms", methodName, costTime);
            }
            return;
        }
        
        // 普通查询接口
        if (costTime > QUERY_THRESHOLD) {
            log.warn("普通查询接口响应超时: {}, 耗时: {}ms, 阈值: {}ms", methodName, costTime, QUERY_THRESHOLD);
        } else {
            log.debug("接口响应正常: {}, 耗时: {}ms", methodName, costTime);
        }
    }
}
