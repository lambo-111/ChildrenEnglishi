package com.childenglish.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 登录高并发控制服务
 * 使用Redis进行登录限流、防暴力破解、并发登录控制
 * 支持多人同时登录的场景
 */
@Service
public class LoginConcurrentService {

    private static final Logger logger = LoggerFactory.getLogger(LoginConcurrentService.class);

    @Autowired
    private RedisService redisService;

    // Redis Key前缀
    private static final String LOGIN_ATTEMPT_PREFIX = "login:attempt:";
    private static final String LOGIN_SUCCESS_PREFIX = "login:success:";
    private static final String LOGIN_IP_PREFIX = "login:ip:";
    private static final String LOGIN_USER_PREFIX = "login:user:";
    private static final String LOGIN_LOCK_PREFIX = "login:lock:";

    // 限流配置
    private static final int MAX_LOGIN_ATTEMPTS_PER_USER = 5; // 每个用户名最多尝试5次
    private static final int MAX_LOGIN_ATTEMPTS_PER_IP = 10; // 每个IP最多尝试10次
    private static final int MAX_LOGIN_PER_MINUTE_PER_IP = 20; // 每个IP每分钟最多登录20次
    private static final int LOGIN_LOCK_TIME = 300; // 锁定时间5分钟（秒）
    private static final int LOGIN_ATTEMPT_WINDOW = 3600; // 尝试窗口1小时（秒）

    /**
     * 检查是否可以尝试登录（防暴力破解）
     * @param username 用户名
     * @param ipAddress IP地址
     * @return 是否允许登录尝试
     */
    public boolean canAttemptLogin(String username, String ipAddress) {
        try {
            String disable = System.getenv("DISABLE_LOGIN_RATE_LIMIT");
            if (disable != null && ("1".equals(disable) || "true".equalsIgnoreCase(disable) || "yes".equalsIgnoreCase(disable))) {
                return true;
            }

            // 1. 检查用户名是否被锁定
            String userLockKey = LOGIN_LOCK_PREFIX + "user:" + username;
            if (redisService.hasKey(userLockKey)) {
                Long remainTime = redisService.getExpire(userLockKey, TimeUnit.SECONDS);
                logger.warn("用户名 {} 登录被锁定，剩余时间: {} 秒", username, remainTime);
                return false;
            }

            // 2. 检查IP是否被锁定
            String ipLockKey = LOGIN_LOCK_PREFIX + "ip:" + ipAddress;
            if (redisService.hasKey(ipLockKey)) {
                Long remainTime = redisService.getExpire(ipLockKey, TimeUnit.SECONDS);
                logger.warn("IP {} 登录被锁定，剩余时间: {} 秒", ipAddress, remainTime);
                return false;
            }

            // 3. 检查用户名尝试次数
            String userAttemptKey = LOGIN_ATTEMPT_PREFIX + "user:" + username;
            Object userAttemptObj = redisService.get(userAttemptKey);
            int userAttempts = userAttemptObj != null ? ((Number) userAttemptObj).intValue() : 0;
            
            if (userAttempts >= MAX_LOGIN_ATTEMPTS_PER_USER) {
                // 锁定用户名
                redisService.set(userLockKey, "locked", LOGIN_LOCK_TIME, TimeUnit.SECONDS);
                logger.warn("用户名 {} 登录尝试次数过多，已锁定 {} 秒", username, LOGIN_LOCK_TIME);
                return false;
            }

            // 4. 检查IP尝试次数
            String ipAttemptKey = LOGIN_ATTEMPT_PREFIX + "ip:" + ipAddress;
            Object ipAttemptObj = redisService.get(ipAttemptKey);
            int ipAttempts = ipAttemptObj != null ? ((Number) ipAttemptObj).intValue() : 0;
            
            if (ipAttempts >= MAX_LOGIN_ATTEMPTS_PER_IP) {
                // 锁定IP
                redisService.set(ipLockKey, "locked", LOGIN_LOCK_TIME, TimeUnit.SECONDS);
                logger.warn("IP {} 登录尝试次数过多，已锁定 {} 秒", ipAddress, LOGIN_LOCK_TIME);
                return false;
            }

            // 5. 检查IP登录频率（滑动窗口限流）
            String ipRateLimitKey = LOGIN_IP_PREFIX + ipAddress + ":minute";
            if (!redisService.slidingWindowRateLimit(ipRateLimitKey, 60, MAX_LOGIN_PER_MINUTE_PER_IP)) {
                logger.warn("IP {} 登录频率超限", ipAddress);
                return false;
            }

            return true;

        } catch (Exception e) {
            logger.error("检查登录权限失败: username={}, ip={}", username, ipAddress, e);
            // 发生异常时，为了安全起见，拒绝登录
            return false;
        }
    }

