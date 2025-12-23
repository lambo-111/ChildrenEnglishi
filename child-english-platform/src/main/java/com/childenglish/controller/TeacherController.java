package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.service.ParentService;
import com.childenglish.service.StudentLearningRecordService;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/teacher")
public class TeacherController {
    
    private static final Logger logger = LoggerFactory.getLogger(TeacherController.class);
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private StudentLearningRecordService learningRecordService;
    
    @Autowired
    private ParentService parentService;
    
    /**
     * 更新老师信息（在线时间）
     */
    @PostMapping("/update-info")
    public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            // 从请求头中获取JWT Token
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(userId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证是否为老师（包括 userType 为 null 的情况）
            if (currentUser.getUserType() == null || !"03".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有老师可以更新此信息");
            }
            
            // 获取要更新的字段
            String onlineTime = request.get("onlineTime") != null ? request.get("onlineTime").toString().trim() : null;
            
            // onlineTime 不能为空
            if (onlineTime == null || onlineTime.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "在线时间不能为空");
            }
            
            // 验证在线时间格式（更严格的正则，防止非法字符）
            // 格式：HH:mm-HH:mm，其中 HH 为 0-23，mm 为 0-59
            if (!onlineTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]-([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "在线时间格式不正确，应为：HH:mm-HH:mm（如：9:00-18:00 或 09:00-18:00），小时范围 0-23，分钟范围 0-59");
            }
            
