package com.childenglish.utils;

import java.util.regex.Pattern;

/**
 * 验证模式常量类
 * 统一管理所有正则表达式模式，避免重复定义
 */
public class ValidationPatterns {
    
    // 用户名：4-20位字母、数字或下划线
    public static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,20}$");
    
    // 密码：8-20位，必须包含字母和数字，可选特殊字符
    public static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{8,20}$");
    
    // 邮箱格式
    public static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    
    // 手机号：11位数字，1开头
    public static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    // 昵称：2-20位汉字、字母、数字或下划线
    public static final Pattern NICKNAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z0-9_]{2,20}$");
    
    private ValidationPatterns() {
        // 工具类，禁止实例化
    }
}

