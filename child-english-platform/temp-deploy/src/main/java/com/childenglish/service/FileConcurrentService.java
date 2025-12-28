package com.childenglish.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 文件上传下载高并发控制服务
 * 使用Redis进行并发统计、限流和控制
 * 类似抖音视频点赞收藏的高并发场景
 */
@Service
public class FileConcurrentService {

    private static final Logger logger = LoggerFactory.getLogger(FileConcurrentService.class);

    @Autowired
    private RedisService redisService;

    // Redis Key前缀
    private static final String UPLOAD_CONCURRENT_PREFIX = "file:upload:concurrent:";
    private static final String DOWNLOAD_CONCURRENT_PREFIX = "file:download:concurrent:";
    private static final String UPLOAD_COUNT_PREFIX = "file:upload:count:";
    private static final String DOWNLOAD_COUNT_PREFIX = "file:download:count:";
    private static final String UPLOAD_SPEED_PREFIX = "file:upload:speed:";
    private static final String DOWNLOAD_SPEED_PREFIX = "file:download:speed:";
    private static final String FILE_HOT_KEY_PREFIX = "file:hot:";
    
    // 限流配置
    private static final int MAX_UPLOAD_CONCURRENT_PER_USER = 3; // 每个用户最大并发上传数
    private static final int MAX_DOWNLOAD_CONCURRENT_PER_USER = 5; // 每个用户最大并发下载数
    private static final int MAX_UPLOAD_PER_MINUTE = 10; // 每分钟最大上传次数
    private static final int MAX_DOWNLOAD_PER_MINUTE = 20; // 每分钟最大下载次数

    /**
     * 尝试开始文件上传（并发控制）
     * @param userId 用户ID
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @return 是否允许上传
     */
    public boolean tryStartUpload(Long userId, String fileName, long fileSize) {
        String userKey = userId != null ? userId.toString() : "anonymous";
        String concurrentKey = UPLOAD_CONCURRENT_PREFIX + userKey;
        String countKey = UPLOAD_COUNT_PREFIX + userKey;
        String uploadLockKey = "file:upload:lock:" + userKey + ":" + fileName;

        try {
            // 检查用户并发上传数
            Object concurrentObj = redisService.get(concurrentKey);
            int currentConcurrent = concurrentObj != null ? ((Number) concurrentObj).intValue() : 0;
            
            if (currentConcurrent >= MAX_UPLOAD_CONCURRENT_PER_USER) {
                logger.warn("用户 {} 上传并发数已达上限: {}", userKey, currentConcurrent);
                return false;
            }

            // 限流：检查每分钟上传次数
            String limitKey = countKey + ":minute";
            if (!redisService.slidingWindowRateLimit(limitKey, 60, MAX_UPLOAD_PER_MINUTE)) {
                logger.warn("用户 {} 上传频率超限", userKey);
                return false;
            }

            // 尝试获取上传锁（防止同一文件重复上传）
            String lockValue = java.util.UUID.randomUUID().toString();
            if (!redisService.tryLock(uploadLockKey, lockValue, 300, TimeUnit.SECONDS)) {
                logger.warn("文件正在上传中: userId={}, fileName={}", userKey, fileName);
                return false;
            }

            // 增加并发数
            redisService.increment(concurrentKey, 1);
            redisService.expire(concurrentKey, 3600, TimeUnit.SECONDS);

            // 记录上传开始时间（用于计算速度）
            String speedKey = UPLOAD_SPEED_PREFIX + userKey + ":" + fileName;
            Map<String, Object> uploadInfo = new HashMap<>();
            uploadInfo.put("startTime", System.currentTimeMillis());
            uploadInfo.put("fileSize", fileSize);
            uploadInfo.put("lockValue", lockValue);
            redisService.set(speedKey, uploadInfo, 600, TimeUnit.SECONDS);

            // 增加文件热度
            String fileHotKey = FILE_HOT_KEY_PREFIX + fileName;
            redisService.increment(fileHotKey, 1);
            redisService.expire(fileHotKey, 86400, TimeUnit.SECONDS); // 24小时过期

            logger.info("用户 {} 开始上传文件: {}, 当前并发数: {}", userKey, fileName, currentConcurrent + 1);
            return true;

        } catch (Exception e) {
            logger.error("检查上传并发失败: userId={}, fileName={}", userKey, fileName, e);
            return false;
        }
    }