    /**
     * 记录登录失败
     */
    public void recordLoginFailure(String username, String ipAddress) {
        try {
            // 增加用户名尝试次数
            String userAttemptKey = LOGIN_ATTEMPT_PREFIX + "user:" + username;
            redisService.increment(userAttemptKey, 1);
            redisService.expire(userAttemptKey, LOGIN_ATTEMPT_WINDOW, TimeUnit.SECONDS);

            // 增加IP尝试次数
            String ipAttemptKey = LOGIN_ATTEMPT_PREFIX + "ip:" + ipAddress;
            redisService.increment(ipAttemptKey, 1);
            redisService.expire(ipAttemptKey, LOGIN_ATTEMPT_WINDOW, TimeUnit.SECONDS);

            logger.debug("记录登录失败: username={}, ip={}", username, ipAddress);

        } catch (Exception e) {
            logger.error("记录登录失败信息失败: username={}, ip={}", username, ipAddress, e);
        }
    }

    /**
     * 记录登录成功
     */
    public void recordLoginSuccess(String username, String ipAddress, Long userId) {
        try {
            // 清除用户名尝试次数
            String userAttemptKey = LOGIN_ATTEMPT_PREFIX + "user:" + username;
            redisService.delete(userAttemptKey);

            // 清除IP尝试次数
            String ipAttemptKey = LOGIN_ATTEMPT_PREFIX + "ip:" + ipAddress;
            redisService.delete(ipAttemptKey);

            // 记录成功登录（用于统计）
            String successKey = LOGIN_SUCCESS_PREFIX + "user:" + username;
            redisService.increment(successKey, 1);
            redisService.expire(successKey, 86400, TimeUnit.SECONDS); // 24小时

            // 记录IP登录成功（用于统计）
            String ipSuccessKey = LOGIN_SUCCESS_PREFIX + "ip:" + ipAddress;
            redisService.increment(ipSuccessKey, 1);
            redisService.expire(ipSuccessKey, 86400, TimeUnit.SECONDS);

            // 记录用户登录IP（用于安全审计）
            if (userId != null) {
                String userIpKey = LOGIN_USER_PREFIX + userId + ":ips";
                redisService.sAdd(userIpKey, ipAddress);
                redisService.expire(userIpKey, 86400, TimeUnit.SECONDS); // 24小时
            }

            logger.debug("记录登录成功: username={}, userId={}, ip={}", username, userId, ipAddress);

        } catch (Exception e) {
            logger.error("记录登录成功信息失败: username={}, ip={}", username, ipAddress, e);
        }
    }

    /**
     * 获取用户登录尝试次数
     */
    public int getLoginAttemptCount(String username) {
        String userAttemptKey = LOGIN_ATTEMPT_PREFIX + "user:" + username;
        Object obj = redisService.get(userAttemptKey);
        return obj != null ? ((Number) obj).intValue() : 0;
    }

    /**
     * 获取IP登录尝试次数
     */
    public int getIpLoginAttemptCount(String ipAddress) {
        String ipAttemptKey = LOGIN_ATTEMPT_PREFIX + "ip:" + ipAddress;
        Object obj = redisService.get(ipAttemptKey);
        return obj != null ? ((Number) obj).intValue() : 0;
    }

    /**
     * 检查用户名是否被锁定
     */
    public boolean isUserLocked(String username) {
        String userLockKey = LOGIN_LOCK_PREFIX + "user:" + username;
        return redisService.hasKey(userLockKey);
    }

    /**
     * 检查IP是否被锁定
     */
    public boolean isIpLocked(String ipAddress) {
        String ipLockKey = LOGIN_LOCK_PREFIX + "ip:" + ipAddress;
        return redisService.hasKey(ipLockKey);
    }

    /**
     * 获取用户登录的IP列表（用于安全审计）
     */
    public java.util.Set<Object> getUserLoginIps(Long userId) {
        String userIpKey = LOGIN_USER_PREFIX + userId + ":ips";
        return redisService.sMembers(userIpKey);
    }

    /**
     * 手动解锁用户名（管理员功能）
     */
    public boolean unlockUser(String username) {
        String userLockKey = LOGIN_LOCK_PREFIX + "user:" + username;
        String userAttemptKey = LOGIN_ATTEMPT_PREFIX + "user:" + username;
        redisService.delete(userLockKey);
        redisService.delete(userAttemptKey);
        logger.info("手动解锁用户名: {}", username);
        return true;
    }

    /**
     * 手动解锁IP（管理员功能）
     */
    public boolean unlockIp(String ipAddress) {
        String ipLockKey = LOGIN_LOCK_PREFIX + "ip:" + ipAddress;
        String ipAttemptKey = LOGIN_ATTEMPT_PREFIX + "ip:" + ipAddress;
        redisService.delete(ipLockKey);
        redisService.delete(ipAttemptKey);
        logger.info("手动解锁IP: {}", ipAddress);
        return true;
    }
}
