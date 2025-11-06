package com.childenglish.config;

import com.childenglish.utils.R;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理HTTP方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public R handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException e, 
            HttpServletRequest request) {
        String method = e.getMethod();
        String[] supportedMethods = e.getSupportedMethods();
        String requestURI = request.getRequestURI();
        
        System.err.println("========================================");
        System.err.println("HTTP方法不支持异常:");
        System.err.println("请求URI: " + requestURI);
        System.err.println("请求方法: " + method);
        System.err.println("支持的方法: " + (supportedMethods != null ? String.join(", ", supportedMethods) : "无"));
        System.err.println("========================================");
        
        String supportedMethodsStr = supportedMethods != null && supportedMethods.length > 0 
            ? String.join(", ", supportedMethods) 
            : "无";
        
        return R.error(String.format(
            "请求方法 '%s' 不支持。端点 '%s' 仅支持以下方法: %s", 
            method, requestURI, supportedMethodsStr
        ));
    }

    /**
     * 处理所有异常
     */
    @ExceptionHandler(Exception.class)
    public R handleException(Exception e) {
        e.printStackTrace();
        return R.error("系统错误: " + e.getMessage());
    }

    /**
     * 处理空指针异常
     */
    @ExceptionHandler(NullPointerException.class)
    public R handleNullPointerException(NullPointerException e) {
        return R.error("数据不存在");
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public R handleRuntimeException(RuntimeException e) {
        return R.error("操作失败: " + e.getMessage());
    }
}