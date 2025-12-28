package com.childenglish.service;

import com.childenglish.entity.LogEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;

/**
 * 日志服务类
 * 提供日志读取、搜索、统计等功能
 */
@Service
public class LogService {

    private static final Logger logger = LoggerFactory.getLogger(LogService.class);

    // 日志格式: 2025-12-04 10:30:45.123 [thread-name] LEVEL logger.name - message
    private static final Pattern LOG_PATTERN = Pattern.compile(
        "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}) \\[(.+?)\\] (TRACE|DEBUG|INFO|WARN|ERROR) (.+?) - (.+)$"
    );

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Value("${logging.file.name:logs/child-english.log}")
    private String logFilePath;

    /**
     * 获取日志文件路径
     */
    private Path getLogFilePath() {
        // 如果是相对路径，从项目根目录开始
        if (logFilePath.startsWith("logs/")) {
            String projectRoot = System.getProperty("user.dir");
            return Paths.get(projectRoot, logFilePath);
        }
        return Paths.get(logFilePath);
    }

    /**
     * 获取所有日志文件（包括历史压缩文件）
     */
    private List<Path> getAllLogFiles() {
        List<Path> logFiles = new ArrayList<>();
        Path logPath = getLogFilePath();
        Path logDir = logPath.getParent();
        String logFileName = logPath.getFileName().toString();

        try {
            // 添加当前日志文件
            if (Files.exists(logPath)) {
                logFiles.add(logPath);
            }

            // 查找历史日志文件（压缩的 .gz 文件）
            if (logDir != null && Files.exists(logDir)) {
                Files.list(logDir)
                    .filter(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.startsWith(logFileName) && 
                               (fileName.endsWith(".gz") || fileName.endsWith(".log"));
                    })
                    .sorted((p1, p2) -> {
                        // 按文件名倒序排列（最新的在前）
                        return p2.getFileName().toString().compareTo(p1.getFileName().toString());
                    })
                    .forEach(logFiles::add);
            }
        } catch (IOException e) {
            logger.error("获取日志文件列表失败", e);
        }

