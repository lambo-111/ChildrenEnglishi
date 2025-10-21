package com.childenglish.controller;

import com.childenglish.service.FileStorageService;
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

    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public R uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // 输入验证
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
     * 文件下载
     */
    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        try {
            byte[] fileData = fileStorageService.loadFile(fileName);
            ByteArrayResource resource = new ByteArrayResource(fileData);

            // 设置下载头信息
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            headers.add(HttpHeaders.PRAGMA, "no-cache");
            headers.add(HttpHeaders.EXPIRES, "0");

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
     * 获取文件信息
     */
    @GetMapping("/info/{fileName}")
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
    @DeleteMapping("/delete/{fileName}")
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

            return R.ok("文件服务运行正常").data(healthInfo);
        } catch (Exception e) {
            return R.error("文件服务异常: " + e.getMessage());
        }
    }
}