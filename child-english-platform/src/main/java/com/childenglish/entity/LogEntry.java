package com.childenglish.entity;

import java.time.LocalDateTime;

/**
 * 日志条目实体类
 * 用于封装日志查询结果
 */
public class LogEntry {
    private String timestamp;      // 时间戳
    private String thread;        // 线程名
    private String level;         // 日志级别 (INFO, ERROR, WARN, DEBUG, TRACE)
    private String logger;        // 日志器名称
    private String message;       // 日志消息
    private String rawLine;       // 原始日志行
    private LocalDateTime dateTime; // 解析后的日期时间对象

    public LogEntry() {
    }

    public LogEntry(String timestamp, String thread, String level, String logger, String message, String rawLine) {
        this.timestamp = timestamp;
        this.thread = thread;
        this.level = level;
        this.logger = logger;
        this.message = message;
        this.rawLine = rawLine;
    }

    // Getters and Setters
    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getThread() {
        return thread;
    }

    public void setThread(String thread) {
        this.thread = thread;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getLogger() {
        return logger;
    }

    public void setLogger(String logger) {
        this.logger = logger;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRawLine() {
        return rawLine;
    }

    public void setRawLine(String rawLine) {
        this.rawLine = rawLine;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
}

