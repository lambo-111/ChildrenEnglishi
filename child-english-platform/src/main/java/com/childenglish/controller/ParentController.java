package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.utils.DataEncryptionUtils;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import com.childenglish.utils.UserDataHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/parent")
public class ParentController {
    
    private static final Logger logger = LoggerFactory.getLogger(ParentController.class);
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private JwtUtil jwtUtil;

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
     * 设置学习计划
     */
    @PostMapping("/study-plan")
    public R setStudyPlan(@RequestBody Map<String, Object> plan) {
        return R.ok("学习计划设置成功").data(plan);
    }

    /**
     * 联系老师
     */
    @PostMapping("/contact-teacher")
    public R contactTeacher(@RequestBody Map<String, String> message) {
        return R.ok("消息已发送").data(message);
    }
    
    /**
     * 更新家长信息（电话、邮箱、在线时间）
     */
    @PostMapping("/update-info")
    public R updateParentInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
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
            
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                return R.error("用户未登录");
            }
            
            // 获取当前用户
            SysUser currentUser = sysUserMapper.findById(userId);
            if (currentUser == null) {
                return R.error("用户不存在");
            }
            
            // 验证是否为家长
            if (!"01".equals(currentUser.getUserType())) {
                return R.error("只有家长可以更新此信息");
            }
            
            // 获取要更新的字段
            String email = request.get("email") != null ? request.get("email").toString().trim() : null;
            String phone = request.get("phone") != null ? request.get("phone").toString().trim() : null;
            String onlineTime = request.get("onlineTime") != null ? request.get("onlineTime").toString().trim() : null;
            
            // 验证在线时间格式（允许一位或两位数字，如 9:00 或 09:00）
            if (onlineTime != null && !onlineTime.isEmpty()) {
                if (!onlineTime.matches("\\d{1,2}:\\d{2}-\\d{1,2}:\\d{2}")) {
                    return R.error("在线时间格式不正确，应为：HH:mm-HH:mm（如：19:00-22:00 或 9:00-18:00）");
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
                return R.error("信息更新失败");
            }
        } catch (Exception e) {
            logger.error("更新家长信息失败: {}", e.getMessage(), e);
            return R.error("更新信息失败: " + e.getMessage());
        }
    }
}