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
//技术栈：前端： Vue 3 + Vue Router + Axios，后端： Spring Boot + MyBatis + JWT，数据库： MySQL，身份验证： JWT Token
//前后端分离架构：前端Vue组件负责UI展示和用户交互，后端RESTful API提供业务逻辑处理

@RestController
@RequestMapping("/parent/feedback")
public class FeedbackController {

    private static final Logger logger = LoggerFactory.getLogger(FeedbackController.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private FeedbackMessageMapper feedbackMessageMapper;
//留言提交接口（第32-88行）：
    @PostMapping("/messages")
    public R submit(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            Long userId = getLoginUserId(httpRequest);
            if (userId == null) {
                return R.error("用户未登录");
            }

            SysUser currentUser = sysUserMapper.findById(userId);
            if (currentUser == null) {
                return R.error("用户不存在");
            }

            // 只允许家长提交（与 ParentController 一致：userType=01）
            if (!"01".equals(currentUser.getUserType())) {
                return R.error("只有家长可以提交留言");
            }

            String content = request.get("content") != null ? String.valueOf(request.get("content")).trim() : "";
            String title = request.get("title") != null ? String.valueOf(request.get("title")).trim() : null;

            if (content.isEmpty()) {
                return R.error("留言内容不能为空");
            }

            // 6小时仅允许发送一次（仅当上一条未回复时才限制；若已回复则可立即再次留言）
            FeedbackMessage latest = feedbackMessageMapper.findLatestByUserId(userId);
            if (latest != null && latest.getCreateTime() != null && latest.getStatus() != null && latest.getStatus() == 0) {
                long now = System.currentTimeMillis();
                long last = latest.getCreateTime().getTime();
                long diffMs = now - last;
                long limitMs = 6L * 60L * 60L * 1000L;
                if (diffMs < limitMs) {
                    long remainMin = (limitMs - diffMs + 59999) / 60000;
                    return R.error("6小时内仅允许发送一次留言，请在" + remainMin + "分钟后再试");
                }
            }

            FeedbackMessage msg = new FeedbackMessage();
            msg.setUserId(userId);
            msg.setTitle(title);
            msg.setContent(content);
            msg.setStatus(0);
            msg.setCreateTime(new Date());

            feedbackMessageMapper.insert(msg);

            Map<String, Object> data = new HashMap<>();
            data.put("id", msg.getId());
            data.put("createTime", msg.getCreateTime());

            return R.ok("提交成功").data(data);
        } catch (Exception e) {
            logger.error("提交留言失败", e);
            return R.error("提交留言失败: " + e.getMessage());
        }
    }

    @GetMapping("/messages")
    public R listMine(HttpServletRequest httpRequest) {
        try {
            Long userId = getLoginUserId(httpRequest);
            if (userId == null) {
                return R.error("用户未登录");
            }

            SysUser currentUser = sysUserMapper.findById(userId);
            if (currentUser == null) {
                return R.error("用户不存在");
            }

            if (!"01".equals(currentUser.getUserType())) {
                return R.error("只有家长可以查看留言");
            }

            List<FeedbackMessage> list = feedbackMessageMapper.findByUserId(userId);
            return R.ok("获取成功").data(Collections.singletonMap("items", list));
        } catch (Exception e) {
            logger.error("获取留言失败", e);
            return R.error("获取留言失败: " + e.getMessage());
        }
    }
//JWT身份验证（第115-125行）：使用JWT Token进行无状态身份验证，每次请求携带Authorization头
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
