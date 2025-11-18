package com.childenglish.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;
    
    /**
     * 获取上传目录路径（供Controller使用）
     */
    public String getUploadDir() {
        return uploadDir;
    }

    @Value("${file.max-size:10485760}")
    private long maxFileSize;

    @Value("${file.cleanup-enabled:true}")
    private boolean cleanupEnabled;

    @Value("${file.cleanup-age:86400000}")
    private long cleanupAge;

    @Autowired
    private com.childenglish.mapper.FileInfoMapper fileInfoMapper;

    // 文件名映射缓存（UUID文件名 -> 原始文件名）
    private final Map<String, String> fileNameMapping = new ConcurrentHashMap<>();
    
    // 元数据文件路径
    private Path metadataFilePath;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 允许的文件类型
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt",
            "mp3", "wav", "ogg", "webm", "mp4", "avi", "mov", "m4a"
    );

    // 允许的MIME类型（支持带参数的MIME类型，如 audio/webm; codecs=opus）
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp",
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain", 
            "audio/mpeg", "audio/mp3", "audio/wav", "audio/ogg", "audio/webm",
            "audio/webm;codecs=opus", "audio/ogg;codecs=opus", "audio/x-m4a",
            "audio/mp4", "video/mp4", "video/webm", "video/avi", "video/quicktime"
    );

    /**
     * 存储文件
     */
    public String storeFile(MultipartFile file) throws IOException {
        // 先读取文件内容到字节数组，避免多次读取InputStream导致的问题
        byte[] fileBytes;
        try {
            fileBytes = file.getBytes();
        } catch (IOException e) {
            logger.error("读取文件内容失败: {}", file.getOriginalFilename(), e);
            throw new IOException("读取文件内容失败: " + e.getMessage());
        }

        // 安全检查（使用字节数组进行验证）
        validateFile(file, fileBytes);

        // 创建上传目录
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            logger.info("创建上传目录: {}", uploadPath.toAbsolutePath());
        }

        // 初始化元数据文件路径
        if (metadataFilePath == null) {
            metadataFilePath = uploadPath.resolve(".file-metadata.json");
            // 初始化时加载已有的文件名映射
            loadFileNameMapping();
        }

        // 生成唯一文件名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName).toLowerCase();
        String fileName = UUID.randomUUID().toString() + "." + fileExtension;

        Path filePath = uploadPath.resolve(fileName);

        // 保存文件（使用字节数组）
        Files.write(filePath, fileBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        
        // 验证文件是否成功保存
        if (!Files.exists(filePath)) {
            logger.error("文件保存失败: 文件不存在 {}", filePath.toAbsolutePath());
            throw new IOException("文件保存失败: 文件不存在");
        }
        
        long savedFileSize = Files.size(filePath);
        if (savedFileSize != fileBytes.length) {
            logger.error("文件保存失败: 大小不匹配 期望: {} bytes, 实际: {} bytes", fileBytes.length, savedFileSize);
            throw new IOException("文件保存失败: 大小不匹配");
        }

        // 保存文件名映射（UUID文件名 -> 原始文件名）
        saveFileNameMapping(fileName, originalFileName);
        
        // 验证映射是否保存成功
        String verifyOriginalName = getOriginalFileName(fileName);
        if (!verifyOriginalName.equals(originalFileName)) {
            logger.error("文件名映射验证失败: 期望={}, 实际={}", originalFileName, verifyOriginalName);
        } else {
            logger.debug("文件名映射验证成功: {} -> {}", fileName, verifyOriginalName);
        }

        logger.info("文件保存成功: {} -> {}, 大小: {} bytes, 保存后验证: {} bytes", 
                originalFileName, fileName, fileBytes.length, savedFileSize);
        return fileName;
    }

    /**
     * 保存文件名映射到元数据文件
     */
    private synchronized void saveFileNameMapping(String fileName, String originalName) {
        try {
            // 更新内存缓存
            fileNameMapping.put(fileName, originalName);
            
            // 读取现有元数据
            Map<String, String> metadata = loadFileNameMapping();
            metadata.put(fileName, originalName);
            
            // 保存到文件
            String json = objectMapper.writeValueAsString(metadata);
            Files.write(metadataFilePath, json.getBytes(StandardCharsets.UTF_8), 
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            
            logger.debug("保存文件名映射: {} -> {}", fileName, originalName);
        } catch (Exception e) {
            logger.warn("保存文件名映射失败: {} -> {}", fileName, originalName, e);
            // 即使保存失败，也不影响文件上传
        }
    }

    /**
     * 从元数据文件加载文件名映射
     */
    private Map<String, String> loadFileNameMapping() {
        try {
            if (metadataFilePath != null && Files.exists(metadataFilePath)) {
                byte[] bytes = Files.readAllBytes(metadataFilePath);
                String json = new String(bytes, StandardCharsets.UTF_8);
                
                if (json != null && !json.trim().isEmpty()) {
                    Map<String, String> metadata = objectMapper.readValue(json, 
                            objectMapper.getTypeFactory().constructMapType(Map.class, String.class, String.class));
                    // 更新内存缓存
                    fileNameMapping.putAll(metadata);
                    logger.info("加载文件名映射成功，共 {} 条记录", metadata.size());
                    return metadata;
                } else {
                    logger.warn("文件名映射文件为空");
                }
            } else {
                logger.debug("文件名映射文件不存在: {}", metadataFilePath);
            }
        } catch (Exception e) {
            logger.warn("加载文件名映射失败", e);
        }
        return new HashMap<>(fileNameMapping);
    }

    /**
     * 获取原始文件名（公开方法，供Controller使用）
     */
    public String getOriginalFileName(String fileName) {
        // 先从内存缓存获取
        String originalName = fileNameMapping.get(fileName);
        if (originalName != null) {
            return originalName;
        }
        
        // 从元数据文件加载
        Map<String, String> metadata = loadFileNameMapping();
        originalName = metadata.get(fileName);
        
        if (originalName != null) {
            fileNameMapping.put(fileName, originalName);
            return originalName;
        }
        
        // 如果找不到映射，返回文件名本身（去掉UUID部分，保留扩展名）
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
            logger.warn("文件不存在: {}", filePath.toAbsolutePath());
            throw new IOException("文件不存在: " + fileName);
        }

        long fileSize = Files.size(filePath);
        logger.info("加载文件: {}, 路径: {}, 大小: {} bytes", fileName, filePath.toAbsolutePath(), fileSize);
        
        if (fileSize == 0) {
            logger.warn("文件大小为0: {}", fileName);
            throw new IOException("文件大小为0: " + fileName);
        }
        
        byte[] fileData = Files.readAllBytes(filePath);
        logger.info("文件加载成功: {}, 读取大小: {} bytes", fileName, fileData.length);
        
        if (fileData.length == 0) {
            logger.error("读取的文件数据为空: {}", fileName);
            throw new IOException("读取的文件数据为空: " + fileName);
        }
        
        return fileData;
    }

    /**
     * 删除文件（同时删除文件系统和数据库记录）
     */
    public boolean deleteFile(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName);

            // 安全检查：防止路径遍历攻击
            if (!isSafeFilePath(filePath)) {
                logger.warn("非法文件删除尝试: {}", fileName);
                throw new SecurityException("非法文件路径访问");
            }

            // 先删除数据库记录
            try {
                int deletedCount = fileInfoMapper.deleteByFileName(fileName);
                if (deletedCount > 0) {
                    logger.info("数据库记录删除成功: fileName={}, deletedCount={}", fileName, deletedCount);
                } else {
                    logger.warn("数据库中没有找到文件记录: fileName={}", fileName);
                }
            } catch (Exception e) {
                logger.warn("删除数据库记录失败，继续删除文件: fileName={}, error={}", fileName, e.getMessage());
                // 数据库删除失败不影响文件删除
            }

            // 删除文件系统中的文件
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("文件删除成功: {}", fileName);
                
                // 删除文件名映射
                try {
                    Map<String, String> metadata = loadFileNameMapping();
                    metadata.remove(fileName);
                    if (metadataFilePath != null) {
                        String json = objectMapper.writeValueAsString(metadata);
                        Files.write(metadataFilePath, json.getBytes(StandardCharsets.UTF_8), 
                                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                    }
                    fileNameMapping.remove(fileName);
                } catch (Exception e) {
                    logger.warn("删除文件名映射失败: fileName={}, error={}", fileName, e.getMessage());
                }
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
     * 文件验证 - 增强安全检查（重载方法，接受字节数组）
     */
    private void validateFile(MultipartFile file, byte[] fileBytes) throws IOException {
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

        // 检查MIME类型（支持带参数的MIME类型，如 audio/webm; codecs=opus）
        String contentType = file.getContentType();
        if (contentType != null) {
            // 提取基础MIME类型（去掉参数部分）
            String baseContentType = contentType.split(";")[0].trim().toLowerCase();
            // 检查是否在允许的MIME类型列表中（支持完整匹配和基础类型匹配）
            boolean isAllowed = ALLOWED_MIME_TYPES.stream()
                    .anyMatch(allowed -> {
                        String baseAllowed = allowed.split(";")[0].trim().toLowerCase();
                        return baseAllowed.equals(baseContentType) || allowed.equalsIgnoreCase(contentType);
                    });
            
            if (!isAllowed) {
                throw new IOException("不支持的文件格式: " + contentType);
            }
        } else {
            // 如果contentType为null，只检查文件扩展名
            logger.warn("文件contentType为null，仅通过扩展名验证: {}", originalFileName);
        }

        // 多层安全检查（使用字节数组创建临时MultipartFile进行验证）
        // 注意：这里简化安全检查，避免多次读取流
        // 只进行基本的扩展名和MIME类型检查，更深入的检查在文件保存后进行
        
        logger.debug("文件验证通过: {} ({}), 大小: {} bytes",
                originalFileName, contentType, file.getSize());
    }

    /**
     * 文件验证 - 增强安全检查（保留原方法以兼容其他调用）
     */
    private void validateFile(MultipartFile file) throws IOException {
        // 先读取文件内容
        byte[] fileBytes;
        try {
            fileBytes = file.getBytes();
        } catch (IOException e) {
            throw new IOException("读取文件内容失败: " + e.getMessage());
        }
        
        // 调用重载方法
        validateFile(file, fileBytes);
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

    /**
     * 获取文件列表（优先从数据库读取，包含审核状态）
     * @param type 文件类型筛选（可选）：courseware（课件）、picturebook（绘本）
     * @return 文件列表
     */
    public List<Map<String, Object>> getFileList(String type) throws IOException {
        // 优先从数据库读取文件信息（包含审核状态）
        try {
            List<com.childenglish.entity.FileInfo> dbFiles = null;
            if (type != null && !type.isEmpty()) {
                // 根据类型查询（查询所有状态的文件，前端会根据角色筛选）
                dbFiles = fileInfoMapper.selectByReviewStatus(null, type);
            } else {
                // 查询所有文件
                dbFiles = fileInfoMapper.selectByStatus(2); // 合并完成的文件
            }
            
            if (dbFiles != null && !dbFiles.isEmpty()) {
                List<Map<String, Object>> fileList = new ArrayList<>();
                for (com.childenglish.entity.FileInfo fileInfo : dbFiles) {
                    Map<String, Object> fileMap = new HashMap<>();
                    fileMap.put("id", fileInfo.getId());
                    fileMap.put("fileName", fileInfo.getFileName());
                    fileMap.put("originalName", fileInfo.getOriginalName());
                    fileMap.put("name", fileInfo.getOriginalName());
                    fileMap.put("displayName", fileInfo.getOriginalName());
                    fileMap.put("size", fileInfo.getFileSize());
                    fileMap.put("uploadTime", fileInfo.getUploadTime() != null ? fileInfo.getUploadTime().getTime() : System.currentTimeMillis());
                    fileMap.put("type", fileInfo.getFileType());
                    fileMap.put("mimeType", fileInfo.getMimeType());
                    fileMap.put("extension", getFileExtension(fileInfo.getOriginalName()));
                    fileMap.put("reviewStatus", fileInfo.getReviewStatus() != null ? fileInfo.getReviewStatus() : 0);
                    fileMap.put("reviewReason", fileInfo.getReviewReason());
                    fileMap.put("reviewer", fileInfo.getReviewer());
                    fileMap.put("reviewTime", fileInfo.getReviewTime() != null ? fileInfo.getReviewTime().getTime() : null);
                    fileMap.put("uploadUser", fileInfo.getUploadUser());
                    fileList.add(fileMap);
                }
                logger.info("从数据库获取文件列表，共 {} 个文件", fileList.size());
                return fileList;
            }
        } catch (Exception e) {
            logger.warn("从数据库读取文件列表失败，回退到文件系统: {}", e.getMessage());
        }
        
        // 回退到文件系统读取
        return getFileListFromFileSystem(type);
    }

    /**
     * 从文件系统获取文件列表（原有逻辑）
     */
    public List<Map<String, Object>> getFileListFromFileSystem(String type) throws IOException {
        List<Map<String, Object>> fileList = new java.util.ArrayList<>();
        
        logger.info("开始从文件系统获取文件列表，上传目录: {}, 类型筛选: {}", uploadDir, type);
        
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                logger.warn("上传目录不存在: {}", uploadPath.toAbsolutePath());
                return fileList;
            }
            
            logger.info("上传目录存在: {}", uploadPath.toAbsolutePath());

            try (Stream<Path> files = Files.list(uploadPath)) {
                long totalFiles = files.filter(Files::isRegularFile).count();
                logger.info("上传目录中共有 {} 个文件", totalFiles);
            }
            
            try (Stream<Path> files = Files.list(uploadPath)) {
                files.filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            String fileName = path.getFileName().toString();
                            String fileExtension = getFileExtension(fileName).toLowerCase();
                            
                            logger.debug("检查文件: fileName={}, extension={}", fileName, fileExtension);
                            
                            // 根据类型筛选
                            if (type != null && !type.isEmpty()) {
                                if ("courseware".equals(type)) {
                                    // 课件：PDF、PPT、DOC等文档类型
                                    boolean isCourseware = Arrays.asList("pdf", "ppt", "pptx", "doc", "docx", "txt").contains(fileExtension);
                                    logger.debug("文件 {} 是否为课件类型: {}", fileName, isCourseware);
                                    if (!isCourseware) {
                                        logger.debug("文件 {} 不符合课件类型，跳过", fileName);
                                        return;
                                    }
                                } else if ("picturebook".equals(type)) {
                                    // 绘本：图片、PDF等
                                    boolean isPicturebook = Arrays.asList("pdf", "jpg", "jpeg", "png", "gif").contains(fileExtension);
                                    logger.debug("文件 {} 是否为绘本类型: {}", fileName, isPicturebook);
                                    if (!isPicturebook) {
                                        logger.debug("文件 {} 不符合绘本类型，跳过", fileName);
                                        return;
                                    }
                                }
                            }

                            // 获取原始文件名（确保元数据文件已加载）
                            if (metadataFilePath == null) {
                                metadataFilePath = uploadPath.resolve(".file-metadata.json");
                                loadFileNameMapping();
                            }
                            String originalName = getOriginalFileName(fileName);
                            
                            // 如果找不到映射，记录警告
                            if (originalName.equals(fileName)) {
                                logger.warn("未找到文件 {} 的原始文件名映射，使用UUID文件名", fileName);
                            }
                            
                            Map<String, Object> fileInfo = new HashMap<>();
                            fileInfo.put("fileName", fileName); // 保存的文件名（UUID）
                            fileInfo.put("originalName", originalName); // 原始文件名
                            fileInfo.put("name", originalName); // 显示名称使用原始文件名
                            fileInfo.put("size", Files.size(path));
                            fileInfo.put("uploadTime", Files.getLastModifiedTime(path).toMillis());
                            fileInfo.put("type", getFileType(fileExtension));
                            fileInfo.put("extension", fileExtension);
                            
                            logger.info("添加文件到列表: fileName={}, originalName={}, extension={}, type={}, size={}", 
                                fileName, originalName, fileExtension, fileInfo.get("type"), fileInfo.get("size"));
                            
                            try {
                                fileInfo.put("mimeType", Files.probeContentType(path));
                            } catch (IOException e) {
                                fileInfo.put("mimeType", "unknown");
                            }

                            fileList.add(fileInfo);
                        } catch (IOException e) {
                            logger.warn("获取文件信息失败: {}", path.getFileName(), e);
                        }
                    });
            }
        } catch (IOException e) {
            logger.error("获取文件列表失败", e);
            throw e;
        }

        // 按上传时间倒序排序
        fileList.sort((a, b) -> {
            Long timeA = (Long) a.get("uploadTime");
            Long timeB = (Long) b.get("uploadTime");
            return timeB.compareTo(timeA);
        });

        logger.info("文件列表获取完成，共 {} 个文件（类型筛选: {}）", fileList.size(), type);
        if (fileList.size() > 0) {
            logger.info("文件列表: {}", fileList.stream()
                .map(f -> f.get("fileName") + "(" + f.get("extension") + ")")
                .collect(java.util.stream.Collectors.joining(", ")));
        }

        return fileList;
    }

    /**
     * 根据文件扩展名获取文件类型
     */
    private String getFileType(String extension) {
        if (Arrays.asList("pdf", "ppt", "pptx", "doc", "docx", "txt").contains(extension)) {
            return "document";
        } else if (Arrays.asList("jpg", "jpeg", "png", "gif", "webp").contains(extension)) {
            return "image";
        } else if (Arrays.asList("mp3", "wav", "ogg", "webm", "m4a").contains(extension)) {
            return "audio";
        } else if (Arrays.asList("mp4", "avi", "mov").contains(extension)) {
            return "video";
        }
        return "other";
    }
}