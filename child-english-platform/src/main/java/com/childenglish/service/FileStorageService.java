package com.childenglish.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.max-size:10485760}")
    private long maxFileSize;

    @Value("${file.cleanup-enabled:true}")
    private boolean cleanupEnabled;

    @Value("${file.cleanup-age:86400000}")
    private long cleanupAge;

    // 允许的文件类型
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt",
            "mp3", "wav", "ogg", "webm", "mp4", "avi", "mov", "m4a"
    );

    // 允许的MIME类型
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp",
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain", "audio/mpeg", "audio/wav", "audio/ogg", "audio/webm",
            "video/mp4", "video/avi", "video/quicktime", "audio/x-m4a"
    );

    /**
     * 存储文件
     */
    public String storeFile(MultipartFile file) throws IOException {
        // 安全检查
        validateFile(file);

        // 创建上传目录
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            logger.info("创建上传目录: {}", uploadPath.toAbsolutePath());
        }

        // 生成唯一文件名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName).toLowerCase();
        String fileName = UUID.randomUUID().toString() + "." + fileExtension;

        Path filePath = uploadPath.resolve(fileName);

        // 保存文件
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        logger.info("文件保存成功: {} -> {}", originalFileName, fileName);
        return fileName;
    }

    /**
     * 加载文件
     */
    public byte[] loadFile(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);

        // 安全检查：防止路径遍历攻击
        if (!isSafeFilePath(filePath)) {
            logger.warn("非法文件路径访问尝试: {}", fileName);
            throw new SecurityException("非法文件路径访问");
        }

        if (!Files.exists(filePath)) {
            logger.warn("文件不存在: {}", fileName);
            throw new IOException("文件不存在: " + fileName);
        }

        logger.debug("加载文件: {}", fileName);
        return Files.readAllBytes(filePath);
    }

    /**
     * 删除文件
     */
    public boolean deleteFile(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName);

            // 安全检查：防止路径遍历攻击
            if (!isSafeFilePath(filePath)) {
                logger.warn("非法文件删除尝试: {}", fileName);
                throw new SecurityException("非法文件路径访问");
            }

            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("文件删除成功: {}", fileName);
            } else {
                logger.warn("文件删除失败，文件可能不存在: {}", fileName);
            }
            return deleted;
        } catch (IOException e) {
            logger.error("删除文件失败: {}", fileName, e);
            return false;
        } catch (SecurityException e) {
            logger.error("安全异常: {}", fileName, e);
            return false;
        }
    }

    /**
     * 文件验证 - 增强安全检查
     */
    private void validateFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("文件不能为空");
        }

        // 检查文件大小
        if (file.getSize() > maxFileSize) {
            throw new IOException("文件大小不能超过" + (maxFileSize / 1024 / 1024) + "MB");
        }

        // 检查文件扩展名
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.contains("..")) {
            throw new SecurityException("文件名包含非法字符");
        }

        String fileExtension = getFileExtension(originalFileName).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(fileExtension)) {
            throw new IOException("不支持的文件类型: " + fileExtension);
        }

        // 检查MIME类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new IOException("不支持的文件格式: " + contentType);
        }

        // 多层安全检查
        com.childenglish.utils.SecurityUtils.FileSecurityCheckResult securityCheck = 
            com.childenglish.utils.SecurityUtils.checkFileSecurity(file);
        
        if (!securityCheck.isSafe()) {
            logger.warn("文件安全检查失败: {} - {}", originalFileName, securityCheck.getMessage());
            throw new SecurityException("文件安全检查失败: " + securityCheck.getMessage());
        }

        logger.debug("文件验证通过: {} ({}), 大小: {} bytes",
                originalFileName, contentType, file.getSize());
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "dat"; // 默认扩展名
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    /**
     * 安全检查：防止路径遍历攻击
     */
    private boolean isSafeFilePath(Path filePath) {
        try {
            Path normalizedPath = filePath.normalize();
            Path uploadDirPath = Paths.get(uploadDir).normalize();
            return normalizedPath.startsWith(uploadDirPath) &&
                    !normalizedPath.equals(uploadDirPath);
        } catch (Exception e) {
            logger.error("文件路径安全检查异常", e);
            return false;
        }
    }

    /**
     * 获取文件信息
     */
    public Map<String, Object> getFileInfo(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);

        // 安全检查
        if (!isSafeFilePath(filePath)) {
            throw new SecurityException("非法文件路径访问");
        }

        if (!Files.exists(filePath)) {
            throw new IOException("文件不存在: " + fileName);
        }

        Map<String, Object> fileInfo = new HashMap<>();
        fileInfo.put("fileName", fileName);
        fileInfo.put("size", Files.size(filePath));
        fileInfo.put("lastModified", Files.getLastModifiedTime(filePath).toMillis());
        fileInfo.put("isRegularFile", Files.isRegularFile(filePath));
        fileInfo.put("isReadable", Files.isReadable(filePath));
        fileInfo.put("isWritable", Files.isWritable(filePath));

        try {
            fileInfo.put("mimeType", Files.probeContentType(filePath));
        } catch (IOException e) {
            fileInfo.put("mimeType", "unknown");
        }

        logger.debug("获取文件信息: {}", fileName);
        return fileInfo;
    }

    /**
     * 清理临时文件 - 定时任务
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点执行
    public void cleanupOldFiles() {
        if (!cleanupEnabled) {
            logger.debug("文件清理功能已禁用");
            return;
        }

        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                return;
            }

            long currentTime = System.currentTimeMillis();
            int cleanedCount = 0;

            // 使用 try-with-resources 确保 Stream 正确关闭
            try (Stream<Path> files = Files.list(uploadPath)) {
                cleanedCount = (int) files
                        .filter(Files::isRegularFile)
                        .filter(path -> {
                            try {
                                long fileAge = currentTime - Files.getLastModifiedTime(path).toMillis();
                                return fileAge > cleanupAge;
                            } catch (IOException e) {
                                logger.warn("无法获取文件修改时间: {}", path.getFileName(), e);
                                return false;
                            }
                        })
                        .mapToInt(path -> {
                            try {
                                Files.deleteIfExists(path);
                                logger.info("清理文件: {}", path.getFileName());
                                return 1;
                            } catch (IOException e) {
                                logger.error("清理文件失败: {}", path.getFileName(), e);
                                return 0;
                            }
                        })
                        .sum();
            }

            logger.info("文件清理完成，共清理 {} 个文件", cleanedCount);

        } catch (IOException e) {
            logger.error("文件清理过程发生异常", e);
        }
    }

    /**
     * 获取存储目录信息
     */
    public Map<String, Object> getStorageInfo() {
        Map<String, Object> storageInfo = new HashMap<>();

        try {
            Path uploadPath = Paths.get(uploadDir);
            if (Files.exists(uploadPath)) {
                try (Stream<Path> files = Files.list(uploadPath)) {
                    long fileCount = files.filter(Files::isRegularFile).count();
                    storageInfo.put("fileCount", fileCount);
                }

                // 计算目录大小（简化版）
                try (Stream<Path> files = Files.walk(uploadPath)) {
                    long totalSize = files
                            .filter(Files::isRegularFile)
                            .mapToLong(path -> {
                                try {
                                    return Files.size(path);
                                } catch (IOException e) {
                                    return 0L;
                                }
                            })
                            .sum();
                    storageInfo.put("totalSize", totalSize);
                    storageInfo.put("totalSizeMB", totalSize / 1024 / 1024);
                }
            } else {
                storageInfo.put("fileCount", 0);
                storageInfo.put("totalSize", 0);
                storageInfo.put("totalSizeMB", 0);
            }

            storageInfo.put("uploadDir", uploadPath.toAbsolutePath().toString());
            storageInfo.put("maxFileSize", maxFileSize);
            storageInfo.put("maxFileSizeMB", maxFileSize / 1024 / 1024);
            storageInfo.put("cleanupEnabled", cleanupEnabled);
            storageInfo.put("cleanupAge", cleanupAge);
            storageInfo.put("allowedExtensions", ALLOWED_EXTENSIONS);

        } catch (IOException e) {
            logger.error("获取存储信息失败", e);
            storageInfo.put("error", e.getMessage());
        }

        return storageInfo;
    }

    /**
     * 手动触发文件清理
     */
    public Map<String, Object> manualCleanup() {
        Map<String, Object> result = new HashMap<>();
        result.put("timestamp", System.currentTimeMillis());
        result.put("cleanupEnabled", cleanupEnabled);

        if (cleanupEnabled) {
            try {
                cleanupOldFiles();
                result.put("status", "success");
                result.put("message", "手动清理完成");
            } catch (Exception e) {
                result.put("status", "error");
                result.put("message", e.getMessage());
            }
        } else {
            result.put("status", "skipped");
            result.put("message", "文件清理功能已禁用");
        }

        return result;
    }
}