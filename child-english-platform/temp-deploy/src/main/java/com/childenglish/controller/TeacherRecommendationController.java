package com.childenglish.controller;

import com.childenglish.entity.TeacherRecommendation;
import com.childenglish.service.TeacherRecommendationService;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 教师推荐和指导控制器
 */
@RestController
@RequestMapping("/teacher/recommendation")
public class TeacherRecommendationController {

    private static final Logger logger = LoggerFactory.getLogger(TeacherRecommendationController.class);

    @Autowired
    private TeacherRecommendationService recommendationService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 保存并发送推荐/指导
     */
    @PostMapping("/send")
    public R sendRecommendation(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            // 从请求中获取数据
            Long teacherId = getCurrentUserId(httpRequest);
            
            // 处理 studentIds（支持 Integer 和 Long）
            List<Long> studentIds = new java.util.ArrayList<>();
            Object studentIdsObj = request.get("studentIds");
            if (studentIdsObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> studentIdsList = (List<Object>) studentIdsObj;
                for (Object id : studentIdsList) {
                    if (id instanceof Long) {
                        studentIds.add((Long) id);
                    } else if (id instanceof Integer) {
                        studentIds.add(((Integer) id).longValue());
                    } else if (id != null) {
                        studentIds.add(Long.valueOf(id.toString()));
                    }
                }
            }
            
            // 处理 classId（支持 Integer 和 Long）
            Long classId = null;
            Object classIdObj = request.get("classId");
            if (classIdObj != null) {
                if (classIdObj instanceof Long) {
                    classId = (Long) classIdObj;
                } else if (classIdObj instanceof Integer) {
                    classId = ((Integer) classIdObj).longValue();
                } else {
                    classId = Long.valueOf(classIdObj.toString());
                }
            }
            
            String type = (String) request.get("type"); // "recommendation" 或 "guidance"
            String content = (String) request.get("content");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> resources = (List<Map<String, Object>>) request.get("resources");

            if (teacherId == null) {
                return R.error("未登录或无法获取教师信息");
            }
            if (studentIds == null || studentIds.isEmpty()) {
                return R.error("请选择至少一个学生");
            }
            if (content == null || content.trim().isEmpty()) {
                return R.error("内容不能为空");
            }
            if (type == null || type.isEmpty()) {
                type = "recommendation"; // 默认为推荐
            }

            // 批量保存并发送
            int count = recommendationService.batchSaveAndSend(
                teacherId, studentIds, classId, type, content, resources);

            Map<String, Object> result = new java.util.HashMap<>();
            result.put("count", count);
            result.put("message", "成功发送给 " + count + " 位学生");

            logger.info("发送推荐/指导成功: teacherId={}, studentCount={}, type={}", 
                teacherId, count, type);

            return R.ok("发送成功").data(result);
        } catch (Exception e) {
            logger.error("发送推荐/指导失败", e);
            return R.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 获取学生的推荐/指导列表
     */
    @GetMapping("/student/{studentId}")
    public R getStudentRecommendations(
            @PathVariable Long studentId,
            @RequestParam(required = false) String type) {
        try {
            logger.info("获取学生推荐/指导列表: studentId={}, type={}", studentId, type);
            List<TeacherRecommendation> recommendations = 
                recommendationService.getStudentRecommendations(studentId, type);
            
            logger.info("查询结果数量: {}", recommendations != null ? recommendations.size() : 0);
            if (recommendations != null && !recommendations.isEmpty()) {
                logger.debug("推荐/指导类型分布: {}", 
                    recommendations.stream()
                        .map(r -> r.getType())
                        .collect(java.util.stream.Collectors.groupingBy(
                            t -> t != null ? t : "null",
                            java.util.stream.Collectors.counting()
                        ))
                );
            }

            return R.ok("获取成功").data(recommendations);
        } catch (Exception e) {
            logger.error("获取学生推荐/指导失败: studentId={}, type={}", studentId, type, e);
            return R.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 获取教师的推荐/指导列表
     */
    @GetMapping("/teacher/{teacherId}")
    public R getTeacherRecommendations(@PathVariable Long teacherId) {
        try {
            List<TeacherRecommendation> recommendations = 
                recommendationService.getTeacherRecommendations(teacherId);

            return R.ok("获取成功").data(recommendations);
        } catch (Exception e) {
            logger.error("获取教师推荐/指导失败", e);
            return R.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 标记为已读
     */
    @PostMapping("/read/{id}")
    public R markAsRead(@PathVariable Long id) {
        try {
            recommendationService.markAsRead(id);
            return R.ok("标记成功");
        } catch (Exception e) {
            logger.error("标记已读失败", e);
            return R.error("标记失败: " + e.getMessage());
        }
    }

    /**
     * 删除推荐/指导
     */
    @PostMapping("/delete/{id}")
    public R delete(@PathVariable Long id) {
        try {
            recommendationService.delete(id);
            return R.ok("删除成功");
        } catch (Exception e) {
            logger.error("删除推荐/指导失败", e);
            return R.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前用户ID（从JWT token中获取）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        try {
            // 从请求头中获取JWT Token
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7); // 移除 "Bearer " 前缀
                
                // 验证token
                if (jwtUtil != null && jwtUtil.validateToken(token)) {
                    // 从token中获取用户ID
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    if (userId != null) {
                        logger.debug("从JWT Token获取用户ID成功: userId={}", userId);
                        return userId;
                    }
                }
            }
            
            // 如果JWT Token方式失败，尝试从Session获取（向后兼容）
            Object userIdObj = request.getSession(false) != null ? 
                request.getSession().getAttribute("userId") : null;
            if (userIdObj instanceof Long) {
                return (Long) userIdObj;
            } else if (userIdObj instanceof Integer) {
                return ((Integer) userIdObj).longValue();
            }
            
            logger.warn("无法获取当前用户ID：JWT Token无效或Session中无用户信息");
            return null;
        } catch (Exception e) {
            logger.error("获取当前用户ID失败", e);
            return null;
        }
    }
}

