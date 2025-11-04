package com.childenglish.controller;

import com.childenglish.service.FileStorageService;
import com.childenglish.service.FileChunkService;
import com.childenglish.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private FileChunkService fileChunkService;

    /**
     * 普通文件上传（小文件）
     */
    @PostMapping("/upload")
    public R uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return R.error("文件不能为空");
            }

            String fileName = fileStorageService.storeFile(file);

            Map<String, Object> result = new HashMap<>();
            result.put("fileName", fileName);
            result.put("originalName", file.getOriginalFilename());
            result.put("size", file.getSize());
            result.put("contentType", file.getContentType());
            result.put("uploadTime", System.currentTimeMillis());

            return R.ok("文件上传成功").data(result);

        } catch (Exception e) {
            return R.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 大文件分片上传 - 检查分片状态
     */
    @GetMapping("/chunk/status")
    public R checkChunkStatus(
            @RequestParam String fileMd5,
            @RequestParam String fileName,
            @RequestParam Long fileSize,
            @RequestParam Integer chunkSize,
            @RequestParam Integer totalChunks) {
        try {
            Map<String, Object> status = fileChunkService.checkChunkStatus(
                    fileMd5, fileName, fileSize, chunkSize, totalChunks);
            return R.ok("分片状态查询成功").data(status);
        } catch (Exception e) {
            return R.error("分片状态查询失败: " + e.getMessage());
        }
    }

    /**
     * 大文件分片上传 - 上传分片
     */
    @PostMapping("/chunk/upload")
    public R uploadChunk(
            @RequestParam String fileMd5,
            @RequestParam String fileName,
            @RequestParam Integer chunkNumber,
            @RequestParam Integer totalChunks,
            @RequestParam Long chunkSize,
            @RequestParam Long fileSize,
            @RequestParam("chunk") MultipartFile chunk) {
        try {
            Map<String, Object> result = fileChunkService.uploadChunk(
                    fileMd5, fileName, chunkNumber, totalChunks, chunkSize, fileSize, chunk);
            return R.ok("分片上传成功").data(result);
        } catch (Exception e) {
            return R.error("分片上传失败: " + e.getMessage());
        }
    }

    /**
     * 大文件分片上传 - 合并分片
     */
    @PostMapping("/chunk/merge")
    public R mergeChunks(
            @RequestParam String fileMd5,
            @RequestParam String fileName,
            @RequestParam Integer totalChunks) {
        try {
            Map<String, Object> result = fileChunkService.mergeChunks(fileMd5, fileName, totalChunks);
            return R.ok("文件合并成功").data(result);
        } catch (Exception e) {
            return R.error("文件合并失败: " + e.getMessage());
        }
    }

    /**
     * 文件下载（支持断点续传）
     */
    @GetMapping("/download/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String fileName,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {
        try {
            // 支持断点续传
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                return fileChunkService.downloadWithRange(fileName, rangeHeader);
            }

            // 普通下载
            byte[] fileData = fileStorageService.loadFile(fileName);
            ByteArrayResource resource = new ByteArrayResource(fileData);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            headers.add(HttpHeaders.PRAGMA, "no-cache");
            headers.add(HttpHeaders.EXPIRES, "0");
            headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(fileData.length)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取文件下载信息（支持断点续传）
     */
    @GetMapping("/download/info/{fileName:.+}")
    public R getDownloadInfo(@PathVariable String fileName) {
        try {
            Map<String, Object> downloadInfo = fileChunkService.getDownloadInfo(fileName);
            return R.ok("获取下载信息成功").data(downloadInfo);
        } catch (Exception e) {
            return R.error("获取下载信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取文件信息
     */
    @GetMapping("/info/{fileName:.+}")
    public R getFileInfo(@PathVariable String fileName) {
        try {
            Map<String, Object> fileInfo = fileStorageService.getFileInfo(fileName);
            return R.ok("获取文件信息成功").data(fileInfo);
        } catch (Exception e) {
            return R.error("获取文件信息失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/delete/{fileName:.+}")
    public R deleteFile(@PathVariable String fileName) {
        try {
            boolean deleted = fileStorageService.deleteFile(fileName);
            if (deleted) {
                return R.ok("文件删除成功");
            } else {
                return R.error("文件删除失败，文件可能不存在");
            }
        } catch (Exception e) {
            return R.error("文件删除失败: " + e.getMessage());
        }
    }

    /**
     * 清理临时分片文件
     */
    @DeleteMapping("/chunk/cleanup")
    public R cleanupChunks(@RequestParam String fileMd5) {
        try {
            boolean cleaned = fileChunkService.cleanupChunks(fileMd5);
            if (cleaned) {
                return R.ok("临时文件清理成功");
            } else {
                return R.error("临时文件清理失败");
            }
        } catch (Exception e) {
            return R.error("临时文件清理失败: " + e.getMessage());
        }
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public R healthCheck() {
        try {
            Map<String, Object> healthInfo = new HashMap<>();
            healthInfo.put("status", "UP");
            healthInfo.put("service", "FileStorageService");
            healthInfo.put("timestamp", System.currentTimeMillis());
            healthInfo.put("uploadDir", "uploads");
            healthInfo.put("maxFileSize", "10MB");
            healthInfo.put("chunkSupport", true);
            healthInfo.put("resumeSupport", true);

            return R.ok("文件服务运行正常").data(healthInfo);
        } catch (Exception e) {
            return R.error("文件服务异常: " + e.getMessage());
        }
    }
}