            // 验证时间范围合理性（开始时间应早于结束时间）
            String[] parts = onlineTime.split("-");
            if (parts.length == 2) {
                String[] startParts = parts[0].split(":");
                String[] endParts = parts[1].split(":");
                if (startParts.length == 2 && endParts.length == 2) {
                    int startHour = Integer.parseInt(startParts[0]);
                    int startMinute = Integer.parseInt(startParts[1]);
                    int endHour = Integer.parseInt(endParts[0]);
                    int endMinute = Integer.parseInt(endParts[1]);
                    
                    int startTotalMinutes = startHour * 60 + startMinute;
                    int endTotalMinutes = endHour * 60 + endMinute;
                    
                    if (startTotalMinutes >= endTotalMinutes) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "开始时间必须早于结束时间");
                    }
                }
            }
            
            // 更新数据库
            int result = sysUserMapper.updateParentInfo(userId, null, null, onlineTime);
            
            if (result > 0) {
                logger.info("老师信息更新成功: userId={}, onlineTime={}", userId, onlineTime);
                return R.ok("信息更新成功");
            } else {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "信息更新失败");
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("更新老师信息失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "更新信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取单个学生的学习统计
     */
    @GetMapping("/student/{studentId}/learning-stats")
    public R getStudentLearningStats(@PathVariable Long studentId,
                                     @RequestParam String startDate,
                                     @RequestParam String endDate,
                                     HttpServletRequest httpRequest) {
        try {
            // 验证用户身份（老师）
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(userId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证权限：老师可以查看任何学生，家长只能查看自己的孩子
            String userType = currentUser.getUserType();
            boolean isTeacher = "03".equals(userType);
            boolean isParent = "01".equals(userType);
            
            if (!isTeacher && !isParent) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有老师或家长可以查看学生学习统计");
            }
            
            if (isParent && !parentService.hasChildPermission(userId, studentId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "您没有权限查看该学生的学习统计");
            }
            
            // 解析日期
            LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ISO_DATE);
            LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ISO_DATE);
            
            // 获取学习统计
            Map<String, Object> stats = learningRecordService.getStudentLearningStats(studentId, start, end);
            
            return R.ok("获取学生学习统计成功").data(stats);
            
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("获取学生学习统计失败: studentId={}, startDate={}, endDate={}", 
                studentId, startDate, endDate, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                "获取学生学习统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学生的学习记录（详细记录，包含模块信息）
     */
    @GetMapping("/student/{studentId}/learning-records")
    public R getStudentLearningRecords(@PathVariable Long studentId,
                                       @RequestParam String startDate,
                                       @RequestParam String endDate,
                                       HttpServletRequest httpRequest) {
        try {
            // 验证用户身份（老师）
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(userId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证权限：老师可以查看任何学生，家长只能查看自己的孩子
            String userType = currentUser.getUserType();
            boolean isTeacher = "03".equals(userType);
            boolean isParent = "01".equals(userType);
            
            if (!isTeacher && !isParent) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有老师或家长可以查看学生学习记录");
            }
            
            if (isParent && !parentService.hasChildPermission(userId, studentId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "您没有权限查看该学生的学习记录");
            }
            
            // 解析日期
            LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ISO_DATE);
            LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ISO_DATE);
            
            // 获取学习记录
            List<com.childenglish.entity.StudentLearningRecord> records = 
                learningRecordService.getStudentLearningRecordsByDate(studentId, start, end);
            
            // 转换为Map列表
            List<Map<String, Object>> recordList = new ArrayList<>();
            for (com.childenglish.entity.StudentLearningRecord record : records) {
                // 兜底进度：按时长30分钟=100%
                if (record.getProgressPercent() == null) {
                    int minutes = record.getStudyTimeMinutes() != null ? record.getStudyTimeMinutes() : 0;
                    int progress = (int) Math.round((minutes / 30.0) * 100);
                    progress = Math.max(0, Math.min(100, progress));
                    record.setProgressPercent(progress);
                }
                Map<String, Object> recordMap = new HashMap<>();
                recordMap.put("id", record.getId());
                recordMap.put("studentId", record.getStudentId());
                recordMap.put("studyDate", record.getStudyDate().toString());
                recordMap.put("moduleType", record.getModuleType());
                recordMap.put("studyTimeMinutes", record.getStudyTimeMinutes());
                recordMap.put("completedCount", record.getCompletedCount());
                recordMap.put("progressPercent", record.getProgressPercent());
                recordMap.put("progressDetail", record.getProgressDetail());
                recordMap.put("starsEarned", record.getStarsEarned());
                recordList.add(recordMap);
            }
            
            return R.ok("获取学生学习记录成功").data(recordList);
            
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("获取学生学习记录失败: studentId={}, startDate={}, endDate={}", 
                studentId, startDate, endDate, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                "获取学生学习记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量获取多个学生的学习统计
     */
    @PostMapping("/students/learning-stats")
    public R getStudentsLearningStats(@RequestBody Map<String, Object> request,
                                      HttpServletRequest httpRequest) {
        try {
            // 验证用户身份（老师）
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(userId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证是否为老师
            if (currentUser.getUserType() == null || !"03".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有老师可以查看学生学习统计");
            }
            
            // 解析请求参数
            @SuppressWarnings("unchecked")
            List<Object> studentIdsObj = (List<Object>) request.get("studentIds");
            String startDateStr = (String) request.get("startDate");
            String endDateStr = (String) request.get("endDate");
            
            if (studentIdsObj == null || studentIdsObj.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "学生ID列表不能为空");
            }
            
            // 将 studentIds 转换为 Long 类型（前端可能发送 Integer）
            List<Long> studentIds = new ArrayList<>();
            for (Object id : studentIdsObj) {
                if (id instanceof Long) {
                    studentIds.add((Long) id);
                } else if (id instanceof Integer) {
                    studentIds.add(((Integer) id).longValue());
                } else if (id instanceof Number) {
                    studentIds.add(((Number) id).longValue());
                } else {
                    // 尝试字符串转换
                    try {
                        studentIds.add(Long.parseLong(id.toString()));
                    } catch (NumberFormatException e) {
                        logger.warn("无法转换学生ID: {}", id);
                    }
                }
            }
            
            if (studentIds.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "学生ID列表不能为空");
            }
            
            if (startDateStr == null || endDateStr == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "日期范围不能为空");
            }
            
            // 解析日期
            LocalDate startDate = LocalDate.parse(startDateStr, DateTimeFormatter.ISO_DATE);
            LocalDate endDate = LocalDate.parse(endDateStr, DateTimeFormatter.ISO_DATE);
            
            // 获取批量学习统计
            Map<Long, Map<String, Object>> statsMap = learningRecordService.getStudentsLearningStats(
                studentIds, startDate, endDate
            );
            
            // 转换为列表格式，确保按studentIds的顺序
            List<Map<String, Object>> statsList = new ArrayList<>();
            for (Long studentId : studentIds) {
                Map<String, Object> stats = statsMap.get(studentId);
                if (stats != null) {
                    statsList.add(stats);
                } else {
                    // 如果某个学生没有数据，添加0数据
                    Map<String, Object> emptyStats = new HashMap<>();
                    emptyStats.put("studentId", studentId);
                    emptyStats.put("studyTimeMinutes", 0);
                    emptyStats.put("completedCount", 0);
                    emptyStats.put("starsEarned", 0);
                    statsList.add(emptyStats);
                }
            }
            
            return R.ok("获取学生学习统计成功").data(statsList);
            
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("批量获取学生学习统计失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                "批量获取学生学习统计失败: " + e.getMessage());
        }
    }
}

