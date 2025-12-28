package com.childenglish.filter;

import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import javax.servlet.ServletContext;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * REST API认证过滤器
 * 对于API请求，返回JSON错误而不是重定向到登录页
 */
public class RestAuthenticationFilter extends FormAuthenticationFilter {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private JwtUtil jwtUtil;
    
    public void setJwtUtil(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 判断是否是API请求
        String requestURI = httpRequest.getRequestURI();
        if (isApiRequest(requestURI)) {
            // API请求，返回JSON错误
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.setContentType("application/json;charset=UTF-8");
            httpResponse.setCharacterEncoding("UTF-8");
            
            R result = R.error("用户未登录");
            objectMapper.writeValue(httpResponse.getWriter(), result);
            return false;
        }

        // 非API请求，使用默认行为（重定向到登录页）
        return super.onAccessDenied(request, response);
    }

    @Override
    protected void saveRequestAndRedirectToLogin(ServletRequest request, ServletResponse response) throws IOException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 判断是否是API请求
        String requestURI = httpRequest.getRequestURI();
        if (isApiRequest(requestURI)) {
            // API请求，返回JSON错误
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.setContentType("application/json;charset=UTF-8");
            httpResponse.setCharacterEncoding("UTF-8");
            
            R result = R.error("用户未登录");
            objectMapper.writeValue(httpResponse.getWriter(), result);
        } else {
            // 非API请求，使用默认行为
            super.saveRequestAndRedirectToLogin(request, response);
        }
    }
    
    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        // 允许OPTIONS请求通过（CORS预检请求）
        if (request instanceof HttpServletRequest) {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
                return true;
            }
            
            // 检查是否有有效的JWT Token
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                try {
                    String token = authHeader.substring(7); // 移除 "Bearer " 前缀
                    
                    // 如果JwtUtil已注入，使用它验证Token
                    if (jwtUtil != null && jwtUtil.validateToken(token)) {
                        // JWT Token有效，允许访问
                        return true;
                    }
                    
                    // 如果JwtUtil未注入，尝试从ApplicationContext获取（备用方案）
                    if (jwtUtil == null) {
                        ServletContext servletContext = httpRequest.getServletContext();
                        if (servletContext != null) {
                            WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(servletContext);
                            if (wac != null) {
                                JwtUtil jwtUtilBean = wac.getBean(JwtUtil.class);
                                if (jwtUtilBean != null && jwtUtilBean.validateToken(token)) {
                                    // JWT Token有效，允许访问
                                    return true;
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    // JWT验证失败，继续使用默认的Shiro认证
                }
            }
        }
        
        // 使用默认的Shiro认证检查
        return super.isAccessAllowed(request, response, mappedValue);
    }
    
    /**
     * 判断是否是API请求（所有后端接口都应返回JSON而非重定向）
     */
    private boolean isApiRequest(String requestURI) {
        return requestURI.startsWith("/api/") || 
               requestURI.startsWith("/ws") || 
               requestURI.startsWith("/parent/") ||
               requestURI.startsWith("/child/") ||
               requestURI.startsWith("/teacher/") ||
               requestURI.startsWith("/admin/") ||
               requestURI.startsWith("/learning/") ||
               requestURI.startsWith("/file/") ||
               requestURI.startsWith("/carousel/") ||
               requestURI.startsWith("/audio-library/") ||
               requestURI.startsWith("/speech/") ||
               requestURI.startsWith("/user/") ||
               requestURI.startsWith("/cluster/") ||
               requestURI.startsWith("/system/") ||
               requestURI.startsWith("/recommendation/") ||
               requestURI.startsWith("/progress/");
    }
}
