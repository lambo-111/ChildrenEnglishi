package com.childenglish.controller;

import com.childenglish.utils.R;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.net.InetAddress;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/cluster")
public class ClusterController {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${spring.instance.id:unknown}")
    private String instanceId;

    @Value("${server.port:8080}")
    private String serverPort;

    public ClusterController(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 集群健康检查
     */
    @GetMapping("/health")
    public R clusterHealth() {
        try {
            Map<String, Object> healthData = new HashMap<>();

            // 基础信息
            healthData.put("instanceId", instanceId);
            healthData.put("port", serverPort);
            healthData.put("hostname", InetAddress.getLocalHost().getHostName());
            healthData.put("ip", InetAddress.getLocalHost().getHostAddress());
            healthData.put("timestamp", new Date());
            healthData.put("status", "UP");

            // Redis 连接检查
            try {
                redisTemplate.opsForValue().set("health_check", "ok", 10, TimeUnit.SECONDS);
                String redisStatus = (String) redisTemplate.opsForValue().get("health_check");
                healthData.put("redis", "CONNECTED");
                healthData.put("redisStatus", redisStatus);
            } catch (Exception e) {
                healthData.put("redis", "DISCONNECTED");
                healthData.put("redisError", e.getMessage());
            }

            // 会话统计
            healthData.put("activeSessions", getActiveSessionCount());

            return R.ok("集群健康状态正常").data(healthData);

        } catch (Exception e) {
            return R.error("集群健康检查失败: " + e.getMessage());
        }
    }

    /**
     * 会话测试接口
     */
    @GetMapping("/session/test")
    public R sessionTest(HttpServletRequest request) {
        HttpSession session = request.getSession();

        // 获取或创建会话数据
        Integer visitCount = (Integer) session.getAttribute("visitCount");
        if (visitCount == null) {
            visitCount = 1;
        } else {
            visitCount++;
        }
        session.setAttribute("visitCount", visitCount);
        session.setAttribute("lastAccess", new Date());
        session.setAttribute("instanceId", instanceId);

        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("sessionId", session.getId());
        sessionData.put("visitCount", visitCount);
        sessionData.put("instanceId", instanceId);
        sessionData.put("createdTime", new Date(session.getCreationTime()));
        sessionData.put("lastAccess", new Date(session.getLastAccessedTime()));

        return R.ok("会话测试成功").data(sessionData);
    }

    /**
     * 获取集群信息
     */
    @GetMapping("/info")
    public R clusterInfo() {
        Map<String, Object> clusterInfo = new HashMap<>();
        clusterInfo.put("instanceId", instanceId);
        clusterInfo.put("serverPort", serverPort);
        clusterInfo.put("startupTime", new Date());
        clusterInfo.put("activeSessions", getActiveSessionCount());
        clusterInfo.put("redisStatus", checkRedisStatus());

        return R.ok("集群信息获取成功").data(clusterInfo);
    }

    private int getActiveSessionCount() {
        try {
            // 这里可以添加获取活跃会话数的逻辑
            // 由于使用了 Redis Session，可以通过 Redis 查询
            return 0; // 简化实现
        } catch (Exception e) {
            return -1;
        }
    }

    private String checkRedisStatus() {
        try {
            redisTemplate.opsForValue().get("test");
            return "CONNECTED";
        } catch (Exception e) {
            return "DISCONNECTED: " + e.getMessage();
        }
    }
}