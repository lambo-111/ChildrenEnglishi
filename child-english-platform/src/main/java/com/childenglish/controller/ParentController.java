package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.entity.StudyPlan;
import com.childenglish.entity.SysStudentClass;
import com.childenglish.entity.SysClass;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.mapper.SysStudentClassMapper;
import com.childenglish.mapper.SysClassMapper;
import com.childenglish.service.StudyPlanService;
import com.childenglish.service.ParentService;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import com.childenglish.utils.UserDataHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@RestController
@RequestMapping("/parent")
public class ParentController {
    
    private static final Logger logger = LoggerFactory.getLogger(ParentController.class);
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private StudyPlanService studyPlanService;
    
    @Autowired
    private ParentService parentService;
    
    @Autowired
    private SysStudentClassMapper sysStudentClassMapper;
    
    @Autowired
    private SysClassMapper sysClassMapper;

    /**
     * 获取孩子学习进度 - 最简版本
     */
    @GetMapping("/child/learning")
    public R getChildLearningProgress() {
        Map<String, Object> data = new HashMap<>();
        data.put("childName", "小明");
        data.put("progress", "50%");
        data.put("lastStudy", "今天");

        return R.ok("获取学习进度成功").data(data);
    }
    
    /**
     * 获取家长的孩子列表
     */
    @GetMapping("/children")
    public R getChildren(HttpServletRequest httpRequest) {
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
            
            Long parentId = jwtUtil.getUserIdFromToken(token);
            if (parentId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(parentId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证是否为家长
            if (!"01".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有家长可以查看孩子列表");
            }
            
            // 获取孩子ID列表
            List<Long> childIds = parentService.getAccessibleChildren(parentId);
            logger.info("家长 {} 关联的孩子ID列表: {}", parentId, childIds);
            
            // 去重处理（双重保险）
            java.util.Set<Long> uniqueChildIds = new java.util.HashSet<>(childIds);
            logger.info("去重后的孩子ID列表: {}", uniqueChildIds);
            
            // 获取孩子详细信息
            List<Map<String, Object>> children = new java.util.ArrayList<>();
            for (Long childId : uniqueChildIds) {
                SysUser child = sysUserMapper.findById(childId);
                if (child != null) {
                    Map<String, Object> childInfo = new HashMap<>();
                    childInfo.put("id", child.getId());
                    childInfo.put("name", child.getNickname() != null ? child.getNickname() : child.getUsername());
                    childInfo.put("username", child.getUsername());
                    childInfo.put("nickname", child.getNickname());
                    
                    // 计算年龄：从班级的年龄范围中获取
                    Integer age = null;
                    try {
                        List<SysStudentClass> studentClasses = sysStudentClassMapper.findByStudentId(childId);
                        if (studentClasses != null && !studentClasses.isEmpty()) {
                            SysStudentClass studentClass = studentClasses.get(0);
                            Long classId = studentClass.getClassId();
                            if (classId != null) {
                                SysClass classInfo = sysClassMapper.findById(classId);
                                if (classInfo != null && classInfo.getAgeRange() != null) {
                                    String ageRange = classInfo.getAgeRange();
                                    // 解析年龄范围，如 "3-4岁" -> 取3和4的平均值
                                    try {
                                        String[] parts = ageRange.replace("岁", "").split("-");
                                        if (parts.length == 2) {
                                            int minAge = Integer.parseInt(parts[0].trim());
                                            int maxAge = Integer.parseInt(parts[1].trim());
                                            age = (minAge + maxAge) / 2;
                                        } else if (parts.length == 1) {
                                            // 如果只有一个数字，直接使用
                                            age = Integer.parseInt(parts[0].trim());
                                        }
                                    } catch (Exception e) {
                                        logger.debug("解析年龄范围失败: {}", ageRange, e);
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        logger.warn("获取孩子年龄失败: childId={}, error={}", childId, e.getMessage());
                    }
                    
                    childInfo.put("age", age != null ? age : 0);
                    children.add(childInfo);
                    logger.debug("添加孩子信息: id={}, name={}, username={}, age={}", 
                        child.getId(), childInfo.get("name"), child.getUsername(), age);
                } else {
                    logger.warn("孩子ID {} 对应的用户不存在", childId);
                }
            }
            
            logger.info("返回孩子列表，共 {} 个孩子", children.size());
            return R.ok("获取孩子列表成功").data(children);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("获取孩子列表失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "获取孩子列表失败: " + e.getMessage());
        }
    }

    /**
     * 创建学习计划
     */
    @PostMapping("/study-plan")
    public R createStudyPlan(@RequestBody Map<String, Object> planData, HttpServletRequest httpRequest) {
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
            
            Long parentId = jwtUtil.getUserIdFromToken(token);
            if (parentId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(parentId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证是否为家长
            if (!"01".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有家长可以创建学习计划");
            }
            
            // 获取计划数据
            if (planData.get("childId") == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "childId不能为空");
            }
            
            Long childId = Long.parseLong(planData.get("childId").toString());
            String planName = planData.get("name").toString();
            LocalDate startDate = LocalDate.parse(planData.get("startDate").toString());
            LocalDate endDate = LocalDate.parse(planData.get("endDate").toString());
            
            // 验证日期范围
            if (startDate.isAfter(endDate)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "开始日期不能晚于结束日期");
            }
            
            String module = planData.get("module") != null ? planData.get("module").toString() : "other";
            Integer duration = 15;
            if (planData.get("duration") != null) {
                duration = Integer.parseInt(planData.get("duration").toString());
            }
            String goals = planData.get("goals") != null ? planData.get("goals").toString() : "";
            
            // 验证家长和孩子的关系
            if (!parentService.hasChildPermission(parentId, childId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "您没有权限为该学生创建学习计划");
            }
            
            // 创建学习计划
            StudyPlan plan = studyPlanService.createPlan(parentId, childId, planName, startDate, endDate, goals);
            plan = studyPlanService.updatePlanWithTaskFields(plan.getPlanId(), plan.getPlanName(), plan.getStartDate(), plan.getEndDate(), module, duration, plan.getGoals());
            
            Map<String, Object> result = new HashMap<>();
            result.put("planId", plan.getPlanId());
            result.put("planName", plan.getPlanName());
            result.put("startDate", plan.getStartDate());
            result.put("endDate", plan.getEndDate());
            result.put("module", plan.getModule());
            result.put("duration", plan.getDuration());
            result.put("goals", plan.getGoals());
            
            return R.ok("学习计划创建成功").data(result);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "参数格式错误: " + e.getMessage());
        } catch (Exception e) {
            logger.error("创建学习计划失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "创建学习计划失败: " + e.getMessage());
        }
    }

    @PostMapping("/study-plans/batch")
    public R createStudyPlansBatch(@RequestBody Map<String, Object> planData, HttpServletRequest httpRequest) {
        try {
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }

            Long parentId = jwtUtil.getUserIdFromToken(token);
            if (parentId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }

            SysUser currentUser = sysUserMapper.findById(parentId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            if (!"01".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有家长可以创建学习计划");
            }

            Long childId = Long.parseLong(planData.get("childId").toString());
            String planName = planData.get("name").toString();
            String module = planData.get("module") != null ? planData.get("module").toString() : "other";
            Integer duration = 15;
            if (planData.get("duration") != null) {
                duration = Integer.parseInt(planData.get("duration").toString());
            }
            String goals = planData.get("goals") != null ? planData.get("goals").toString() : "";

            if (!parentService.hasChildPermission(parentId, childId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "您没有权限为该学生创建学习计划");
            }

            Object datesObj = planData.get("dates");
            if (!(datesObj instanceof List)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dates 参数不正确");
            }

            List<?> dateStrings = (List<?>) datesObj;
            List<LocalDate> dates = new ArrayList<>();
            for (Object d : dateStrings) {
                if (d == null) {
                    continue;
                }
                dates.add(LocalDate.parse(d.toString()));
            }

            List<StudyPlan> created = studyPlanService.createPlansBatch(parentId, childId, planName, dates, module, duration, goals);

            Map<String, Object> result = new HashMap<>();
            result.put("count", created.size());
            result.put("plans", created);
            return R.ok("学习计划批量创建成功").data(result);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "参数格式错误: " + e.getMessage());
        } catch (Exception e) {
            logger.error("批量创建学习计划失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "批量创建学习计划失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/study-plans/{planId}")
    public R deleteStudyPlan(@PathVariable Long planId, HttpServletRequest httpRequest) {
        try {
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return R.error("用户未登录");
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return R.error("用户未登录");
            }

            Long parentId = jwtUtil.getUserIdFromToken(token);
            if (parentId == null) {
                return R.error("用户未登录");
            }

            SysUser currentUser = sysUserMapper.findById(parentId);
            if (currentUser == null) {
                return R.error("用户不存在");
            }

            if (!"01".equals(currentUser.getUserType())) {
                return R.error("只有家长可以删除学习计划");
            }

            StudyPlan existingPlan = studyPlanService.getPlanById(planId);
            if (existingPlan == null) {
                return R.error("学习计划不存在");
            }

            if (!existingPlan.getParentId().equals(parentId)) {
                return R.error("您没有权限删除此学习计划");
            }

            studyPlanService.deletePlan(planId);
            return R.ok("学习计划删除成功");
        } catch (Exception e) {
            logger.error("删除学习计划失败: {}", e.getMessage(), e);
            return R.error("删除学习计划失败: " + e.getMessage());
        }
    }

    @GetMapping("/study-plans")
    public R getStudyPlans(@RequestParam(required = false) Long childId, HttpServletRequest httpRequest) {
        try {
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return R.error("用户未登录");
            }
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return R.error("用户未登录");
            }
            Long parentId = jwtUtil.getUserIdFromToken(token);
            if (parentId == null) {
                return R.error("用户未登录");
            }

            List<StudyPlan> plans;
            if (childId != null) {
                plans = studyPlanService.getPlansByParentIdAndChildId(parentId, childId);
            } else {
                plans = studyPlanService.getPlansByParentId(parentId);
            }
            return R.ok("获取学习计划列表成功").data(plans);
        } catch (Exception e) {
            logger.error("获取学习计划列表失败: {}", e.getMessage(), e);
            return R.error("获取学习计划列表失败: " + e.getMessage());
        }
    }

    @PutMapping("/study-plans/{planId}")
    public R updateStudyPlan(@PathVariable Long planId, @RequestBody Map<String, Object> planData, HttpServletRequest httpRequest) {
        try {
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return R.error("用户未登录");
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return R.error("用户未登录");
            }

            Long parentId = jwtUtil.getUserIdFromToken(token);
            if (parentId == null) {
                return R.error("用户未登录");
            }

            SysUser currentUser = sysUserMapper.findById(parentId);
            if (currentUser == null) {
                return R.error("用户不存在");
            }

            if (!"01".equals(currentUser.getUserType())) {
                return R.error("只有家长可以更新学习计划");
            }

            StudyPlan existingPlan = studyPlanService.getPlanById(planId);
            if (existingPlan == null) {
                return R.error("学习计划不存在");
            }

            if (!existingPlan.getParentId().equals(parentId)) {
                return R.error("您没有权限更新此学习计划");
            }

            String planName = planData.get("name") != null ? planData.get("name").toString() : existingPlan.getPlanName();
            LocalDate startDate = planData.get("startDate") != null ? LocalDate.parse(planData.get("startDate").toString()) : existingPlan.getStartDate();
            LocalDate endDate = planData.get("endDate") != null ? LocalDate.parse(planData.get("endDate").toString()) : existingPlan.getEndDate();
            String module = planData.get("module") != null ? planData.get("module").toString() : existingPlan.getModule();
            Integer duration = existingPlan.getDuration();
            if (planData.get("duration") != null) {
                duration = Integer.parseInt(planData.get("duration").toString());
            }
            String goals = planData.get("goals") != null ? planData.get("goals").toString() : (existingPlan.getGoals() != null ? existingPlan.getGoals() : "");

            StudyPlan updated = studyPlanService.updatePlanWithTaskFields(planId, planName, startDate, endDate, module, duration, goals);

            Map<String, Object> result = new HashMap<>();
            result.put("planId", updated.getPlanId());
            result.put("planName", updated.getPlanName());
            result.put("startDate", updated.getStartDate());
            result.put("endDate", updated.getEndDate());
            result.put("module", updated.getModule());
            result.put("duration", updated.getDuration());
            result.put("goals", updated.getGoals());
            result.put("status", updated.getStatus());
            result.put("completionImage", updated.getCompletionImage());

            return R.ok("学习计划更新成功").data(result);
        } catch (Exception e) {
            logger.error("更新学习计划失败: {}", e.getMessage(), e);
            return R.error("更新学习计划失败: " + e.getMessage());
        }
    }

    /**
     * 更新家长信息
     */
    @PostMapping("/update-info")
    public R updateParentInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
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
            
            // 验证是否为家长
            if (!"01".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有家长可以更新此信息");
            }
            
            // 获取要更新的字段
            String email = request.get("email") != null ? request.get("email").toString().trim() : null;
            String phone = request.get("phone") != null ? request.get("phone").toString().trim() : null;
            String onlineTime = request.get("onlineTime") != null ? request.get("onlineTime").toString().trim() : null;
            
            // 验证在线时间格式（允许一位或两位数字，如 9:00 或 09:00）
            if (onlineTime != null && !onlineTime.isEmpty()) {
                if (!onlineTime.matches("\\d{1,2}:\\d{2}-\\d{1,2}:\\d{2}")) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "在线时间格式不正确，应为：HH:mm-HH:mm（如：19:00-22:00 或 9:00-18:00）");
                }
            }
            
            // 如果在线时间为空，使用默认值
            if (onlineTime == null || onlineTime.isEmpty()) {
                onlineTime = "19:00-22:00";
            }
            
            // 处理邮箱和电话（加密存储）
            String encryptedEmail = null;
            String encryptedPhone = null;
            
            if (email != null && !email.isEmpty()) {
                encryptedEmail = UserDataHelper.processAndEncryptEmail(email);
            } else if (currentUser.getEmail() != null && !currentUser.getEmail().isEmpty()) {
                // 如果前端没有提供邮箱，保持原有邮箱
                encryptedEmail = currentUser.getEmail();
            }
            
            if (phone != null && !phone.isEmpty()) {
                encryptedPhone = UserDataHelper.processAndEncryptPhone(phone);
            } else if (currentUser.getPhone() != null && !currentUser.getPhone().isEmpty()) {
                // 如果前端没有提供电话，保持原有电话
                encryptedPhone = currentUser.getPhone();
            }
            
            // 更新数据库
            int result = sysUserMapper.updateParentInfo(userId, encryptedEmail, encryptedPhone, onlineTime);
            
            if (result > 0) {
                logger.info("家长信息更新成功: userId={}, email={}, phone={}, onlineTime={}", 
                        userId, email != null ? "已更新" : "未更新", 
                        phone != null ? "已更新" : "未更新", onlineTime);
                return R.ok("信息更新成功");
            } else {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "信息更新失败");
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("更新家长信息失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "更新信息失败: " + e.getMessage());
        }
    }
}