    /**
     * 完成文件上传（释放资源）
     */
    public void finishUpload(Long userId, String fileName) {
        String userKey = userId != null ? userId.toString() : "anonymous";
        String concurrentKey = UPLOAD_CONCURRENT_PREFIX + userKey;
        String speedKey = UPLOAD_SPEED_PREFIX + userKey + ":" + fileName;
        String uploadLockKey = "file:upload:lock:" + userKey + ":" + fileName;

        try {
            // 减少并发数
            Long currentConcurrent = redisService.decrement(concurrentKey, 1);
            if (currentConcurrent != null && currentConcurrent <= 0) {
                redisService.delete(concurrentKey);
            }

            // 计算并记录上传速度
            Object speedObj = redisService.get(speedKey);
            if (speedObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> uploadInfo = (Map<String, Object>) speedObj;
                Long startTime = ((Number) uploadInfo.get("startTime")).longValue();
                Long fileSize = ((Number) uploadInfo.get("fileSize")).longValue();
                String lockValue = (String) uploadInfo.get("lockValue");
                
                long duration = System.currentTimeMillis() - startTime;
                if (duration > 0) {
                    double speedKBps = (fileSize / 1024.0) / (duration / 1000.0);
                    logger.info("用户 {} 上传完成: {}, 大小: {} KB, 耗时: {} ms, 速度: {:.2f} KB/s", 
                        userKey, fileName, fileSize / 1024, duration, speedKBps);
                }

                // 释放上传锁
                if (lockValue != null) {
                    redisService.releaseLock(uploadLockKey, lockValue);
                }
            }

            redisService.delete(speedKey);
            logger.info("用户 {} 上传完成，当前并发数: {}", userKey, 
                currentConcurrent != null ? currentConcurrent : 0);

        } catch (Exception e) {
            logger.error("完成上传处理失败: userId={}, fileName={}", userKey, fileName, e);
        }
    }

    /**
     * 尝试开始文件下载（并发控制）
     */
    public boolean tryStartDownload(Long userId, String fileName) {
        String userKey = userId != null ? userId.toString() : "anonymous";
        String concurrentKey = DOWNLOAD_CONCURRENT_PREFIX + userKey;
        String countKey = DOWNLOAD_COUNT_PREFIX + userKey;

        try {
            // 检查用户并发下载数
            Object concurrentObj = redisService.get(concurrentKey);
            int currentConcurrent = concurrentObj != null ? ((Number) concurrentObj).intValue() : 0;
            
            if (currentConcurrent >= MAX_DOWNLOAD_CONCURRENT_PER_USER) {
                logger.warn("用户 {} 下载并发数已达上限: {}", userKey, currentConcurrent);
                return false;
            }

            // 限流：检查每分钟下载次数
            String limitKey = countKey + ":minute";
            if (!redisService.slidingWindowRateLimit(limitKey, 60, MAX_DOWNLOAD_PER_MINUTE)) {
                logger.warn("用户 {} 下载频率超限", userKey);
                return false;
            }

            // 增加并发数
            redisService.increment(concurrentKey, 1);
            redisService.expire(concurrentKey, 3600, TimeUnit.SECONDS);

            // 记录下载开始时间
            String speedKey = DOWNLOAD_SPEED_PREFIX + userKey + ":" + fileName;
            Map<String, Object> downloadInfo = new HashMap<>();
            downloadInfo.put("startTime", System.currentTimeMillis());
            redisService.set(speedKey, downloadInfo, 600, TimeUnit.SECONDS);

            // 增加文件热度（下载也算热度）
            String fileHotKey = FILE_HOT_KEY_PREFIX + fileName;
            redisService.increment(fileHotKey, 1);
            redisService.expire(fileHotKey, 86400, TimeUnit.SECONDS);

            logger.info("用户 {} 开始下载文件: {}, 当前并发数: {}", userKey, fileName, currentConcurrent + 1);
            return true;

        } catch (Exception e) {
            logger.error("检查下载并发失败: userId={}, fileName={}", userKey, fileName, e);
            return false;
        }
    }

