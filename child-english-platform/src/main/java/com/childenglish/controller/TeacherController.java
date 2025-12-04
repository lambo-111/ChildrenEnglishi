package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/teacher")
public class TeacherController {
    
    private static final Logger logger = LoggerFactory.getLogger(TeacherController.class);
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 更新老师信息（在线时间）
     */
    @PostMapping("/update-info")
    public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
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
            
            // 验证是否为老师
            if (!"03".equals(currentUser.getUserType())) {
                return R.error("只有老师可以更新此信息");
            }
            
            // 获取要更新的字段
            String onlineTime = request.get("onlineTime") != null ? request.get("onlineTime").toString().trim() : null;
            
            // 验证在线时间格式（允许一位或两位数字，如 9:00 或 09:00）
            if (onlineTime != null && !onlineTime.isEmpty()) {
                if (!onlineTime.matches("\\d{1,2}:\\d{2}-\\d{1,2}:\\d{2}")) {
                    return R.error("在线时间格式不正确，应为：HH:mm-HH:mm（如：9:00-18:00 或 09:00-18:00）");
                }
            }
            
            // 如果在线时间为空，使用默认值
            if (onlineTime == null || onlineTime.isEmpty()) {
                onlineTime = "9:00-18:00";
            }
            
            // 更新数据库
            int result = sysUserMapper.updateParentInfo(userId, null, null, onlineTime);
            
            if (result > 0) {
                logger.info("老师信息更新成功: userId={}, onlineTime={}", userId, onlineTime);
                return R.ok("信息更新成功");
            } else {
                return R.error("信息更新失败");
            }
        } catch (Exception e) {
            logger.error("更新老师信息失败: {}", e.getMessage(), e);
            return R.error("更新信息失败: " + e.getMessage());
        }
    }
}

