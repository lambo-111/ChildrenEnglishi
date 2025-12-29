package com.childenglish.config;

import com.childenglish.filter.XSSFilter;
import com.childenglish.filter.CSRFFilter;
import com.childenglish.filter.RateLimitFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *  * 实现原理总结
 *  * 过滤器执行顺序：
 *  * XSSFilter (Order=1)：最先执行，清理输入中的恶意脚本
 *  * CSRFFilter (Order=2)：第二执行，验证请求的合法性
 *  * RateLimitFilter (Order=3)：最后执行，限制请求频率
 *  * 安全防护层次：
 *  * 输入层防护：XSS过滤器清理所有输入参数
 *  * 请求层防护：CSRF过滤器验证跨站请求
 *  * 频率层防护：限流过滤器防止DoS攻击
 * 安全配置类
 * 配置XSS防护、CSRF防护、DoS防护等安全过滤器
 */
//声明这是一个Spring配置类，用于定义Bean和配置应用程序的安全组件。
@Configuration
public class SecurityConfig {

    /**
     * XSS防护过滤器
     */
    //Bean：将XSSFilter注册为Spring Bean（Spring Bean 是 Spring 容器创建 / 管理的 Java 对象，是 Spring 应用的核心组件，由 IoC 容器统一管控生命周期与依赖。）
    //addUrlPatterns("/*")：对所有URL路径生效
    //setOrder(1)：设置过滤器优先级为1（最高优先级）
    @Bean
    public FilterRegistrationBean<XSSFilter> xssFilter() {
        FilterRegistrationBean<XSSFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new XSSFilter());
        registration.addUrlPatterns("/*");
        registration.setName("xssFilter");
        registration.setOrder(1);
        return registration;
    }

    /**
     * CSRF防护过滤器
     * CSRF 防护过滤器的作用是验证请求合法性，拦截跨站伪造请求，防止未授权操作，保障 Web 应用安全。
     */
    //优先级为2，在XSS过滤器之后执行
    //同样对所有URL路径生效
    //防止跨站请求伪造攻击
    @Bean
    public FilterRegistrationBean<CSRFFilter> csrfFilter() {
        FilterRegistrationBean<CSRFFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new CSRFFilter());
        registration.addUrlPatterns("/*");
        registration.setName("csrfFilter");
        registration.setOrder(2);
        return registration;
    }

    /**
     * 限流过滤器 - 防止DoS攻击
     * 防止 DoS 攻击是防护系统资源被恶意消耗，保障服务正常响应的安全措施，含流量过滤、资源隔离等手段。
     */
    //优先级为3，最后执行
    //防止DoS攻击和暴力破解
    //限制请求频率
    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilter() {
        FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RateLimitFilter());
        registration.addUrlPatterns("/*");
        registration.setName("rateLimitFilter");
        registration.setOrder(3);
        return registration;
    }
}

