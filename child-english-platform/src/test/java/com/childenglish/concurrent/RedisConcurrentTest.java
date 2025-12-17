package com.childenglish.concurrent;

import com.childenglish.service.FileConcurrentService;
import com.childenglish.service.LoginConcurrentService;
import com.childenglish.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Redis高并发测试类
 * 测试场景：
 * 1. 大文件上传下载的高并发场景
 * 2. 多人同时登录的高并发场景
 */
@SpringBootTest
public class RedisConcurrentTest {

    @Autowired
    private FileConcurrentService fileConcurrentService;

    @Autowired
    private LoginConcurrentService loginConcurrentService;

    @Autowired
    private RedisService redisService;

    private ExecutorService executorService;

    @BeforeEach
    public void setUp() {
        // 创建线程池，模拟高并发
        executorService = Executors.newFixedThreadPool(100);
    }

    /**
     * 测试文件上传高并发场景
     * 模拟多个用户同时上传文件（类似抖音视频上传）
     */
    @Test
    public void testConcurrentFileUpload() throws InterruptedException {
        System.out.println("========== 开始测试文件上传高并发 ==========");
        
        int userCount = 50; // 50个用户
        int filesPerUser = 3; // 每个用户上传3个文件
        int totalTasks = userCount * filesPerUser;
        
        CountDownLatch latch = new CountDownLatch(totalTasks);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        List<Future<?>> futures = new ArrayList<>();
        
        for (int userId = 1; userId <= userCount; userId++) {
            final Long finalUserId = (long) userId;
            for (int fileIndex = 1; fileIndex <= filesPerUser; fileIndex++) {
                final String fileName = "file_" + userId + "_" + fileIndex + ".mp4";
                final long fileSize = 10 * 1024 * 1024; // 10MB
                
                Future<?> future = executorService.submit(() -> {
                    try {
                        // 尝试开始上传
                        if (fileConcurrentService.tryStartUpload(finalUserId, fileName, fileSize)) {
                            successCount.incrementAndGet();
                            
                            // 模拟上传过程
                            Thread.sleep(100 + (int)(Math.random() * 200));
                            
                            // 完成上传
                            fileConcurrentService.finishUpload(finalUserId, fileName);
                            
                            System.out.println("用户 " + finalUserId + " 上传文件成功: " + fileName);
                        } else {
                            failCount.incrementAndGet();
                            System.out.println("用户 " + finalUserId + " 上传文件失败（并发限制）: " + fileName);
                        }
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        System.err.println("上传异常: " + e.getMessage());
                    } finally {
                        latch.countDown();
                    }
                });
                futures.add(future);
            }
        }
        
        // 等待所有任务完成
        latch.await(30, TimeUnit.SECONDS);
        
        System.out.println("========== 文件上传测试结果 ==========");
        System.out.println("总任务数: " + totalTasks);
        System.out.println("成功数: " + successCount.get());
        System.out.println("失败数: " + failCount.get());
        System.out.println("成功率: " + (successCount.get() * 100.0 / totalTasks) + "%");
    }

    /**
     * 测试文件下载高并发场景
     * 模拟多个用户同时下载文件
     */
    @Test
    public void testConcurrentFileDownload() throws InterruptedException {
        System.out.println("========== 开始测试文件下载高并发 ==========");
        
        int userCount = 100; // 100个用户
        int filesPerUser = 2; // 每个用户下载2个文件
        int totalTasks = userCount * filesPerUser;
        
        CountDownLatch latch = new CountDownLatch(totalTasks);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        for (int userId = 1; userId <= userCount; userId++) {
            final Long finalUserId = (long) userId;
            for (int fileIndex = 1; fileIndex <= filesPerUser; fileIndex++) {
                final String fileName = "popular_file_" + fileIndex + ".mp4";
                final long fileSize = 20 * 1024 * 1024; // 20MB
                
                executorService.submit(() -> {
                    try {
                        // 尝试开始下载
                        if (fileConcurrentService.tryStartDownload(finalUserId, fileName)) {
                            successCount.incrementAndGet();
                            
                            // 模拟下载过程
                            Thread.sleep(200 + (int)(Math.random() * 300));
                            
                            // 完成下载
                            fileConcurrentService.finishDownload(finalUserId, fileName, fileSize);
                            
                            System.out.println("用户 " + finalUserId + " 下载文件成功: " + fileName);
                        } else {
                            failCount.incrementAndGet();
                            System.out.println("用户 " + finalUserId + " 下载文件失败（并发限制）: " + fileName);
                        }
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        System.err.println("下载异常: " + e.getMessage());
                    } finally {
                        latch.countDown();
                    }
                });
            }
        }
        
        // 等待所有任务完成
        latch.await(30, TimeUnit.SECONDS);
        
        System.out.println("========== 文件下载测试结果 ==========");
        System.out.println("总任务数: " + totalTasks);
        System.out.println("成功数: " + successCount.get());
        System.out.println("失败数: " + failCount.get());
        System.out.println("成功率: " + (successCount.get() * 100.0 / totalTasks) + "%");
    }