        return logFiles;
    }

    /**
     * 解析单行日志
     */
    private LogEntry parseLogLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        Matcher matcher = LOG_PATTERN.matcher(line);
        if (matcher.matches()) {
            try {
                String timestamp = matcher.group(1);
                String thread = matcher.group(2);
                String level = matcher.group(3);
                String loggerName = matcher.group(4);
                String message = matcher.group(5);

                LogEntry entry = new LogEntry(timestamp, thread, level, loggerName, message, line);
                
                // 解析日期时间
                try {
                    LocalDateTime dateTime = LocalDateTime.parse(timestamp, DATE_TIME_FORMATTER);
                    entry.setDateTime(dateTime);
                } catch (DateTimeParseException e) {
                    LogService.logger.debug("解析日志时间失败: {}", timestamp);
                }

                return entry;
            } catch (Exception e) {
                LogService.logger.debug("解析日志行失败: {}", line);
            }
        }

        // 如果无法解析，返回原始行
        LogEntry entry = new LogEntry();
        entry.setRawLine(line);
        entry.setMessage(line);
        return entry;
    }

    /**
     * 读取日志文件内容
     */
    private List<String> readLogFile(Path logFile) throws IOException {
        List<String> lines = new ArrayList<>();
        
        if (logFile.toString().endsWith(".gz")) {
            // 读取压缩文件
            try (GZIPInputStream gzipIn = new GZIPInputStream(Files.newInputStream(logFile));
                 BufferedReader reader = new BufferedReader(
                     new InputStreamReader(gzipIn, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }
        } else {
            // 读取普通文件
            try (BufferedReader reader = Files.newBufferedReader(logFile, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }
        }

        return lines;
    }

    /**
     * 查询日志
     * 
     * @param level 日志级别过滤（可选）
     * @param keyword 关键词搜索（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param limit 返回条数限制
     * @return 日志条目列表
     */
    public List<LogEntry> queryLogs(String level, String keyword, LocalDateTime startTime, 
                                     LocalDateTime endTime, int limit) {
        List<LogEntry> allLogs = new ArrayList<>();
        
        try {
            List<Path> logFiles = getAllLogFiles();
            
            for (Path logFile : logFiles) {
                try {
                    List<String> lines = readLogFile(logFile);
                    
                    for (String line : lines) {
                        LogEntry entry = parseLogLine(line);
                        if (entry != null) {
                            // 级别过滤
                            if (level != null && !level.isEmpty() && 
                                !level.equalsIgnoreCase(entry.getLevel())) {
                                continue;
                            }
                            
                            // 关键词过滤
                            if (keyword != null && !keyword.isEmpty()) {
                                String searchText = entry.getRawLine() != null ? 
                                    entry.getRawLine() : entry.getMessage();
                                if (searchText == null || 
                                    !searchText.toLowerCase().contains(keyword.toLowerCase())) {
                                    continue;
                                }
                            }
                            
                            // 时间范围过滤
                            if (startTime != null && entry.getDateTime() != null && 
                                entry.getDateTime().isBefore(startTime)) {
                                continue;
                            }
                            if (endTime != null && entry.getDateTime() != null && 
                                entry.getDateTime().isAfter(endTime)) {
                                continue;
                            }
                            
                            allLogs.add(entry);
                        }
                    }
                } catch (IOException e) {
                    logger.warn("读取日志文件失败: {}", logFile, e);
                }
            }
            
            // 按时间倒序排列（最新的在前）
            allLogs.sort((e1, e2) -> {
                if (e1.getDateTime() != null && e2.getDateTime() != null) {
                    return e2.getDateTime().compareTo(e1.getDateTime());
                }
                return 0;
            });
            
            // 限制返回数量
            if (limit > 0 && allLogs.size() > limit) {
                return allLogs.subList(0, limit);
            }
            
        } catch (Exception e) {
            logger.error("查询日志失败", e);
        }
        
        return allLogs;
    }

    /**
     * 获取日志统计信息
     */
    public Map<String, Object> getLogStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            List<LogEntry> allLogs = queryLogs(null, null, startTime, endTime, 0);
            
            // 按级别统计
            Map<String, Long> levelCount = allLogs.stream()
                .filter(e -> e.getLevel() != null)
                .collect(Collectors.groupingBy(
                    LogEntry::getLevel,
                    Collectors.counting()
                ));
            
            statistics.put("total", allLogs.size());
            statistics.put("levelCount", levelCount);
            statistics.put("errorCount", levelCount.getOrDefault("ERROR", 0L));
            statistics.put("warnCount", levelCount.getOrDefault("WARN", 0L));
            statistics.put("infoCount", levelCount.getOrDefault("INFO", 0L));
            statistics.put("debugCount", levelCount.getOrDefault("DEBUG", 0L));
            
            // 获取最近的错误日志
            List<LogEntry> recentErrors = allLogs.stream()
                .filter(e -> "ERROR".equals(e.getLevel()))
                .limit(10)
                .collect(Collectors.toList());
            
            statistics.put("recentErrors", recentErrors);
            
            // 按日志器统计（Top 10）
            Map<String, Long> loggerCount = allLogs.stream()
                .filter(e -> e.getLogger() != null)
                .collect(Collectors.groupingBy(
                    LogEntry::getLogger,
                    Collectors.counting()
                ));
            
            List<Map<String, Object>> topLoggers = loggerCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("logger", entry.getKey());
                    item.put("count", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());
            
            statistics.put("topLoggers", topLoggers);
            
        } catch (Exception e) {
            logger.error("获取日志统计失败", e);
            statistics.put("error", e.getMessage());
        }
        
        return statistics;
    }

    /**
     * 获取日志文件列表
     */
    public List<Map<String, Object>> getLogFiles() {
        List<Map<String, Object>> files = new ArrayList<>();
        
        try {
            List<Path> logFiles = getAllLogFiles();
            
            for (Path logFile : logFiles) {
                Map<String, Object> fileInfo = new HashMap<>();
                fileInfo.put("name", logFile.getFileName().toString());
                fileInfo.put("path", logFile.toString());
                fileInfo.put("size", Files.size(logFile));
                fileInfo.put("lastModified", Files.getLastModifiedTime(logFile).toMillis());
                fileInfo.put("compressed", logFile.toString().endsWith(".gz"));
                files.add(fileInfo);
            }
        } catch (Exception e) {
            logger.error("获取日志文件列表失败", e);
        }
        
        return files;
    }
}

