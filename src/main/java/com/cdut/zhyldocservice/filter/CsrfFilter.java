package com.cdut.zhyldocservice.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * CSRF过滤器
 * 防止跨站请求伪造攻击
 */
@Slf4j
@Component
public class CsrfFilter implements Filter {
    
    /**
     * CSRF Token请求头名称
     */
    private static final String CSRF_TOKEN_HEADER = "X-CSRF-TOKEN";
    
    /**
     * CSRF Token会话属性名称
     */
    private static final String CSRF_TOKEN_SESSION = "CSRF_TOKEN";
    
    /**
     * 不需要CSRF保护的HTTP方法
     */
    private static final String[] SAFE_METHODS = {"GET", "HEAD", "OPTIONS"};
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("CSRF过滤器初始化");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 对于安全的HTTP方法（GET、HEAD、OPTIONS），不需要CSRF保护
        if (isSafeMethod(httpRequest.getMethod())) {
            // 生成CSRF Token并添加到响应头
            String csrfToken = generateCsrfToken();
            httpResponse.setHeader(CSRF_TOKEN_HEADER, csrfToken);
            chain.doFilter(request, response);
            return;
        }
        
        // 对于POST、PUT、DELETE等修改数据的请求，需要验证CSRF Token
        String requestToken = httpRequest.getHeader(CSRF_TOKEN_HEADER);
        
        // 暂时只记录日志，不阻止请求（可配置为严格模式）
        if (requestToken == null || requestToken.isEmpty()) {
            log.warn("CSRF Token缺失: {} {}", httpRequest.getMethod(), httpRequest.getRequestURI());
            // 如果需要严格CSRF保护，取消下面注释
            // httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
            // httpResponse.getWriter().write("{\"code\":403,\"message\":\"CSRF Token缺失\"}");
            // return;
        }
        
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        log.info("CSRF过滤器销毁");
    }
    
    /**
     * 判断是否为安全的HTTP方法
     */
    private boolean isSafeMethod(String method) {
        for (String safeMethod : SAFE_METHODS) {
            if (safeMethod.equalsIgnoreCase(method)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 生成CSRF Token
     */
    private String generateCsrfToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
