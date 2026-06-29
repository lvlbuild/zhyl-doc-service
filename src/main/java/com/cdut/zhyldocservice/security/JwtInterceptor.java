package com.cdut.zhyldocservice.security;

import com.cdut.zhyldocservice.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.Set;

/**
 * JWT拦截器
 * 用于校验JWT令牌
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {
    
    @Resource
    private JwtUtil jwtUtil;
    
    /**
     * 用户ID请求属性名
     */
    public static final String USER_ID_ATTR = "userId";
    
    /**
     * 用户名请求属性名
     */
    public static final String USERNAME_ATTR = "username";
    
    /**
     * 用户角色请求属性名
     */
    public static final String ROLE_ATTR = "role";
    
    /**
     * URL前缀与允许角色的映射（RBAC权限控制）
     * key: URL路径前缀, value: 允许的角色集合
     */
    private static final Map<String, Set<String>> ROLE_ACCESS_MAP = Map.of(
            "/doctor", Set.of("DOCTOR", "ADMIN"),
            "/elder", Set.of("DOCTOR", "ADMIN"),
            "/health-alert", Set.of("DOCTOR", "ADMIN"),
            "/followup", Set.of("DOCTOR", "ADMIN"),
            "/intervention", Set.of("DOCTOR", "ADMIN"),
            "/assessment", Set.of("DOCTOR", "ADMIN"),
            "/account", Set.of("DOCTOR", "ELDER", "ADMIN")
    );
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求头中的Authorization
        String authHeader = request.getHeader("Authorization");
        
        // 检查Authorization是否为空
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或Token已过期\"}");
            return false;
        }
        
        // 提取Token
        String token = authHeader.substring(7);
        
        try {
            // 验证Token是否有效
            if (!jwtUtil.validateToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
                return false;
            }
            
            // 从Token中获取用户信息
            Long userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);
            
            // 将用户信息存入请求属性
            request.setAttribute(USER_ID_ATTR, userId);
            request.setAttribute(USERNAME_ATTR, username);
            request.setAttribute(ROLE_ATTR, role);
            
            // 【RBAC权限控制】检查用户角色是否有权访问该接口
            String requestURI = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (contextPath != null && !contextPath.isEmpty() && requestURI.startsWith(contextPath)) {
                requestURI = requestURI.substring(contextPath.length());
            }
            
            for (Map.Entry<String, Set<String>> entry : ROLE_ACCESS_MAP.entrySet()) {
                if (requestURI.startsWith(entry.getKey())) {
                    if (!entry.getValue().contains(role)) {
                        log.warn("权限不足: userId={}, role={}, uri={}", userId, role, requestURI);
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"code\":403,\"message\":\"暂无操作权限\"}");
                        return false;
                    }
                    break;
                }
            }
            
            log.debug("JWT验证通过: userId={}, username={}, role={}", userId, username, role);
            return true;
            
        } catch (Exception e) {
            log.error("JWT验证失败: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token验证失败\"}");
            return false;
        }
    }
}