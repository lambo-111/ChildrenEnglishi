package com.childenglish.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 在线用户管理服务
 * 用于跟踪和管理同时在线登录的用户
 */
@Service
public class OnlineUserService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String ONLINE_USER_PREFIX = "online:user:";
    private static final String USER_SESSIONS_PREFIX = "user:sessions:";
    private static final int SESSION_TIMEOUT = 1800; // 30分钟，与Session超时时间一致

    /**
     * 记录用户登录
     * @param userId 用户ID
     * @param username 用户名
     * @param role 角色
     * @param sessionId 会话ID
     * @param ipAddress IP地址
     * @param userAgent 用户代理
     */
    public void recordUserLogin(Long userId, String username, String role, String sessionId, 
                                String ipAddress, String userAgent) {
        // 记录用户会话信息
        Map<String, Object> sessionInfo = new HashMap<>();
        sessionInfo.put("userId", userId);
        sessionInfo.put("username", username);
        sessionInfo.put("role", role);
        sessionInfo.put("sessionId", sessionId);
        sessionInfo.put("ipAddress", ipAddress);
        sessionInfo.put("userAgent", userAgent);
        sessionInfo.put("loginTime", System.currentTimeMillis());
        sessionInfo.put("lastAccessTime", System.currentTimeMillis());

        // 存储会话信息，设置过期时间
        String sessionKey = ONLINE_USER_PREFIX + sessionId;
        redisTemplate.opsForValue().set(sessionKey, sessionInfo, SESSION_TIMEOUT, TimeUnit.SECONDS);

        // 将sessionId添加到用户的会话集合中
        String userSessionsKey = USER_SESSIONS_PREFIX + userId;
        redisTemplate.opsForSet().add(userSessionsKey, sessionId);
        redisTemplate.expire(userSessionsKey, SESSION_TIMEOUT, TimeUnit.SECONDS);
    }

    /**
     * 更新用户最后访问时间
     */
    public void updateLastAccessTime(String sessionId) {
        String sessionKey = ONLINE_USER_PREFIX + sessionId;
        Object sessionObj = redisTemplate.opsForValue().get(sessionKey);
        if (sessionObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> sessionInfo = (Map<String, Object>) sessionObj;
            sessionInfo.put("lastAccessTime", System.currentTimeMillis());
            redisTemplate.opsForValue().set(sessionKey, sessionInfo, SESSION_TIMEOUT, TimeUnit.SECONDS);
        }
    }

    /**
     * 记录用户登出
     */
    public void recordUserLogout(String sessionId) {
        String sessionKey = ONLINE_USER_PREFIX + sessionId;
        Object sessionObj = redisTemplate.opsForValue().get(sessionKey);
        
        if (sessionObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> sessionInfo = (Map<String, Object>) sessionObj;
            Long userId = ((Number) sessionInfo.get("userId")).longValue();
            
            // 从用户的会话集合中移除
            String userSessionsKey = USER_SESSIONS_PREFIX + userId;
            redisTemplate.opsForSet().remove(userSessionsKey, sessionId);
        }
        
        // 删除会话信息
        redisTemplate.delete(sessionKey);
    }

    /**
     * 获取所有在线用户
     */
    public List<Map<String, Object>> getAllOnlineUsers() {
        Set<String> keys = redisTemplate.keys(ONLINE_USER_PREFIX + "*");
        List<Map<String, Object>> onlineUsers = new ArrayList<>();
        
        if (keys != null) {
            for (String key : keys) {
                Object sessionObj = redisTemplate.opsForValue().get(key);
                if (sessionObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> sessionInfo = (Map<String, Object>) sessionObj;
                    
                    // 创建用户信息（去重，同一用户多个会话只显示一次）
                    Map<String, Object> userInfo = new HashMap<>();
                    userInfo.put("userId", sessionInfo.get("userId"));
                    userInfo.put("username", sessionInfo.get("username"));
                    userInfo.put("role", sessionInfo.get("role"));
                    userInfo.put("ipAddress", sessionInfo.get("ipAddress"));
                    userInfo.put("loginTime", sessionInfo.get("loginTime"));
                    userInfo.put("lastAccessTime", sessionInfo.get("lastAccessTime"));
                    
                    // 获取该用户的会话数量
                    Long userId = ((Number) sessionInfo.get("userId")).longValue();
                    String userSessionsKey = USER_SESSIONS_PREFIX + userId;
                    Long sessionCount = redisTemplate.opsForSet().size(userSessionsKey);
                    userInfo.put("sessionCount", sessionCount != null ? sessionCount : 1);
                    
                    onlineUsers.add(userInfo);
                }
            }
        }
        
        // 按用户ID去重，保留最新的登录信息
        Map<Long, Map<String, Object>> userMap = new HashMap<>();
        for (Map<String, Object> user : onlineUsers) {
            Long userId = ((Number) user.get("userId")).longValue();
            Map<String, Object> existing = userMap.get(userId);
            if (existing == null || 
                ((Long) user.get("lastAccessTime")) > ((Long) existing.get("lastAccessTime"))) {
                userMap.put(userId, user);
            }
        }
        
        return new ArrayList<>(userMap.values());
    }

    /**
     * 获取指定用户的在线会话数
     */
    public int getUserSessionCount(Long userId) {
        String userSessionsKey = USER_SESSIONS_PREFIX + userId;
        Long count = redisTemplate.opsForSet().size(userSessionsKey);
        return count != null ? count.intValue() : 0;
    }

    /**
     * 获取在线用户总数（去重后）
     */
    public int getOnlineUserCount() {
        return getAllOnlineUsers().size();
    }

    /**
     * 获取指定用户的所有会话信息
     */
    public List<Map<String, Object>> getUserSessions(Long userId) {
        String userSessionsKey = USER_SESSIONS_PREFIX + userId;
        Set<Object> sessionIds = redisTemplate.opsForSet().members(userSessionsKey);
        List<Map<String, Object>> sessions = new ArrayList<>();
        
        if (sessionIds != null) {
            for (Object sessionIdObj : sessionIds) {
                String sessionId = sessionIdObj.toString();
                String sessionKey = ONLINE_USER_PREFIX + sessionId;
                Object sessionObj = redisTemplate.opsForValue().get(sessionKey);
                
                if (sessionObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> sessionInfo = (Map<String, Object>) sessionObj;
                    sessions.add(sessionInfo);
                }
            }
        }
        
        return sessions;
    }
}

