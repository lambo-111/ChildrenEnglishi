package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
}

