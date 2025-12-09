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
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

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

    /**
     * 获取学生的学习计划列表
     */
    @GetMapping("/study-plans")
    public R getStudyPlans(HttpServletRequest httpRequest) {
        try {
            // 从请求头中获取JWT Token
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return R.error("用户未登录");
            }
            
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return R.error("用户未登录");
            }
            
            Long childId = jwtUtil.getUserIdFromToken(token);
            if (childId == null) {
                return R.error("用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(childId);
            if (currentUser == null) {
                return R.error("用户不存在");
            }
            
            // 验证是否为学生
            if (!"02".equals(currentUser.getUserType())) {
                return R.error("只有学生可以查看学习计划");
            }
            
            // 获取学习计划列表
            List<StudyPlan> plans = studyPlanService.getPlansByChildId(childId);
            
            return R.ok("获取学习计划列表成功").data(plans);
        } catch (Exception e) {
            logger.error("获取学习计划列表失败: {}", e.getMessage(), e);
            return R.error("获取学习计划列表失败: " + e.getMessage());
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
                return R.error("用户未登录");
            }
            
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return R.error("用户未登录");
            }
            
            Long childId = jwtUtil.getUserIdFromToken(token);
            if (childId == null) {
                return R.error("用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(childId);
            if (currentUser == null) {
                return R.error("用户不存在");
            }
            
            // 验证是否为学生
            if (!"02".equals(currentUser.getUserType())) {
                return R.error("只有学生可以完成学习计划");
            }
            
            // 处理图片上传（如果有）
            String completionImage = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                try {
                    // 验证文件类型
                    String contentType = imageFile.getContentType();
                    if (contentType == null || !contentType.startsWith("image/")) {
                        return R.error("只能上传图片文件");
                    }
                    
                    // 验证文件大小（限制为5MB）
                    if (imageFile.getSize() > 5 * 1024 * 1024) {
                        return R.error("图片大小不能超过5MB");
                    }
                    
                    // 使用文件上传服务上传图片
                    String fileName = fileStorageService.storeFile(imageFile, "study_plan_completion");
                    completionImage = "/file/download/" + fileName;
                    logger.info("完成证明图片上传成功: planId={}, imageUrl={}", planId, completionImage);
                } catch (Exception e) {
                    logger.error("上传完成证明图片失败: {}", e.getMessage(), e);
                    return R.error("上传完成证明图片失败: " + e.getMessage());
                }
            }
            
            // 完成学习计划
            studyPlanService.completePlan(planId, childId, completionImage);
            
            return R.ok("学习计划已完成");
        } catch (Exception e) {
            logger.error("完成学习计划失败: {}", e.getMessage(), e);
            return R.error("完成学习计划失败: " + e.getMessage());
        }
    }
}

