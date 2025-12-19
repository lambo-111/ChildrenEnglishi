package com.childenglish.config;

import com.childenglish.utils.R;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authz.AuthorizationException;
import org.apache.shiro.authz.UnauthorizedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.nio.file.FileSystemException;
import java.time.format.DateTimeParseException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * HTML转义工具方法
     * 防止XSS攻击，转义错误消息中的特殊字符
     */
    private String escapeHtml(String input) {
        if (input == null) {
            return null;
        }
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .replace("/", "&#x2F;");
    }

    /**
     * 转义错误消息，移除用户输入的敏感信息
     */
    private String sanitizeErrorMessage(String message) {
        if (message == null) {
            return null;
        }
        // 转义HTML
        message = escapeHtml(message);
        // 移除rejected value中的用户输入（防止XSS反射）
        message = message.replaceAll("rejected value \\[.*?\\]", "rejected value [已过滤]");
        return message;
    }

    /**
     * 处理HTTP方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<R<Object>> handleHttpRequestMethodNotSupportedException(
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
        
        String errorMessage = String.format(
            "请求方法 '%s' 不支持。端点 '%s' 仅支持以下方法: %s", 
            method, requestURI, supportedMethodsStr
        );
        
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(R.error(errorMessage));
    }

    /**
     * 处理参数验证异常（@Valid注解）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Object> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
            .map(error -> {
                String field = error.getField();
                String message = error.getDefaultMessage();
                // 不返回rejected value，防止XSS反射
                return field + ": " + message;
            })
            .collect(Collectors.joining("; "));
        
        // 转义错误消息
        errorMessage = sanitizeErrorMessage(errorMessage);
        
        return R.error("参数验证失败: " + errorMessage);
    }

    /**
     * 处理绑定异常（表单数据绑定）
     */
    @ExceptionHandler(BindException.class)
    public R<Object> handleBindException(BindException e) {
        String errorMessage = e.getFieldErrors().stream()
            .map(error -> {
                String field = error.getField();
                String message = error.getDefaultMessage();
                // 不返回rejected value，防止XSS反射
                return field + ": " + message;
            })
            .collect(Collectors.joining("; "));
        
        // 转义错误消息
        errorMessage = sanitizeErrorMessage(errorMessage);
        
        return R.error("参数验证失败: " + errorMessage);
    }

    /**
     * 处理 ResponseStatusException - 必须放在 Exception.class 之前
     * 这样 Spring 会优先匹配这个处理器，并返回正确的 HTTP 状态码
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<R<Object>> handleResponseStatusException(ResponseStatusException e) {
        HttpStatus status = e.getStatus();
        String reason = e.getReason();
        if (reason == null) {
            reason = e.getMessage();
        }
        // 转义错误消息，防止XSS
        reason = sanitizeErrorMessage(reason);
        return ResponseEntity.status(status).body(R.error(reason));
    }

    /**
     * 处理所有异常
     */
    @ExceptionHandler(Exception.class)
    public R<Object> handleException(Exception e) {
        e.printStackTrace();
        String message = e.getMessage();
        // 转义错误消息，防止XSS
        message = sanitizeErrorMessage(message);
        return R.error("系统错误: " + message);
    }

    /**
     * 处理空指针异常
     */
    @ExceptionHandler(NullPointerException.class)
    public R<Object> handleNullPointerException(NullPointerException e) {
        return R.error("数据不存在");
    }

    /**
     * 处理数据库访问异常
     */
    @ExceptionHandler(DataAccessException.class)
    public R<Object> handleDataAccessException(DataAccessException e) {
        logger.error("数据库操作失败", e);
        // 不暴露数据库细节，返回友好的错误信息
        return R.error("数据操作失败，请稍后重试");
    }

    /**
     * 处理数据完整性异常（唯一约束、外键约束等）
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public R<Object> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        logger.warn("数据完整性异常", e);
        String message = e.getMessage();
        if (message != null) {
            if (message.contains("UNIQUE") || message.contains("Duplicate entry")) {
                return R.error("数据已存在，不能重复添加");
            } else if (message.contains("FOREIGN KEY") || message.contains("foreign key constraint")) {
                return R.error("关联数据不存在");
            } else if (message.contains("NOT NULL") || message.contains("cannot be null")) {
                return R.error("必填字段不能为空");
            }
        }
        return R.error("数据保存失败");
    }

    /**
     * 处理乐观锁冲突异常
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public R<Object> handleOptimisticLockingFailureException(OptimisticLockingFailureException e) {
        logger.warn("乐观锁冲突", e);
        return R.error("数据已被其他用户修改，请刷新后重试");
    }

    /**
     * 处理数据库死锁异常
     */
    @ExceptionHandler(DeadlockLoserDataAccessException.class)
    public R<Object> handleDeadlockLoserDataAccessException(DeadlockLoserDataAccessException e) {
        logger.warn("数据库死锁", e);
        return R.error("操作冲突，请稍后重试");
    }

    /**
     * 处理文件未找到异常
     */
    @ExceptionHandler(FileNotFoundException.class)
    public R<Object> handleFileNotFoundException(FileNotFoundException e) {
        logger.warn("文件不存在: {}", e.getMessage());
        return R.error("文件不存在");
    }

    /**
     * 处理IO异常（文件操作）
     */
    @ExceptionHandler(IOException.class)
    public R<Object> handleIOException(IOException e) {
        logger.error("IO操作失败", e);
        String message = e.getMessage();
        if (message != null && message.contains("No space left")) {
            return R.error("存储空间不足，请联系管理员");
        }
        return R.error("文件操作失败，请稍后重试");
    }

    /**
     * 处理安全异常
     */
    @ExceptionHandler(SecurityException.class)
    public R<Object> handleSecurityException(SecurityException e) {
        logger.warn("安全异常: {}", e.getMessage());
        return R.error("操作被拒绝，请检查权限");
    }

    /**
     * 处理文件系统异常
     */
    @ExceptionHandler(FileSystemException.class)
    public R<Object> handleFileSystemException(FileSystemException e) {
        logger.error("文件系统异常", e);
        return R.error("文件操作失败，请稍后重试");
    }

    /**
     * 处理网络连接异常
     */
    @ExceptionHandler(ConnectException.class)
    public R<Object> handleConnectException(ConnectException e) {
        logger.error("无法连接到外部服务", e);
        return R.error("服务暂时不可用，请稍后重试");
    }

    /**
     * 处理网络超时异常
     */
    @ExceptionHandler(SocketTimeoutException.class)
    public R<Object> handleSocketTimeoutException(SocketTimeoutException e) {
        logger.warn("网络请求超时", e);
        return R.error("请求超时，请稍后重试");
    }

    /**
     * 处理JSON序列化/反序列化异常
     */
    @ExceptionHandler(JsonProcessingException.class)
    public R<Object> handleJsonProcessingException(JsonProcessingException e) {
        logger.error("JSON处理失败", e);
        return R.error("数据格式错误");
    }

    /**
     * 处理数字格式异常
     */
    @ExceptionHandler(NumberFormatException.class)
    public R<Object> handleNumberFormatException(NumberFormatException e) {
        logger.warn("数字格式错误: {}", e.getMessage());
        return R.error("参数格式错误，请输入有效的数字");
    }

    /**
     * 处理日期时间解析异常
     */
    @ExceptionHandler(DateTimeParseException.class)
    public R<Object> handleDateTimeParseException(DateTimeParseException e) {
        logger.warn("日期时间格式错误: {}", e.getMessage());
        return R.error("日期时间格式错误，请使用正确的格式");
    }

    /**
     * 处理认证异常（用户未登录或认证失败）
     */
    @ExceptionHandler(AuthenticationException.class)
    public R<Object> handleAuthenticationException(AuthenticationException e) {
        logger.warn("用户认证失败: {}", e.getMessage());
        return R.error("用户未登录或认证失败，请重新登录");
    }

    /**
     * 处理授权异常（权限不足）
     */
    @ExceptionHandler({UnauthorizedException.class, AuthorizationException.class})
    public R<Object> handleAuthorizationException(Exception e) {
        logger.warn("用户权限不足: {}", e.getMessage());
        return R.error("权限不足，无法访问该资源");
    }

    /**
     * 处理内存不足错误
     */
    @ExceptionHandler(OutOfMemoryError.class)
    public R<Object> handleOutOfMemoryError(OutOfMemoryError e) {
        logger.error("内存不足", e);
        // 建议系统管理员检查
        return R.error("系统资源不足，请联系管理员");
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public Object handleRuntimeException(RuntimeException e, WebRequest request) {
        String message = e.getMessage();
        // 转义错误消息，防止XSS
        message = sanitizeErrorMessage(message);
        
        // 检查请求的Content-Type，如果是流式响应，直接写入响应流
        if (request instanceof ServletWebRequest) {
            ServletWebRequest servletRequest = (ServletWebRequest) request;
            HttpServletResponse response = servletRequest.getResponse();
            if (response != null) {
                String contentType = response.getContentType();
                // 如果是流式响应类型，直接写入错误信息
                if (contentType != null && contentType.contains("text/event-stream")) {
                    try {
                        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                        response.setContentType(MediaType.TEXT_PLAIN_VALUE);
                        response.getWriter().write("操作失败: " + message);
                        response.getWriter().flush();
                        return null; // 返回null表示已经处理了响应
                    } catch (IOException ex) {
                        // 如果写入失败，继续使用默认的JSON响应
                    }
                }
            }
        }
        
        return R.error("操作失败: " + message);
    }
}