    /**
     * 测试多人同时登录高并发场景
     * 模拟多个用户同时尝试登录
     */
    @Test
    public void testConcurrentLogin() throws InterruptedException {
        System.out.println("========== 开始测试登录高并发 ==========");
        
        int userCount = 200; // 200个用户
        int attemptsPerUser = 2; // 每个用户尝试2次
        int totalTasks = userCount * attemptsPerUser;
        
        CountDownLatch latch = new CountDownLatch(totalTasks);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        AtomicInteger blockedCount = new AtomicInteger(0);
        
        for (int userId = 1; userId <= userCount; userId++) {
            final String username = "user" + userId;
            final String ipAddress = "192.168.1." + (userId % 255);
            
            for (int attempt = 1; attempt <= attemptsPerUser; attempt++) {
                executorService.submit(() -> {
                    try {
                        // 检查是否可以登录
                        if (loginConcurrentService.canAttemptLogin(username, ipAddress)) {
                            successCount.incrementAndGet();
                            
                            // 模拟登录成功
                            Thread.sleep(10 + (int)(Math.random() * 50));
                            
                            // 记录登录成功
                            loginConcurrentService.recordLoginSuccess(username, ipAddress, Long.valueOf(username.replace("user", "")));
                            
                            System.out.println("用户 " + username + " 登录成功，IP: " + ipAddress);
                        } else {
                            blockedCount.incrementAndGet();
                            System.out.println("用户 " + username + " 登录被阻止（限流/锁定），IP: " + ipAddress);
                        }
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        System.err.println("登录异常: " + e.getMessage());
                    } finally {
                        latch.countDown();
                    }
                });
            }
        }
        
        // 等待所有任务完成
        latch.await(30, TimeUnit.SECONDS);
        
        System.out.println("========== 登录测试结果 ==========");
        System.out.println("总任务数: " + totalTasks);
        System.out.println("成功数: " + successCount.get());
        System.out.println("被阻止数: " + blockedCount.get());
        System.out.println("失败数: " + failCount.get());
        System.out.println("成功率: " + (successCount.get() * 100.0 / totalTasks) + "%");
    }

    /**
     * 测试分布式锁并发场景
     */
    @Test
    public void testDistributedLock() throws InterruptedException {
        System.out.println("========== 开始测试分布式锁 ==========");
        
        String lockKey = "test:lock:resource1";
        int threadCount = 50;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger lockSuccessCount = new AtomicInteger(0);
        AtomicInteger lockFailCount = new AtomicInteger(0);
        
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executorService.submit(() -> {
                String lockValue = "thread-" + threadId;
                try {
                    // 尝试获取锁
                    if (redisService.tryLock(lockKey, lockValue, 5, TimeUnit.SECONDS)) {
                        lockSuccessCount.incrementAndGet();
                        System.out.println("线程 " + threadId + " 获取锁成功");
                        
                        // 模拟业务操作
                        Thread.sleep(100);
                        
                        // 释放锁
                        redisService.releaseLock(lockKey, lockValue);
                        System.out.println("线程 " + threadId + " 释放锁");
                    } else {
                        lockFailCount.incrementAndGet();
                        System.out.println("线程 " + threadId + " 获取锁失败");
                    }
                } catch (Exception e) {
                    lockFailCount.incrementAndGet();
                    System.err.println("线程 " + threadId + " 异常: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }
        
        // 等待所有任务完成
        latch.await(30, TimeUnit.SECONDS);
        
        System.out.println("========== 分布式锁测试结果 ==========");
        System.out.println("总线程数: " + threadCount);
        System.out.println("获取锁成功数: " + lockSuccessCount.get());
        System.out.println("获取锁失败数: " + lockFailCount.get());
    }

    /**
     * 测试滑动窗口限流
     */
    @Test
    public void testSlidingWindowRateLimit() throws InterruptedException {
        System.out.println("========== 开始测试滑动窗口限流 ==========");
        
        String limitKey = "test:rate:limit";
        int maxRequests = 10; // 最多10个请求
        int windowSize = 60; // 60秒窗口
        int threadCount = 30; // 30个并发请求
        
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger allowedCount = new AtomicInteger(0);
        AtomicInteger blockedCount = new AtomicInteger(0);
        
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executorService.submit(() -> {
                try {
                    if (redisService.slidingWindowRateLimit(limitKey + threadId, windowSize, maxRequests)) {
                        allowedCount.incrementAndGet();
                        System.out.println("请求 " + threadId + " 允许通过");
                    } else {
                        blockedCount.incrementAndGet();
                        System.out.println("请求 " + threadId + " 被限流");
                    }
                } catch (Exception e) {
                    blockedCount.incrementAndGet();
                    System.err.println("请求 " + threadId + " 异常: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }
        
        // 等待所有任务完成
        latch.await(10, TimeUnit.SECONDS);
        
        System.out.println("========== 限流测试结果 ==========");
        System.out.println("总请求数: " + threadCount);
        System.out.println("允许数: " + allowedCount.get());
        System.out.println("阻止数: " + blockedCount.get());
    }
}