    /**
     * 完成文件下载（释放资源）
     */
    public void finishDownload(Long userId, String fileName, long fileSize) {
        String userKey = userId != null ? userId.toString() : "anonymous";
        String concurrentKey = DOWNLOAD_CONCURRENT_PREFIX + userKey;
        String speedKey = DOWNLOAD_SPEED_PREFIX + userKey + ":" + fileName;

        try {
            // 减少并发数
            Long currentConcurrent = redisService.decrement(concurrentKey, 1);
            if (currentConcurrent != null && currentConcurrent <= 0) {
                redisService.delete(concurrentKey);
            }

            // 计算并记录下载速度
            Object speedObj = redisService.get(speedKey);
            if (speedObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> downloadInfo = (Map<String, Object>) speedObj;
                Long startTime = ((Number) downloadInfo.get("startTime")).longValue();
                
                long duration = System.currentTimeMillis() - startTime;
                if (duration > 0 && fileSize > 0) {
                    double speedKBps = (fileSize / 1024.0) / (duration / 1000.0);
                    logger.info("用户 {} 下载完成: {}, 大小: {} KB, 耗时: {} ms, 速度: {:.2f} KB/s", 
                        userKey, fileName, fileSize / 1024, duration, speedKBps);
                }
            }

            redisService.delete(speedKey);
            logger.info("用户 {} 下载完成，当前并发数: {}", userKey, 
                currentConcurrent != null ? currentConcurrent : 0);

        } catch (Exception e) {
            logger.error("完成下载处理失败: userId={}, fileName={}", userKey, fileName, e);
        }
    }

    /**
     * 获取用户当前上传并发数
     */
    public int getUploadConcurrentCount(Long userId) {
        String userKey = userId != null ? userId.toString() : "anonymous";
        String concurrentKey = UPLOAD_CONCURRENT_PREFIX + userKey;
        Object obj = redisService.get(concurrentKey);
        return obj != null ? ((Number) obj).intValue() : 0;
    }

    /**
     * 获取用户当前下载并发数
     */
    public int getDownloadConcurrentCount(Long userId) {
        String userKey = userId != null ? userId.toString() : "anonymous";
        String concurrentKey = DOWNLOAD_CONCURRENT_PREFIX + userKey;
        Object obj = redisService.get(concurrentKey);
        return obj != null ? ((Number) obj).intValue() : 0;
    }

    /**
     * 获取系统总上传并发数
     */
    public int getTotalUploadConcurrentCount() {
        // 注意：这个操作在Redis集群环境下可能不准确
        // 生产环境建议使用Redis Cluster或者从监控系统获取
        try {
            // 简化实现：返回所有用户的并发数之和
            // 实际生产环境可以使用Redis SCAN命令
            return 0; // 需要根据实际Redis键模式统计
        } catch (Exception e) {
            logger.error("获取总上传并发数失败", e);
            return 0;
        }
    }

    /**
     * 获取文件热度（上传+下载次数）
     */
    public Long getFileHotCount(String fileName) {
        String fileHotKey = FILE_HOT_KEY_PREFIX + fileName;
        Object obj = redisService.get(fileHotKey);
        return obj != null ? ((Number) obj).longValue() : 0L;
    }

    /**
     * 获取热门文件列表（基于热度排序）
     */
    public java.util.Set<Object> getHotFiles(int limit) {
        // 这里可以使用Redis的有序集合来实现
        // 简化实现，实际可以使用ZREVRANGE命令获取热度排名
        return java.util.Collections.emptySet();
    }
}
