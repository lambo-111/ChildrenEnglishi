package com.childenglish.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**关键技术：Spring Boot过滤器机制，CSP策略配置，条件性HSTS：
 * 安全响应头配置
 * //原理：HTTP响应头机制：通过在HTTP响应中添加安全相关的头部，指示浏览器如何处理页面内容和资源。
 * 配置HSTS、CSP、Cookie安全属性等
 */
@Configuration
public class SecurityHeadersConfig {

    /**
     * 安全响应头过滤器
     * 添加HSTS、CSP等安全响应头
     * 注册安全头过滤器，对所有请求(/*)生效，设置最高优先级(setOrder(0))确保最先执行。
     */
    @Bean
    public FilterRegistrationBean<SecurityHeadersFilter> securityHeadersFilter() {
        FilterRegistrationBean<SecurityHeadersFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SecurityHeadersFilter());
        registration.addUrlPatterns("/*");
        registration.setName("securityHeadersFilter");
        registration.setOrder(0); // 最先执行
        return registration;
    }

    /**
     * 安全响应头过滤器实现
     *  继承OncePerRequestFilter确保每个请求只执行一次，在响应中添加安全头。
     */
    public static class SecurityHeadersFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                      FilterChain filterChain) throws ServletException, IOException {
            
            // HSTS (HTTP Strict Transport Security)
            // 仅在HTTPS连接时添加HSTS头
            if (request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"))) {
                response.setHeader("Strict-Transport-Security", 
                    "max-age=31536000; includeSubDomains; preload");
            }

            // CSP (Content Security Policy)
            response.setHeader("Content-Security-Policy",
                "default-src 'self'; " +
                "script-src 'self' 'unsafe-inline' 'unsafe-eval' https://cdn.jsdelivr.net; " +
                "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net; " +
                "img-src 'self' data: https:; " +
                "font-src 'self' https://cdn.jsdelivr.net data:; " +
                "connect-src 'self' http://localhost:* ws://localhost:* wss://localhost:*; " +
                "frame-ancestors 'none'; " +
                "base-uri 'self'; " +
                "form-action 'self'");

            // X-Content-Type-Options
            response.setHeader("X-Content-Type-Options", "nosniff");

            // X-Frame-Options
            response.setHeader("X-Frame-Options", "DENY");

            // X-XSS-Protection (已废弃，但保留兼容性)
            response.setHeader("X-XSS-Protection", "1; mode=block");

            // Referrer-Policy
            response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

            // Permissions-Policy
            response.setHeader("Permissions-Policy", 
                "geolocation=(), microphone=(), camera=()");

            filterChain.doFilter(request, response);
        }
    }
}
//实现原理和技术
//技术原理：
//HTTP响应头机制：通过在HTTP响应中添加安全相关的头部，指示浏览器如何处理页面内容和资源。
//分层防护策略：
//传输层：HSTS确保HTTPS传输
//内容层：CSP控制资源加载
//渲染层：X-Frame-Options防止嵌入
//权限层：Permissions-Policy控制API访问
//关键技术：
//Spring Boot过滤器机制：
//使用OncePerRequestFilter确保每个请求只执行一次
//通过FilterRegistrationBean注册和配置过滤器
//CSP策略配置：
//'self'：只允许同源资源
//'unsafe-inline'：允许内联脚本和样式（开发需要）
//'unsafe-eval'：允许eval()函数（Vue等框架需要）
//data:：允许data URI
//ws://localhost:*：允许WebSocket连接
//条件性HSTS：
//检测HTTPS连接状态
//支持代理转发场景(X-Forwarded-Proto)

