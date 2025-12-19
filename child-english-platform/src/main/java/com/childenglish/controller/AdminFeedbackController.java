package com.childenglish.controller;

import com.childenglish.entity.FeedbackMessage;
import com.childenglish.entity.SysUser;
import com.childenglish.mapper.FeedbackMessageMapper;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@RestController
@RequestMapping("/admin/feedback")
public class AdminFeedbackController {

    private static final Logger logger = LoggerFactory.getLogger(AdminFeedbackController.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private FeedbackMessageMapper feedbackMessageMapper;

    @GetMapping("/messages")
    public R listAll(HttpServletRequest httpRequest) {
        try {
            SysUser admin = getLoginAdmin(httpRequest);
            if (admin == null) {
                return R.error("无权限");
            }

            List<FeedbackMessage> list = feedbackMessageMapper.findAll();
            return R.ok("获取成功").data(Collections.singletonMap("items", list));
        } catch (Exception e) {
            logger.error("获取留言列表失败", e);
            return R.error("获取留言列表失败: " + e.getMessage());
        }
    }

    @PostMapping("/messages/{id}/reply")
    public R reply(@PathVariable Long id, @RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            SysUser admin = getLoginAdmin(httpRequest);
            if (admin == null) {
                return R.error("无权限");
            }

            String replyContent = request.get("replyContent") != null ? String.valueOf(request.get("replyContent")).trim() : "";
            if (replyContent.isEmpty()) {
                return R.error("回复内容不能为空");
            }

            FeedbackMessage existing = feedbackMessageMapper.findById(id);
            if (existing == null) {
                return R.error("留言不存在");
            }

            String replier = admin.getUsername() != null ? admin.getUsername() : "管理员";
            feedbackMessageMapper.updateReply(id, replyContent, replier, new Date());
            return R.ok("回复成功");
        } catch (Exception e) {
            logger.error("回复留言失败", e);
            return R.error("回复留言失败: " + e.getMessage());
        }
    }

    private SysUser getLoginAdmin(HttpServletRequest httpRequest) {
        Long userId = getLoginUserId(httpRequest);
        if (userId == null) {
            return null;
        }
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            return null;
        }
        // 管理员 user_type=00
        if (!"00".equals(user.getUserType())) {
            return null;
        }
        return user;
    }

    private Long getLoginUserId(HttpServletRequest httpRequest) {
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return null;
        }
        return jwtUtil.getUserIdFromToken(token);
    }
}
