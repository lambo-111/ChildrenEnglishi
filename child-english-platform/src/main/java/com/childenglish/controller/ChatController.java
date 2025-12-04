package com.childenglish.controller;

import com.childenglish.service.ChatService;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 聊天API控制器 - 提供AI智能回复建议功能
 * 用于老师和家长联系功能
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    
    @Autowired
    private ChatService chatService;
    
    /**
     * 生成智能回复建议
     * 
     * @param request 请求参数
     *   - message: 用户消息（必填）
     *   - history: 聊天历史（可选）
     *   - role: 角色，teacher或parent（可选，默认teacher）
     * @return AI生成的回复建议
     */
    @PostMapping("/suggest")
    public R<String> suggestReply(@RequestBody Map<String, String> request) {
        try {
            String userMessage = request.get("message");
            String chatHistory = request.get("history");
            String role = request.get("role");
            
            // 参数验证
            if (userMessage == null || userMessage.trim().isEmpty()) {
                return R.<String>error("消息内容不能为空");
            }
            
            // 默认角色为teacher
            if (role == null || role.trim().isEmpty()) {
                role = "teacher";
            }
            
            // 验证角色
            if (!"teacher".equals(role) && !"parent".equals(role)) {
                return R.<String>error("角色参数错误，必须是teacher或parent");
            }
            
            logger.info("收到AI回复建议请求 - 角色: {}, 消息长度: {}", role, userMessage.length());
            
            // 调用AI服务生成回复
            String suggestion = chatService.generateReply(userMessage, chatHistory, role);
            
            if (suggestion == null || suggestion.trim().isEmpty()) {
                logger.warn("AI服务未返回有效回复");
                return R.<String>error("生成回复失败，请稍后重试或检查AI服务配置");
            }
            
            logger.info("成功生成AI回复建议，长度: {}", suggestion.length());
            return R.<String>ok("生成成功").data(suggestion);
            
        } catch (Exception e) {
            logger.error("生成AI回复建议失败", e);
            return R.<String>error("生成回复失败: " + e.getMessage());
        }
    }
    
    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public R<String> health() {
        return R.<String>ok("聊天服务正常");
    }
}

