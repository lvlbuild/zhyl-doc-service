package com.cdut.zhyldocservice.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * XSS过滤器
 * 防止跨站脚本攻击
 */
@Slf4j
@Component
public class XssFilter implements Filter {
    
    /**
     * XSS攻击正则表达式
     */
    private static final Pattern[] XSS_PATTERNS = {
            // Script标签
            Pattern.compile("<script[^>]*?>.*?</script>", Pattern.CASE_INSENSITIVE),
            // 事件处理器
            Pattern.compile("on[a-z]+\\s*=", Pattern.CASE_INSENSITIVE),
            // javascript协议
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            // vbscript协议
            Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
            // expression表达式
            Pattern.compile("expression\\s*\\(", Pattern.CASE_INSENSITIVE),
            // eval函数
            Pattern.compile("eval\\s*\\(", Pattern.CASE_INSENSITIVE),
            // alert函数
            Pattern.compile("alert\\s*\\(", Pattern.CASE_INSENSITIVE),
            // document.cookie
            Pattern.compile("document\\.cookie", Pattern.CASE_INSENSITIVE),
            // document.write
            Pattern.compile("document\\.write", Pattern.CASE_INSENSITIVE),
            // innerHTML
            Pattern.compile("innerHTML", Pattern.CASE_INSENSITIVE),
            // iframe
            Pattern.compile("<iframe[^>]*?>", Pattern.CASE_INSENSITIVE),
            // object
            Pattern.compile("<object[^>]*?>", Pattern.CASE_INSENSITIVE),
            // embed
            Pattern.compile("<embed[^>]*?>", Pattern.CASE_INSENSITIVE)
    };
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("XSS过滤器初始化");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 包装请求，过滤XSS攻击
        XssHttpServletRequestWrapper xssRequest = new XssHttpServletRequestWrapper((HttpServletRequest) request);
        chain.doFilter(xssRequest, response);
    }
    
    @Override
    public void destroy() {
        log.info("XSS过滤器销毁");
    }
    
    /**
     * XSS过滤请求包装器
     */
    public static class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {
        
        public XssHttpServletRequestWrapper(HttpServletRequest request) {
            super(request);
        }
        
        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            
            String[] filteredValues = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                filteredValues[i] = cleanXss(values[i]);
            }
            return filteredValues;
        }
        
        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            if (value == null) {
                return null;
            }
            return cleanXss(value);
        }
        
        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            if (value == null) {
                return null;
            }
            return cleanXss(value);
        }
        
        /**
         * 清理XSS攻击代码
         */
        private String cleanXss(String value) {
            if (value == null || value.isEmpty()) {
                return value;
            }
            
            // 去除前后空白
            value = value.trim();
            
            // HTML实体编码
            value = value.replace("&", "&amp;");
            value = value.replace("<", "&lt;");
            value = value.replace(">", "&gt;");
            value = value.replace("\"", "&quot;");
            value = value.replace("'", "&#x27;");
            value = value.replace("/", "&#x2F;");
            
            // 过滤XSS攻击模式
            for (Pattern pattern : XSS_PATTERNS) {
                value = pattern.matcher(value).replaceAll("");
            }
            
            return value;
        }
    }
}
