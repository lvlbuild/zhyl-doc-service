package com.cdut.zhyldocservice.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * SQL注入过滤器
 * 防止SQL注入攻击
 */
@Slf4j
@Component
public class SqlInjectionFilter implements Filter {
    
    /**
     * SQL注入攻击正则表达式
     */
    private static final Pattern[] SQL_INJECTION_PATTERNS = {
            // 单引号
            Pattern.compile("'"),
            // 分号
            Pattern.compile(";"),
            // 注释符
            Pattern.compile("--"),
            // 多行注释
            Pattern.compile("/\\*"),
            // UNION查询
            Pattern.compile("UNION\\s+ALL\\s+SELECT", Pattern.CASE_INSENSITIVE),
            Pattern.compile("UNION\\s+SELECT", Pattern.CASE_INSENSITIVE),
            // SELECT查询
            Pattern.compile("SELECT\\s+.*FROM", Pattern.CASE_INSENSITIVE),
            // INSERT语句
            Pattern.compile("INSERT\\s+INTO", Pattern.CASE_INSENSITIVE),
            // UPDATE语句
            Pattern.compile("UPDATE\\s+.*SET", Pattern.CASE_INSENSITIVE),
            // DELETE语句
            Pattern.compile("DELETE\\s+FROM", Pattern.CASE_INSENSITIVE),
            // DROP语句
            Pattern.compile("DROP\\s+TABLE", Pattern.CASE_INSENSITIVE),
            Pattern.compile("DROP\\s+DATABASE", Pattern.CASE_INSENSITIVE),
            // TRUNCATE语句
            Pattern.compile("TRUNCATE\\s+TABLE", Pattern.CASE_INSENSITIVE),
            // EXEC执行
            Pattern.compile("EXEC\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("EXECUTE\\s*\\(", Pattern.CASE_INSENSITIVE),
            // xp_cmdshell
            Pattern.compile("xp_cmdshell", Pattern.CASE_INSENSITIVE),
            // 1=1永真条件
            Pattern.compile("1\\s*=\\s*1", Pattern.CASE_INSENSITIVE),
            // or 1=1
            Pattern.compile("or\\s+1\\s*=\\s*1", Pattern.CASE_INSENSITIVE)
    };
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("SQL注入过滤器初始化");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 包装请求，过滤SQL注入
        SqlInjectionHttpServletRequestWrapper sqlRequest = new SqlInjectionHttpServletRequestWrapper((HttpServletRequest) request);
        chain.doFilter(sqlRequest, response);
    }
    
    @Override
    public void destroy() {
        log.info("SQL注入过滤器销毁");
    }
    
    /**
     * SQL注入过滤请求包装器
     */
    public static class SqlInjectionHttpServletRequestWrapper extends HttpServletRequestWrapper {
        
        public SqlInjectionHttpServletRequestWrapper(HttpServletRequest request) {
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
                filteredValues[i] = cleanSqlInjection(values[i]);
            }
            return filteredValues;
        }
        
        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            if (value == null) {
                return null;
            }
            return cleanSqlInjection(value);
        }
        
        // ==================== IMPORTANT ====================
        // Do NOT override getHeader() here!
        // HTTP headers like Accept, Content-Type legitimately contain
        // characters like '/', '*', ';' which are NOT SQL injection.
        // Filtering headers causes false positives (e.g. Accept header warning).
        // Only filter request PARAMETERS (getParameter, getParameterValues).
        // ====================================================
        
        /**
         * 清理SQL注入攻击代码
         */
        private String cleanSqlInjection(String value) {
            if (value == null || value.isEmpty()) {
                return value;
            }
            
            // 去除前后空白
            value = value.trim();
            
            // 检查是否包含SQL注入攻击
            for (Pattern pattern : SQL_INJECTION_PATTERNS) {
                if (pattern.matcher(value).find()) {
                    log.warn("检测到SQL注入攻击: {}", value);
                    // 替换为安全字符
                    value = pattern.matcher(value).replaceAll("");
                }
            }
            
            return value;
        }
    }
}
