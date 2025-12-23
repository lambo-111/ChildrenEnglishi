package com.childenglish.controller;

import com.childenglish.entity.StudyPlan;
import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.service.StudyPlanService;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/child")
public class ChildController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChildController.class);
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private StudyPlanService studyPlanService;
    
    @Autowired
    private com.childenglish.service.FileStorageService fileStorageService;
    
    @Autowired
    private com.childenglish.service.StudentLearningRecordService learningRecordService;

    /**
     * 获取学生的学习计划列表
     */
    @GetMapping("/study-plans")
    public R getStudyPlans(HttpServletRequest httpRequest) {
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
            
            Long childId = jwtUtil.getUserIdFromToken(token);
            if (childId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(childId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证是否为学生
            if (!"02".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有学生可以查看学习计划");
            }
            
            // 获取学习计划列表
            List<StudyPlan> plans = studyPlanService.getPlansByChildId(childId);
            
            return R.ok("获取学习计划列表成功").data(plans);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("获取学习计划列表失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "获取学习计划列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 完成学习计划
     */
    @PostMapping("/study-plans/{planId}/complete")
    public R completeStudyPlan(@PathVariable Long planId, 
                                @RequestParam(value = "image", required = false) org.springframework.web.multipart.MultipartFile imageFile,
                                HttpServletRequest httpRequest) {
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
            
            Long childId = jwtUtil.getUserIdFromToken(token);
            if (childId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(childId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证是否为学生
            if (!"02".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有学生可以完成学习计划");
            }
            
            // 处理图片上传（如果有）
            String completionImage = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                try {
                    // 验证文件类型
                    String contentType = imageFile.getContentType();
                    if (contentType == null || !contentType.startsWith("image/")) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "只能上传图片文件");
                    }
                    
                    // 验证文件大小（限制为5MB）
                    if (imageFile.getSize() > 5 * 1024 * 1024) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "图片大小不能超过5MB");
                    }
                    
                    // 使用文件上传服务上传图片
                    String fileName = fileStorageService.storeFile(imageFile, "study_plan_completion");
                    completionImage = "/file/download/" + fileName;
                    logger.info("完成证明图片上传成功: planId={}, imageUrl={}", planId, completionImage);
                } catch (ResponseStatusException e) {
                    throw e;
                } catch (Exception e) {
                    logger.error("上传完成证明图片失败: {}", e.getMessage(), e);
                    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "上传完成证明图片失败: " + e.getMessage());
                }
            }
            
            // 完成学习计划
            studyPlanService.completePlan(planId, childId, completionImage);
            
            return R.ok("学习计划已完成");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("完成学习计划失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "完成学习计划失败: " + e.getMessage());
        }
    }
    
    /**
     * 同步学习记录到服务器
     */
    @PostMapping("/learning-records/sync")
    public R syncLearningRecords(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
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
            
            Long childId = jwtUtil.getUserIdFromToken(token);
            if (childId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(childId);
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
            }
            
            // 验证是否为学生
            if (!"02".equals(currentUser.getUserType())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有学生可以同步学习记录");
            }
            
            // 解析请求数据
            logger.info("收到同步学习记录请求: studentId={}, request={}", childId, request);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> records = (List<Map<String, Object>>) request.get("records");
            if (records == null || records.isEmpty()) {
                logger.warn("同步请求中没有记录数据");
                return R.ok("没有需要同步的记录");
            }
            
            logger.info("准备处理 {} 条学习记录", records.size());
            
            // 批量保存学习记录
            List<com.childenglish.entity.StudentLearningRecord> learningRecords = new java.util.ArrayList<>();
            for (Map<String, Object> record : records) {
                try {
                    String studyDateStr = (String) record.get("studyDate");
                    String moduleType = (String) record.get("moduleType");
                    Integer studyTimeMinutes = record.get("studyTimeMinutes") != null ? 
                        Integer.valueOf(record.get("studyTimeMinutes").toString()) : 0;
                    Integer completedCount = record.get("completedCount") != null ? 
                        Integer.valueOf(record.get("completedCount").toString()) : 0;
                    Integer starsEarned = record.get("starsEarned") != null ? 
                        Integer.valueOf(record.get("starsEarned").toString()) : 0;
                    Integer progressPercent = record.get("progressPercent") != null ?
                        Integer.valueOf(record.get("progressPercent").toString()) : 0;
                    String progressDetail = record.get("progressDetail") != null ?
                        record.get("progressDetail").toString() : null;
                    
                    logger.debug("解析记录: studyDate={}, moduleType={}, studyTimeMinutes={}, completedCount={}, starsEarned={}, progressPercent={}", 
                        studyDateStr, moduleType, studyTimeMinutes, completedCount, starsEarned, progressPercent);
                    
                    java.time.LocalDate studyDate = java.time.LocalDate.parse(studyDateStr);
                    
                    com.childenglish.entity.StudentLearningRecord learningRecord = 
                        new com.childenglish.entity.StudentLearningRecord(
                            childId, studyDate, moduleType, studyTimeMinutes, completedCount, starsEarned,
                            progressPercent, progressDetail
                        );
                    learningRecords.add(learningRecord);
                } catch (Exception e) {
                    logger.warn("解析学习记录失败，跳过: {}", record, e);
                }
            }
            
            if (!learningRecords.isEmpty()) {
                logger.info("开始保存 {} 条学习记录", learningRecords.size());
                learningRecordService.batchSaveLearningRecords(learningRecords);
                logger.info("同步学习记录成功: studentId={}, count={}", childId, learningRecords.size());
                Map<String, Object> result = new HashMap<>();
                result.put("count", learningRecords.size());
                return R.ok("同步学习记录成功").data(result);
            } else {
                logger.warn("没有有效的学习记录需要同步");
                return R.ok("没有有效的学习记录需要同步");
            }
            
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            logger.error("同步学习记录失败: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "同步学习记录失败: " + e.getMessage());
        }
    }
}

