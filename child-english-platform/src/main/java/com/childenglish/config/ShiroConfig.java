package com.childenglish.config;

import com.childenglish.filter.RestAuthenticationFilter;
import com.childenglish.shiro.UserRealm;
import com.childenglish.utils.JwtUtil;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.apache.shiro.web.servlet.SimpleCookie;
import org.apache.shiro.web.session.mgt.DefaultWebSessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import javax.servlet.Filter;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class ShiroConfig {

    @Autowired
    private JwtUtil jwtUtil;

    @Bean
    public UserRealm userRealm() {
        return new UserRealm();
    }

    @Bean
    public DefaultWebSecurityManager securityManager() {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(userRealm());
        securityManager.setSessionManager(sessionManager());
        return securityManager;
    }

    @Bean
    public DefaultWebSessionManager sessionManager() {
        DefaultWebSessionManager sessionManager = new DefaultWebSessionManager();
        sessionManager.setGlobalSessionTimeout(1_800_000); // 30 min
        sessionManager.setDeleteInvalidSessions(true);
        sessionManager.setSessionValidationSchedulerEnabled(true);
        sessionManager.setSessionValidationInterval(3_600_000); // 1 h
        // 允许多会话：不限制同一用户的并发会话数
        sessionManager.setSessionIdCookieEnabled(true);
        sessionManager.setSessionIdUrlRewritingEnabled(false);
        
        // 配置Session Cookie
        SimpleCookie sessionIdCookie = new SimpleCookie();
        sessionIdCookie.setName("JSESSIONID"); // 使用标准名称
        sessionIdCookie.setPath("/");
        sessionIdCookie.setHttpOnly(true);
        sessionIdCookie.setMaxAge(-1); // 浏览器关闭时过期
        sessionManager.setSessionIdCookie(sessionIdCookie);
        
        return sessionManager;
    }

    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(DefaultWebSecurityManager securityManager) {
        ShiroFilterFactoryBean shiroFilter = new ShiroFilterFactoryBean();
        shiroFilter.setSecurityManager(securityManager);

        shiroFilter.setLoginUrl("/login");
        shiroFilter.setUnauthorizedUrl("/unauthorized");

        // 注册 CORS 过滤器和REST认证过滤器
        Map<String, Filter> filters = new LinkedHashMap<>();
        filters.put("cors", corsFilter());
        RestAuthenticationFilter restAuthFilter = new RestAuthenticationFilter();
        restAuthFilter.setJwtUtil(jwtUtil); // 注入JwtUtil以支持JWT Token认证
        filters.put("restAuthc", restAuthFilter); // REST API认证过滤器
        shiroFilter.setFilters(filters);

        Map<String, String> filterMap = new LinkedHashMap<>();
        /* ===== 匿名放行 ===== */
        filterMap.put("/", "anon");
        filterMap.put("/login", "anon");
        filterMap.put("/logout", "cors,restAuthc");
        filterMap.put("/user/info", "cors,restAuthc");
        filterMap.put("/user/permissions", "cors,restAuthc");
        filterMap.put("/unauthorized", "anon");
        filterMap.put("/error", "anon");
        filterMap.put("/admin/**", "cors,restAuthc");
        filterMap.put("/health", "anon");
        filterMap.put("/test", "anon");
        filterMap.put("/cluster/**", "cors,restAuthc");
        filterMap.put("/api/check-username", "anon"); // 用户名检查
        filterMap.put("/api/register", "anon");
        filterMap.put("/api/register-child", "anon"); // 儿童注册
        filterMap.put("/api/validate-password", "anon"); // 密码验证
        filterMap.put("/api/validate-email", "anon"); // 邮箱验证
        filterMap.put("/api/validate-phone", "anon"); // 手机号验证
        filterMap.put("/api/classes", "cors,restAuthc");
        filterMap.put("/api/classes/**", "cors,restAuthc");
        filterMap.put("/api/students", "cors,restAuthc");
        filterMap.put("/api/students/**", "cors,restAuthc");
        filterMap.put("/api/students/debug", "cors,restAuthc");
        filterMap.put("/api/captcha", "anon"); // 验证码获取端点
        filterMap.put("/api/csrf-token", "anon"); // CSRF Token获取端点
        filterMap.put("/csrf-token", "anon"); // CSRF Token获取端点（备选）
        filterMap.put("/api/encryption/**", "cors,restAuthc");
        filterMap.put("/api/forgot-password/**", "anon"); // 找回密码端点
        filterMap.put("/file/health", "anon");
        filterMap.put("/file/preview/**", "anon");
        filterMap.put("/file/download/**", "anon");
        filterMap.put("/file/download/info/**", "anon");
        filterMap.put("/file/**", "cors,restAuthc");
        filterMap.put("/api/guidance/**", "cors,restAuthc");
        filterMap.put("/learning/leaderboard", "cors,restAuthc");
        filterMap.put("/learning/game/levels", "cors,restAuthc");
        filterMap.put("/carousel/slides/all", "cors,restAuthc");
        filterMap.put("/carousel/slides/*/status", "cors,restAuthc");
        filterMap.put("/carousel/slides/*", "anon");
        filterMap.put("/carousel/slides", "anon");
        filterMap.put("/carousel/**", "cors,restAuthc");
        filterMap.put("/audio-library/**", "cors,restAuthc");
        filterMap.put("/api/message/**", "cors,restAuthc"); // 消息接口，需要认证（使用REST过滤器）
        filterMap.put("/api/chat/**", "cors,restAuthc");
        filterMap.put("/api/sync/**", "cors,restAuthc"); // 内网运维方案收敛
        filterMap.put("/ws/**", "anon"); // WebSocket端点，允许匿名（在握手时验证）

        /* ===== 静态资源 ===== */
        filterMap.put("/static/**", "anon");
        filterMap.put("/css/**", "anon");
        filterMap.put("/js/**", "anon");
        filterMap.put("/images/**", "anon");
        filterMap.put("/favicon.ico", "anon");

        /* ===== 需要认证 ===== */
        filterMap.put("/learning/**", "cors,restAuthc"); // Switch to JWT-capable restAuthc
        filterMap.put("/parent/update-info", "cors,restAuthc"); // 家长更新信息接口，使用REST认证
        filterMap.put("/parent/children", "cors,restAuthc"); // 获取孩子列表接口，使用REST认证
        filterMap.put("/parent/study-plan", "cors,restAuthc"); // 创建学习计划接口，使用REST认证
        filterMap.put("/parent/study-plans/**", "cors,restAuthc"); // 学习计划相关接口（包括删除），使用REST认证
        filterMap.put("/parent/study-plans", "cors,restAuthc"); // 获取学习计划列表接口，使用REST认证
        filterMap.put("/parent/feedback/**", "cors,restAuthc"); // 帮助中心留言接口，使用REST认证
        filterMap.put("/parent/**", "cors,authc");
        filterMap.put("/child/study-plans", "cors,restAuthc"); // 学生获取学习计划列表接口，使用REST认证
        filterMap.put("/child/study-plans/**", "cors,restAuthc"); // 学生完成学习计划接口，使用REST认证
        filterMap.put("/child/learning-records/**", "cors,restAuthc"); // 学生学习记录同步接口，使用REST认证
        filterMap.put("/child/**", "cors,restAuthc"); // 其他学生接口，使用REST认证（必须放在最后，因为Shiro按顺序匹配）
        filterMap.put("/teacher/update-info", "cors,restAuthc"); // 老师更新信息接口，使用REST认证
        filterMap.put("/teacher/students/learning-stats", "cors,restAuthc"); // 批量获取学生学习统计接口，使用REST认证
        filterMap.put("/teacher/student/**/learning-stats", "cors,restAuthc"); // 单个学生学习统计接口，使用REST认证
        filterMap.put("/teacher/student/**/learning-records", "cors,restAuthc"); // 学生学习记录接口，使用REST认证
        filterMap.put("/teacher/recommendation/**", "cors,restAuthc"); // 教师推荐和指导接口，使用REST认证
        filterMap.put("/teacher/**", "cors,restAuthc"); // 其他老师接口，使用REST认证
        filterMap.put("/teaching/**", "cors,authc");
        filterMap.put("/system/**", "cors,authc");

        /* ===== 其余全部先过 CORS 再认证 ===== */
        filterMap.put("/**", "cors,authc");

        shiroFilter.setFilterChainDefinitionMap(filterMap);
        return shiroFilter;
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        /* ===== 允许的前端 dev 地址 ===== */
        config.addAllowedOrigin("http://localhost:5173"); // Vite 默认
        config.addAllowedOrigin("http://localhost:5174"); // Vite 其他端口
        config.addAllowedOrigin("http://localhost:5175"); // Vite 其他端口
        config.addAllowedOrigin("http://localhost:3000"); // React 常用
        config.addAllowedOrigin("http://localhost:8080"); // 自身
        config.addAllowedOrigin("http://localhost:8081"); // 集群节点
        config.addAllowedOrigin("http://localhost:8082");
        config.addAllowedOrigin("http://localhost:80");
        config.addAllowedOrigin("http://localhost");
        config.addAllowedOrigin("http://localhost:8000"); // Python HTTP服务器（测试页面）
        config.addAllowedOrigin("http://127.0.0.1:8000"); // Python HTTP服务器
        config.addAllowedOrigin("http://127.0.0.1:5173");
        config.addAllowedOrigin("http://127.0.0.1:5174"); // Vite 其他端口
        config.addAllowedOrigin("http://127.0.0.1:5175"); // Vite 其他端口
        config.addAllowedOrigin("http://127.0.0.1:8080");
        config.addAllowedOrigin("http://localhost:8088");
        config.addAllowedOrigin("http://127.0.0.1:8088");
        config.addAllowedOrigin("http://localhost:8888");
        config.addAllowedOrigin("http://127.0.0.1:8888");
        
        // 允许暴露自定义响应头（重要：用于CSRF Token）
        config.addExposedHeader("X-CSRF-TOKEN");

        /* ===== 允许任何头、方法、凭证 ===== */
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        config.setAllowCredentials(true);

        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}