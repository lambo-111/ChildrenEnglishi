package com.childenglish.service;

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
import java.io.IOException;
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
    private FileStorageService fileStorageService;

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

            // 检查是否已存在完整文件
            String finalFileName = getFinalFileName(fileMd5, fileName);
            Path finalFilePath = Paths.get(uploadDir, finalFileName);
            if (Files.exists(finalFilePath)) {
                result.put("status", "completed");
                result.put("fileName", finalFileName);
                result.put("message", "文件已存在，无需重复上传");
                return result;
            }

            // 检查已上传的分片
            Set<Integer> uploadedChunks = getUploadedChunks(fileMd5);
            result.put("status", "uploading");
            result.put("uploadedChunks", new ArrayList<>(uploadedChunks));
            result.put("totalChunks", totalChunks);
            result.put("fileMd5", fileMd5);
            result.put("finalFileName", finalFileName);

            logger.info("分片状态检查: fileMd5={}, uploaded={}/{}",
                    fileMd5, uploadedChunks.size(), totalChunks);

        } catch (Exception e) {
            logger.error("检查分片状态失败: fileMd5={}", fileMd5, e);
            throw new RuntimeException("检查分片状态失败: " + e.getMessage());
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

        } catch (Exception e) {
            logger.error("分片上传失败: fileMd5={}, chunk={}", fileMd5, chunkNumber, e);
            throw new RuntimeException("分片上传失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 合并分片
     */
    public Map<String, Object> mergeChunks(String fileMd5, String fileName, Integer totalChunks, String uploadUser, String fileType) {
        Map<String, Object> result = new HashMap<>();

        try {
            Path chunkDirPath = Paths.get(chunkDir, fileMd5);
            if (!Files.exists(chunkDirPath)) {
                throw new IOException("分片目录不存在: " + fileMd5);
            }

            // 检查所有分片是否已上传
            Set<Integer> uploadedChunks = getUploadedChunks(fileMd5);
            if (uploadedChunks.size() != totalChunks) {
                throw new IOException("分片不完整: " + uploadedChunks.size() + "/" + totalChunks);
            }

            // 创建最终文件
            String finalFileName = getFinalFileName(fileMd5, fileName);
            Path finalFilePath = Paths.get(uploadDir, finalFileName);

            try (RandomAccessFile outputFile = new RandomAccessFile(finalFilePath.toFile(), "rw")) {
                // 按顺序合并分片
                for (int i = 1; i <= totalChunks; i++) {
                    Path chunkFilePath = chunkDirPath.resolve(i + ".chunk");
                    if (!Files.exists(chunkFilePath)) {
                        throw new IOException("分片文件不存在: " + chunkFilePath);
                    }

                    byte[] chunkData = Files.readAllBytes(chunkFilePath);
                    outputFile.write(chunkData);

                    logger.debug("合并分片: {}/{}", i, totalChunks);
                }
            }

            // 清理临时分片文件
            cleanupChunkDir(chunkDirPath);

            // 移除上传进度
            uploadProgress.remove(fileMd5);

            long fileSize = Files.size(finalFilePath);
            
            // 保存文件信息到数据库，设置审核状态为待审核(0)
            try {
                com.childenglish.entity.FileInfo fileInfo = new com.childenglish.entity.FileInfo();
                fileInfo.setFileMd5(fileMd5);
                fileInfo.setFileName(finalFileName);
                fileInfo.setOriginalName(fileName);
                fileInfo.setFilePath(finalFilePath.toString());
                fileInfo.setFileSize(fileSize);
                fileInfo.setFileType(fileType != null ? fileType : getFileTypeFromName(fileName));
                fileInfo.setChunked(1);
                fileInfo.setTotalChunks(totalChunks);
                fileInfo.setStatus(2); // 合并完成
                fileInfo.setUploadUser(uploadUser);
                fileInfo.setReviewStatus(0); // 待审核
                fileInfo.setUploadTime(new java.util.Date());
                fileInfo.setCompleteTime(new java.util.Date());
                
                // 尝试获取MIME类型
                try {
                    String mimeType = Files.probeContentType(finalFilePath);
                    fileInfo.setMimeType(mimeType != null ? mimeType : "application/octet-stream");
                } catch (Exception e) {
                    fileInfo.setMimeType("application/octet-stream");
                }
                
                fileInfoMapper.insert(fileInfo);
                logger.info("文件信息已保存到数据库: fileName={}, fileType={}, reviewStatus=0(待审核), uploadUser={}", 
                    finalFileName, fileInfo.getFileType(), fileInfo.getUploadUser());
                System.out.println("=== 文件信息保存成功 ===");
                System.out.println("fileName: " + finalFileName);
                System.out.println("fileType: " + fileInfo.getFileType());
                System.out.println("reviewStatus: " + fileInfo.getReviewStatus());
                System.out.println("uploadUser: " + fileInfo.getUploadUser());
            } catch (Exception e) {
                logger.error("保存文件信息到数据库失败，但不影响文件合并: {}", e.getMessage(), e);
                System.err.println("保存文件信息到数据库失败: " + e.getMessage());
                e.printStackTrace();
            }

            result.put("fileName", finalFileName);
            result.put("fileSize", fileSize);
            result.put("status", "success");
            result.put("message", "文件合并成功");

            logger.info("文件合并成功: fileMd5={}, originalFileName={}, finalFileName={}, filePath={}, fileSize={} bytes", 
                fileMd5, fileName, finalFileName, finalFilePath.toAbsolutePath(), fileSize);

        } catch (Exception e) {
            logger.error("文件合并失败: fileMd5={}", fileMd5, e);
            throw new RuntimeException("文件合并失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据文件名获取文件类型
     */
    private String getFileTypeFromName(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        if (Arrays.asList("pdf", "ppt", "pptx", "doc", "docx", "txt").contains(extension)) {
            return "courseware";
        } else if (Arrays.asList("jpg", "jpeg", "png", "gif", "pdf").contains(extension)) {
            return "picturebook";
        }
        return "other";
    }

    /**
     * 支持断点续传的下载
     */
    public ResponseEntity<Resource> downloadWithRange(String fileName, String rangeHeader) {
        try {
            Path filePath = Paths.get(uploadDir, fileName);
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            long fileSize = Files.size(filePath);
            long rangeStart = 0;
            long rangeEnd = fileSize - 1;

            // 解析Range头
            if (rangeHeader != null) {
                String[] ranges = rangeHeader.substring("bytes=".length()).split("-");
                rangeStart = Long.parseLong(ranges[0]);
                if (ranges.length > 1) {
                    rangeEnd = Long.parseLong(ranges[1]);
                }
            }

            long contentLength = rangeEnd - rangeStart + 1;

            // 读取文件片段
            byte[] fileData;
            try (RandomAccessFile file = new RandomAccessFile(filePath.toFile(), "r")) {
                file.seek(rangeStart);
                fileData = new byte[(int) contentLength];
                int bytesRead = file.read(fileData);
                
                logger.info("读取文件片段: fileName={}, range={}-{}, 期望大小={}, 实际读取={}", 
                        fileName, rangeStart, rangeEnd, contentLength, bytesRead);
                
                if (bytesRead < contentLength) {
                    // 如果读取的字节数少于期望值，调整数组大小
                    byte[] actualData = new byte[bytesRead];
                    System.arraycopy(fileData, 0, actualData, 0, bytesRead);
                    fileData = actualData;
                    logger.warn("文件片段读取不完整: fileName={}, 期望={}, 实际={}", 
                            fileName, contentLength, bytesRead);
                }
                
                if (fileData.length == 0) {
                    logger.error("读取的文件片段为空: fileName={}, range={}-{}", fileName, rangeStart, rangeEnd);
                    throw new IOException("读取的文件片段为空");
                }
            }

            ByteArrayResource resource = new ByteArrayResource(fileData);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
            headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");
            headers.add(HttpHeaders.CONTENT_RANGE, "bytes " + rangeStart + "-" + rangeEnd + "/" + fileSize);
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength));

            HttpStatus status = HttpStatus.PARTIAL_CONTENT;
            if (rangeStart == 0 && rangeEnd == fileSize - 1) {
                status = HttpStatus.OK;
            }

            return ResponseEntity.status(status)
                    .headers(headers)
                    .body(resource);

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
            Path filePath = Paths.get(uploadDir, fileName);
            if (!Files.exists(filePath)) {
                throw new IOException("文件不存在: " + fileName);
            }

            info.put("fileName", fileName);
            info.put("fileSize", Files.size(filePath));
            info.put("lastModified", Files.getLastModifiedTime(filePath).toMillis());
            info.put("supportRange", true);
            info.put("contentType", Files.probeContentType(filePath));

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