package com.childenglish.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    // 允许的文件类型
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt",
            "mp3", "wav", "ogg", "webm", "mp4", "avi"
    );

    // 允许的MIME类型
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif",
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain", "audio/mpeg", "audio/wav", "audio/ogg", "audio/webm",
            "video/mp4", "video/avi"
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
        }

        // 生成唯一文件名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        String fileName = UUID.randomUUID().toString() + "." + fileExtension;

        Path filePath = uploadPath.resolve(fileName);

        // 保存文件
        Files.copy(file.getInputStream(), filePath);

        return fileName;
    }

    /**
     * 加载文件
     */
    public byte[] loadFile(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);

        // 安全检查：防止路径遍历攻击
        if (!isSafeFilePath(filePath)) {
            throw new SecurityException("非法文件路径访问");
        }

        if (!Files.exists(filePath)) {
            throw new IOException("文件不存在: " + fileName);
        }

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
                throw new SecurityException("非法文件路径访问");
            }

            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("删除文件失败: " + e.getMessage());
            return false;
        } catch (SecurityException e) {
            System.err.println("安全异常: " + e.getMessage());
            return false;
        }
    }

    /**
     * 文件验证
     */
    private void validateFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("文件不能为空");
        }

        // 检查文件大小 (10MB限制)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IOException("文件大小不能超过10MB");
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
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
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
            return normalizedPath.startsWith(uploadDirPath);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取文件信息
     */
    public Map<String, Object> getFileInfo(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);

        if (!Files.exists(filePath)) {
            throw new IOException("文件不存在: " + fileName);
        }

        Map<String, Object> fileInfo = new HashMap<>();
        fileInfo.put("fileName", fileName);
        fileInfo.put("size", Files.size(filePath));
        fileInfo.put("lastModified", Files.getLastModifiedTime(filePath).toString());
        fileInfo.put("isRegularFile", Files.isRegularFile(filePath));

        return fileInfo;
    }

    /**
     * 清理临时文件
     */
    public void cleanupOldFiles(long maxAgeMillis) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            return;
        }

        long currentTime = System.currentTimeMillis();

        // 使用 try-with-resources 确保 Stream 正确关闭
        try (Stream<Path> files = Files.list(uploadPath)) {
            files.filter(path -> {
                        try {
                            long fileAge = currentTime - Files.getLastModifiedTime(path).toMillis();
                            return fileAge > maxAgeMillis;
                        } catch (IOException e) {
                            return false;
                        }
                    })
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                            System.out.println("清理文件: " + path.getFileName().toString());
                        } catch (IOException e) {
                            System.err.println("清理文件失败: " + e.getMessage());
                        }
                    });
        }
    }
}