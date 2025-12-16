package com.childenglish.service;

import com.childenglish.storage.StoredObjectStat;
import com.childenglish.storage.StorageService;
import com.childenglish.storage.StorageType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FileChunkService {

    private static final Logger logger = LoggerFactory.getLogger(FileChunkService.class);

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.chunk-dir:chunks}")
    private String chunkDir;

    @Value("${file.max-chunk-size:10485760}") // 10MB
    private long maxChunkSize;

    @Value("${file.max-file-size:1073741824}") // 1GB
    private long maxFileSize;

    @Autowired
    @org.springframework.context.annotation.Lazy
    private FileStorageService fileStorageService;

    @Autowired
    private StorageService storageService;

    @Autowired
    private com.childenglish.mapper.FileInfoMapper fileInfoMapper;

    // 存储上传进度
    private final Map<String, Set<Integer>> uploadProgress = new ConcurrentHashMap<>();

    /**
     * 检查分片状态
     */
    public Map<String, Object> checkChunkStatus(String fileMd5, String fileName,
                                                Long fileSize, Integer chunkSize, Integer totalChunks) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 验证文件大小
            if (fileSize > maxFileSize) {
                throw new IOException("文件大小超过限制: " + (maxFileSize / 1024 / 1024) + "MB");
            }

            // 检查文件是否真实存在（同时检查数据库和文件系统）
            // 只有当数据库有记录 AND 文件系统也存在文件时，才认为文件已存在
            String finalFileName = getFinalFileName(fileMd5, fileName);
            Path finalFilePath = Paths.get(uploadDir, finalFileName);
            com.childenglish.entity.FileInfo existingFile = fileInfoMapper.selectByFileMd5(fileMd5);
            StorageType storageType = storageService.getType();
            boolean fileExistsInFs;
            if (storageType == StorageType.LOCAL) {
                fileExistsInFs = Files.exists(finalFilePath);
            } else {
                fileExistsInFs = storageService.exists(finalFileName);
            }

            if (existingFile != null && fileExistsInFs) {
                // 数据库有记录且文件系统也存在，说明文件真实存在
                // 检查文件类型是否匹配，如果不匹配则更新
                String expectedFileType = getFileTypeFromName(fileName);
                String currentFileType = existingFile.getFileType();

                if (currentFileType == null || currentFileType.isEmpty() ||
                        ("other".equals(currentFileType) && !"other".equals(expectedFileType))) {
                    // 如果当前类型是 null、空字符串或 'other'，而期望类型不是 'other'，则更新
                    try {
                        // 使用 updateFileTypeAndReviewStatus 更新文件类型，保持原有的 reviewStatus
                        Integer reviewStatus = existingFile.getReviewStatus() != null ?

                                existingFile.getReviewStatus() : 0;
                        fileInfoMapper.updateFileTypeAndReviewStatus(
                                existingFile.getFileName(), expectedFileType, reviewStatus);
                        // 更新内存中的对象，以便后续使用
                        existingFile.setFileType(expectedFileType);
                        logger.info("更新文件类型: MD5={}, fileName={}, 从 {} 更新为 {}", fileMd5, existingFile.getFileName(), currentFileType, expectedFileType);
                    } catch (Exception e) {
                        logger.warn("更新文件类型失败: MD5={}, error={}", fileMd5, e.getMessage());
                        // 更新失败不影响返回结果
                    }
                }

                logger.info("检测到重复文件（数据库和文件系统都存在），MD5: {}, 原始文件名: {}, 数据库文件名: {}, 文件类型: {}", fileMd5, fileName, existingFile.getOriginalName(), existingFile.getFileType());
                result.put("status", "completed");
                result.put("fileName", existingFile.getFileName());
                result.put("originalName", existingFile.getOriginalName());
                result.put("message", "文件已存在，不能重复上传。已存在的文件: " + existingFile.getOriginalName());
                result.put("duplicate", true);
                return result;
            } else if (existingFile != null && !fileExistsInFs) {
                // 数据库有记录但文件系统不存在，说明文件可能被删除了，允许重新上传
                // 清理数据库中的无效记录
                logger.info("检测到数据库中有记录但文件系统不存在，清理无效记录: MD5={}, 原始文件名={}, 数据库ID={}", fileMd5, existingFile.getOriginalName(), existingFile.getId());
                try {
                    fileInfoMapper.deleteByFileMd5(fileMd5);
                    logger.info("已清理数据库中的无效记录: fileMd5={}", fileMd5);
                } catch (Exception e) {
                    logger.warn("清理数据库无效记录失败: fileMd5={}, error={}", fileMd5, e.getMessage());
                    // 清理失败不影响继续上传
                }
                // 继续上传流程，不返回
            } else if (existingFile == null && fileExistsInFs) {
                // 数据库没有记录但文件系统存在，可能是之前的删除操作没有完全清理
                // 删除文件系统中的文件，然后继续上传
                logger.warn("文件系统中存在文件但数据库无记录，删除文件系统中的文件: {}, MD5: {}", finalFileName, fileMd5);
                try {
                    if (storageType == StorageType.LOCAL) {
                        Files.deleteIfExists(finalFilePath);
                    } else {
                        storageService.delete(finalFileName);
                    }
                    logger.info("已删除文件系统中已存在的文件: {}", finalFileName);
                } catch (IOException deleteEx) {
                    logger.warn("删除已存在文件失败: {}", finalFilePath, deleteEx);
                    // 删除失败不影响继续上传，但记录警告
                }
                // 继续上传流程，不返回
            }
            // else: 数据库和文件系统都不存在，正常上传流程

            // 检查已上传的分片
            Set<Integer> uploadedChunks = getUploadedChunks(fileMd5);
            result.put("status", "uploading");
            result.put("uploadedChunks", new ArrayList<>(uploadedChunks));
            result.put("totalChunks", totalChunks);
            result.put("fileMd5", fileMd5);
            result.put("finalFileName", finalFileName);

            logger.info("分片状态检查: fileMd5={}, uploaded={}/{}",
                    fileMd5, uploadedChunks.size(), totalChunks);

        } catch (IOException e) {
            logger.error("检查分片状态IO异常: fileMd5={}", fileMd5, e);
            throw new RuntimeException("检查分片状态失败: " + e.getMessage(), e);
        } catch (org.springframework.dao.DataAccessException e) {
            logger.error("检查分片状态数据库异常: fileMd5={}", fileMd5, e);
            throw new RuntimeException("检查分片状态失败: 数据库操作异常", e);
        } catch (Exception e) {
            logger.error("检查分片状态失败: fileMd5={}", fileMd5, e);
            throw new RuntimeException("检查分片状态失败: " + e.getMessage(), e);
        }

        return result;
    }

    /**
     * 上传分片
     */
    public Map<String, Object> uploadChunk(String fileMd5, String fileName, Integer chunkNumber,
                                           Integer totalChunks, Long chunkSize, Long fileSize,
                                           MultipartFile chunk) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 验证分片大小
            if (chunk.getSize() > maxChunkSize) {
                throw new IOException("分片大小超过限制: " + (maxChunkSize / 1024 / 1024) + "MB");
            }

            // 创建分片目录
            Path chunkDirPath = Paths.get(chunkDir, fileMd5);
            if (!Files.exists(chunkDirPath)) {
                Files.createDirectories(chunkDirPath);
            }

            // 保存分片文件
            String chunkFileName = chunkNumber + ".chunk";
            Path chunkFilePath = chunkDirPath.resolve(chunkFileName);
            Files.copy(chunk.getInputStream(), chunkFilePath, StandardCopyOption.REPLACE_EXISTING);

            // 更新上传进度
            uploadProgress.computeIfAbsent(fileMd5, k -> ConcurrentHashMap.newKeySet())
                    .add(chunkNumber);

            result.put("chunkNumber", chunkNumber);
            result.put("status", "success");
            result.put("message", "分片上传成功");

            logger.info("分片上传成功: fileMd5={}, fileName={}, chunk={}/{}, chunkSize={} bytes",
                    fileMd5, fileName, chunkNumber, totalChunks, chunk.getSize());

        } catch (IOException e) {
            logger.error("分片上传IO异常: fileMd5={}, chunk={}", fileMd5, chunkNumber, e);
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.contains("No space left")) {
                throw new RuntimeException("存储空间不足，请联系管理员", e);
            }
            throw new RuntimeException("分片上传失败: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("分片上传失败: fileMd5={}, chunk={}", fileMd5, chunkNumber, e);
            throw new RuntimeException("分片上传失败: " + e.getMessage(), e);
        }

        return result;
    }

    /**
     * 合并分片
     */
    public Map<String, Object> mergeChunks(String fileMd5, String fileName, Integer totalChunks, String uploadUser, String fileType) {
        Map<String, Object> result = new HashMap<>();

        String finalFileName = null;
        Path finalFilePath = null;
        StorageType storageType = StorageType.LOCAL;

        try {
            finalFileName = getFinalFileName(fileMd5, fileName);
            finalFilePath = Paths.get(uploadDir, finalFileName);
            storageType = storageService.getType();

            com.childenglish.entity.FileInfo existingFile = fileInfoMapper.selectByFileMd5(fileMd5);
            boolean fileExistsInStorage;
            if (storageType == StorageType.LOCAL) {
                fileExistsInStorage = Files.exists(finalFilePath);
            } else {
                fileExistsInStorage = storageService.exists(finalFileName);
            }

            if (existingFile != null && fileExistsInStorage) {
                throw new IOException("文件已存在，不能重复上传。已存在的文件: " + existingFile.getOriginalName());
            }
            if (existingFile != null && !fileExistsInStorage) {
                try {
                    fileInfoMapper.deleteByFileMd5(fileMd5);
                } catch (Exception ignored) {
                }
            }
            if (existingFile == null && fileExistsInStorage) {
                try {
                    if (storageType == StorageType.LOCAL) {
                        Files.deleteIfExists(finalFilePath);
                    } else if (finalFileName != null) {
                        storageService.delete(finalFileName);
                    }
                } catch (Exception ignored) {
                }
            }

            Path chunkDirPath = Paths.get(chunkDir, fileMd5);
            if (!Files.exists(chunkDirPath)) {
                throw new IOException("分片目录不存在: " + fileMd5);
            }

            Set<Integer> uploadedChunks = getUploadedChunks(fileMd5);
            if (uploadedChunks.size() != totalChunks) {
                throw new IOException("分片不完整: " + uploadedChunks.size() + "/" + totalChunks);
            }

            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            try (RandomAccessFile outputFile = new RandomAccessFile(finalFilePath.toFile(), "rw")) {
                for (int i = 1; i <= totalChunks; i++) {
                    Path chunkFilePath = chunkDirPath.resolve(i + ".chunk");
                    if (!Files.exists(chunkFilePath)) {
                        throw new IOException("分片文件不存在: " + chunkFilePath);
                    }
                    byte[] chunkData = Files.readAllBytes(chunkFilePath);
                    outputFile.write(chunkData);
                }
            }

            long fileSize = Files.size(finalFilePath);

            if (storageType != StorageType.LOCAL) {
                String mimeType = null;
                try {
                    mimeType = Files.probeContentType(finalFilePath);
                } catch (Exception ignored) {
                }
                try (InputStream in = Files.newInputStream(finalFilePath)) {
                    storageService.put(finalFileName, in, fileSize, mimeType);
                }
                try {
                    Files.deleteIfExists(finalFilePath);
                } catch (Exception ignored) {
                }
            }

            cleanupChunkDir(chunkDirPath);
            uploadProgress.remove(fileMd5);

            try {
                fileStorageService.saveFileNameMapping(finalFileName, fileName);
            } catch (Exception ignored) {
            }

            String determinedFileType = fileType != null ? fileType : getFileTypeFromName(fileName);

            com.childenglish.entity.FileInfo fileInfo = new com.childenglish.entity.FileInfo();
            fileInfo.setFileMd5(fileMd5);
            fileInfo.setFileName(finalFileName);
            fileInfo.setOriginalName(fileName);
            fileInfo.setFilePath(storageService.toPath(finalFileName));
            fileInfo.setFileSize(fileSize);
            fileInfo.setFileType(determinedFileType);
            fileInfo.setChunked(1);
            fileInfo.setTotalChunks(totalChunks);
            if (totalChunks != null && totalChunks > 0) {
                fileInfo.setChunkSize(fileSize / totalChunks);
            } else {
                fileInfo.setChunkSize(fileSize);
            }
            fileInfo.setStatus(2);
            fileInfo.setUploadUser(uploadUser);
            fileInfo.setReviewStatus(0);
            fileInfo.setUploadTime(new java.util.Date());
            fileInfo.setCompleteTime(new java.util.Date());

            try {
                String mimeType = null;
                if (storageType == StorageType.LOCAL) {
                    mimeType = Files.probeContentType(finalFilePath);
                }
                fileInfo.setMimeType(mimeType != null ? mimeType : "application/octet-stream");
            } catch (Exception e) {
                fileInfo.setMimeType("application/octet-stream");
            }

            try {
                fileInfoMapper.insert(fileInfo);
            } catch (Exception ignored) {
            }

            result.put("fileName", finalFileName);
            result.put("fileSize", fileSize);
            result.put("status", "success");
            result.put("message", "文件合并成功");

            return result;

        } catch (Exception e) {
            if (finalFilePath != null) {
                try {
                    if (storageType == StorageType.LOCAL) {
                        Files.deleteIfExists(finalFilePath);
                    } else if (finalFileName != null) {
                        storageService.delete(finalFileName);
                    }
                } catch (Exception ignored) {
                }
            }
            throw new RuntimeException("文件合并失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据文件名获取文件类型
     */
    private String getFileTypeFromName(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();

        if (Arrays.asList("pdf", "ppt", "pptx", "doc", "docx", "txt").contains(extension)) {
            return "courseware";
        } else if (Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp").contains(extension)) {
            return "picturebook";
        } else if (Arrays.asList("mp3", "wav", "ogg", "flac", "aac", "m4a", "wma", "mp4").contains(extension)) {
            return "audio";
        }

        return "other";
    }

    /**
     * 支持断点续传的下载
     */
    public ResponseEntity<Resource> downloadWithRange(String fileName, String rangeHeader) {
        try {
            StoredObjectStat stat = storageService.stat(fileName);
            long fileSize = stat.getSize();
            long rangeStart = 0;
            long rangeEnd = fileSize - 1;

            // 解析Range头
            if (rangeHeader != null) {
                String[] ranges = rangeHeader.substring("bytes=".length()).split("-");
                rangeStart = Long.parseLong(ranges[0]);
                if (ranges.length > 1) {
                    if (ranges[1] != null && !ranges[1].trim().isEmpty()) {
                        rangeEnd = Long.parseLong(ranges[1]);
                    }
                }
            }

            long safeStart = Math.max(0, rangeStart);
            long safeEnd = Math.min(rangeEnd, fileSize - 1);
            if (safeEnd < safeStart) {
                return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE).build();
            }

            byte[] fileData = storageService.getRange(fileName, safeStart, safeEnd);

            logger.info("读取文件片段: fileName={}, range={}-{}, 读取大小={}",
                    fileName, safeStart, safeEnd, fileData != null ? fileData.length : 0);

            if (fileData == null || fileData.length == 0) {
                logger.error("读取的文件片段为空: fileName={}, range={}-{}", fileName, safeStart, safeEnd);
                throw new IOException("读取的文件片段为空");
            }

            ByteArrayResource resource = new ByteArrayResource(fileData);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
            headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");
            headers.add(HttpHeaders.CONTENT_RANGE, "bytes " + safeStart + "-" + safeEnd + "/" + fileSize);
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileData.length));

            HttpStatus status = HttpStatus.PARTIAL_CONTENT;
            if (safeStart == 0 && safeEnd == fileSize - 1) {
                status = HttpStatus.OK;
            }

            return ResponseEntity.status(status)
                    .headers(headers)
                    .body(resource);

        } catch (FileNotFoundException e) {
            logger.warn("断点续传下载失败: 文件不存在, fileName={}", fileName);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IOException e) {
            logger.error("断点续传下载IO异常: fileName={}", fileName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (NumberFormatException e) {
            logger.error("断点续传下载失败: Range头格式错误, fileName={}, rangeHeader={}", fileName, rangeHeader, e);
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE).build();
        } catch (Exception e) {
            logger.error("断点续传下载失败: fileName={}", fileName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 获取下载信息
     */
    public Map<String, Object> getDownloadInfo(String fileName) {
        Map<String, Object> info = new HashMap<>();

        try {
            StoredObjectStat stat = storageService.stat(fileName);
            info.put("fileName", fileName);
            info.put("fileSize", stat.getSize());
            info.put("lastModified", stat.getLastModified() != null ? stat.getLastModified().toEpochMilli() : null);
            info.put("supportRange", true);
            info.put("contentType", stat.getContentType());

        } catch (Exception e) {
            logger.error("获取下载信息失败: fileName={}", fileName, e);
            throw new RuntimeException("获取下载信息失败: " + e.getMessage());
        }

        return info;
    }

    /**
     * 清理临时分片文件
     */
    public boolean cleanupChunks(String fileMd5) {
        try {
            Path chunkDirPath = Paths.get(chunkDir, fileMd5);
            if (Files.exists(chunkDirPath)) {
                cleanupChunkDir(chunkDirPath);
                uploadProgress.remove(fileMd5);
                logger.info("清理临时分片文件: fileMd5={}", fileMd5);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("清理临时分片文件失败: fileMd5={}", fileMd5, e);
            return false;
        }
    }

    /**
     * 获取已上传的分片列表
     */
    private Set<Integer> getUploadedChunks(String fileMd5) {
        Set<Integer> uploadedChunks = new TreeSet<>();

        try {
            Path chunkDirPath = Paths.get(chunkDir, fileMd5);
            if (Files.exists(chunkDirPath)) {
                Files.list(chunkDirPath)
                        .filter(path -> path.toString().endsWith(".chunk"))
                        .forEach(path -> {
                            try {
                                String fileName = path.getFileName().toString();
                                int chunkNumber = Integer.parseInt(fileName.substring(0, fileName.indexOf('.')));
                                uploadedChunks.add(chunkNumber);
                            } catch (NumberFormatException e) {
                                logger.warn("无效的分片文件名: {}", path.getFileName());
                            }
                        });
            }
        } catch (IOException e) {
            logger.error("获取已上传分片列表失败: fileMd5={}", fileMd5, e);
        }

        return uploadedChunks;
    }

    /**
     * 清理分片目录
     */
    private void cleanupChunkDir(Path chunkDirPath) throws IOException {
        if (Files.exists(chunkDirPath)) {
            Files.walk(chunkDirPath)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }

    /**
     * 生成最终文件名
     */
    private String getFinalFileName(String fileMd5, String originalFileName) {
        String extension = "";
        if (originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return fileMd5 + extension;
    }
}