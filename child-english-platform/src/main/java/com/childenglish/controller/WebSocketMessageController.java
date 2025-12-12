package com.childenglish.controller;

import com.childenglish.entity.Message;
import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Controller
public class WebSocketMessageController {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketMessageController.class);

    @Autowired
    private MessageService messageService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private com.childenglish.service.OnlineUserService onlineUserService;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 发送消息
     * 客户端发送到: /app/message/send
     * 服务器推送到: /user/{receiverId}/queue/messages
     */
    @MessageMapping("/message/send")
    public void sendMessage(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        try {
            logger.debug("收到WebSocket消息: payload={}, sessionId={}, sessionAttributes={}", 
                    payload, 
                    headerAccessor != null ? headerAccessor.getSessionId() : "null",
                    headerAccessor != null ? headerAccessor.getSessionAttributes() : "null");
            
            // 优先从payload中获取senderId（前端必须提供，用于解决同一浏览器多账号登录的session混淆问题）
            Long senderIdFromPayload = null;
            if (payload.containsKey("senderId")) {
                try {
                    senderIdFromPayload = Long.parseLong(payload.get("senderId").toString());
                    logger.debug("✅ 从payload获取senderId: {}", senderIdFromPayload);
                } catch (Exception e) {
                    logger.warn("从payload解析senderId失败: {}", e.getMessage());
                }
            }
            
            // 从WebSocket会话属性中获取用户信息（在握手时设置，可能因为session混淆而不准确）
            SysUser currentUser = getCurrentUserFromSession(headerAccessor);
            
            // 优先使用payload中的senderId（解决同一浏览器多账号登录的session混淆问题）
            // 如果payload中有senderId，优先使用它从数据库查询用户，而不是依赖可能混淆的session
            if (senderIdFromPayload != null) {
                // 如果session中的用户ID与payload中的senderId不一致，或者session中没有用户，使用payload中的senderId
                if (currentUser == null || !senderIdFromPayload.equals(currentUser.getId())) {
                    if (currentUser != null) {
                        logger.warn("⚠️ Session混淆检测：payload中的senderId={}与session中的userId={}不一致, sessionId={}", 
                                senderIdFromPayload, currentUser.getId(), 
                                headerAccessor != null ? headerAccessor.getSessionId() : "null");
                        logger.debug("🔄 使用payload中的senderId从数据库查询用户（解决同一浏览器多账号登录的session混淆）: userId={}", senderIdFromPayload);
                    } else {
                        logger.debug("🔄 Session中无用户信息，使用payload中的senderId从数据库查询用户: userId={}", senderIdFromPayload);
                    }
                    
                    // 从数据库查询用户
                    try {
                        SysUser userFromDb = sysUserMapper.findById(senderIdFromPayload);
                        if (userFromDb != null) {
                            logger.debug("✅ 从数据库查询到用户: userId={}, username={}", userFromDb.getId(), userFromDb.getUsername());
                            currentUser = userFromDb;
                            // 更新WebSocket会话属性（但不覆盖HTTP Session，因为可能还有其他标签页在使用）
                            if (headerAccessor != null && headerAccessor.getSessionAttributes() != null) {
                                headerAccessor.getSessionAttributes().put("user", currentUser);
                                headerAccessor.getSessionAttributes().put("userId", currentUser.getId());
                            }
                        } else {
                            logger.error("❌ 从数据库查询用户失败: userId={}不存在", senderIdFromPayload);
                        }
                    } catch (Exception e) {
                        logger.error("❌ 从数据库查询用户异常: userId={}, error={}", senderIdFromPayload, e.getMessage(), e);
                    }
                } else {
                    logger.debug("✅ Session中的用户ID与payload中的senderId一致: userId={}", senderIdFromPayload);
                }
            } else {
                // 如果payload中没有senderId，记录警告（前端应该总是提供senderId）
                logger.warn("⚠️ payload中未提供senderId，依赖session中的用户信息（可能不准确）");
            }
            
            if (currentUser == null) {
                logger.warn("WebSocket消息发送失败: 用户未登录, sessionId={}, sessionAttributes={}", 
                        headerAccessor != null ? headerAccessor.getSessionId() : "null",
                        headerAccessor != null ? headerAccessor.getSessionAttributes() : "null");
                Map<String, Object> error = new HashMap<>();
                error.put("type", "error");
                error.put("message", "用户未登录");
                // 尝试从headerAccessor获取用户ID
                String userId = headerAccessor != null && headerAccessor.getUser() != null ? 
                    headerAccessor.getUser().getName() : "unknown";
                messagingTemplate.convertAndSendToUser(userId, "/queue/messages", error);
                return;
            }

            logger.debug("当前发送用户: userId={}, username={}, sessionId={}", 
                    currentUser.getId(), currentUser.getUsername(),
                    headerAccessor != null ? headerAccessor.getSessionId() : "null");

            Long receiverId = Long.parseLong(payload.get("receiverId").toString());
            String content = (String) payload.get("content");
            String messageType = payload.containsKey("messageType") ? 
                    (String) payload.get("messageType") : "text";
            
            // 处理附件：如果payload中是对象，转换为JSON字符串；如果已经是字符串，直接使用
            String attachments = null;
            if (payload.containsKey("attachments")) {
                Object attachmentsObj = payload.get("attachments");
                if (attachmentsObj != null) {
                    if (attachmentsObj instanceof String) {
                        attachments = (String) attachmentsObj;
                    } else {
                        // 如果是对象，转换为JSON字符串
                        try {
                            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                            attachments = objectMapper.writeValueAsString(attachmentsObj);
                            logger.debug("附件对象已转换为JSON字符串: attachments={}", attachments);
                        } catch (Exception e) {
                            logger.error("转换附件对象为JSON失败: {}", e.getMessage(), e);
                        }
                    }
                }
            }

            logger.debug("消息详情: receiverId={}, content={}, messageType={}, senderId={}, senderUsername={}, sessionId={}, hasAttachments={}", 
                    receiverId, content, messageType, currentUser.getId(), currentUser.getUsername(),
                    headerAccessor != null ? headerAccessor.getSessionId() : "null",
                    attachments != null && !attachments.isEmpty());

            // 验证receiverId是否有效
            if (receiverId == null || receiverId.equals(currentUser.getId())) {
                logger.error("❌ 无效的receiverId: receiverId={}, senderId={}, senderUsername={}, 不能发送消息给自己！sessionId={}, sessionAttributes={}", 
                        receiverId, currentUser.getId(), currentUser.getUsername(),
                        headerAccessor != null ? headerAccessor.getSessionId() : "null",
                        headerAccessor != null ? headerAccessor.getSessionAttributes() : "null");
                Map<String, Object> error = new HashMap<>();
                error.put("type", "error");
                error.put("message", "无效的接收者ID，不能发送消息给自己");
                messagingTemplate.convertAndSendToUser(
                        currentUser.getId().toString(),
                        "/queue/messages",
                        error
                );
                return;
            }

            logger.debug("准备发送消息: senderId={}, receiverId={}, content={}, messageType={}, hasAttachments={}", 
                    currentUser.getId(), receiverId, content, messageType, 
                    attachments != null && !attachments.isEmpty());

            // 保存消息到数据库
            Message message = messageService.sendMessage(
                    currentUser.getId(), receiverId, content, messageType, attachments);
            
            logger.debug("消息已保存到数据库: messageId={}, hasAttachments={}", 
                    message.getId(), message.getAttachments() != null && !message.getAttachments().isEmpty());

            // 检查接收方是否在线
            int receiverSessionCount = onlineUserService.getUserSessionCount(receiverId);
            boolean receiverIsOnline = receiverSessionCount > 0;
            
            logger.debug("接收方在线状态: receiverId={}, isOnline={}, sessionCount={}", 
                    receiverId, receiverIsOnline, receiverSessionCount);

            // 构建消息响应
            Map<String, Object> response = new HashMap<>();
            response.put("type", "message");
            response.put("messageId", message.getId());
            response.put("senderId", currentUser.getId());
            response.put("receiverId", receiverId);
            response.put("content", content);
            response.put("messageType", messageType);
            response.put("createTime", message.getCreateTime().getTime());
            response.put("readStatus", message.getReadStatus()); // 0=未读, 1=已读
            
            // 处理附件：如果attachments是JSON字符串，解析为对象；如果是对象，直接使用
            if (attachments != null && !attachments.isEmpty()) {
                try {
                    // 尝试解析JSON字符串
                    com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    Object attachmentsObj = objectMapper.readValue(attachments, Object.class);
                    response.put("attachments", attachmentsObj);
                    logger.debug("附件信息已添加到响应: messageId={}, attachments={}", message.getId(), attachments);
                } catch (Exception e) {
                    // 如果解析失败，直接使用字符串
                    logger.warn("解析附件JSON失败，使用原始字符串: messageId={}, error={}", message.getId(), e.getMessage());
                    response.put("attachments", attachments);
                }
            }

            // 如果接收方在线，尝试通过WebSocket实时推送
            if (receiverIsOnline) {
                String receiverIdStr = receiverId.toString();
                logger.debug("接收方在线，尝试通过WebSocket推送消息: receiverId={}, messageId={}, destination=/user/{}/queue/messages", 
                        receiverId, message.getId(), receiverIdStr);
                try {
                    messagingTemplate.convertAndSendToUser(
                            receiverIdStr,
                            "/queue/messages",
                            response
                    );
                    logger.debug("✅ 消息已通过WebSocket推送给在线用户: receiverId={}, messageId={}", 
                            receiverId, message.getId());
                } catch (org.springframework.messaging.MessagingException e) {
                    logger.warn("⚠️ WebSocket消息推送异常（消息已保存到数据库，接收方登录后可查看）: receiverId={}, error={}", 
                            receiverIdStr, e.getMessage());
                    // WebSocket推送失败不影响，消息已保存到数据库，接收方登录后可以查看
                } catch (Exception e) {
                    logger.warn("⚠️ WebSocket推送失败（消息已保存到数据库，接收方登录后可查看）: receiverId={}, error={}", 
                            receiverIdStr, e.getMessage());
                    // WebSocket推送失败不影响，消息已保存到数据库，接收方登录后可以查看
                }
            } else {
                logger.debug("📭 接收方不在线，消息已保存到数据库，等待接收方登录后查看: receiverId={}, messageId={}", 
                        receiverId, message.getId());
                // 接收方不在线，消息已保存到数据库，等接收方登录后可以看到未读消息
            }

            // 返回确认给发送者
            Map<String, Object> ack = new HashMap<>();
            ack.put("type", "ack");
            ack.put("messageId", message.getId());
            ack.put("status", "sent");
            logger.debug("发送确认给发送者: senderId={}, messageId={}", 
                    currentUser.getId(), message.getId());
            messagingTemplate.convertAndSendToUser(
                    currentUser.getId().toString(),
                    "/queue/messages",
                    ack
            );

        } catch (org.springframework.dao.DataAccessException e) {
            logger.error("WebSocket发送消息失败: 数据库异常", e);
            Map<String, Object> error = new HashMap<>();
            error.put("type", "error");
            error.put("message", "发送消息失败，请稍后重试");
            // 发送错误消息给发送者（如果能够获取到用户ID）
            try {
                SysUser currentUser = getCurrentUserFromSession(headerAccessor);
                if (currentUser != null) {
                    messagingTemplate.convertAndSendToUser(
                            currentUser.getId().toString(),
                            "/queue/messages",
                            error
                    );
                }
            } catch (Exception ex) {
                logger.error("发送错误消息失败: {}", ex.getMessage(), ex);
            }
        } catch (org.springframework.messaging.MessagingException e) {
            logger.error("WebSocket发送消息失败: 消息传递异常", e);
            Map<String, Object> error = new HashMap<>();
            error.put("type", "error");
            error.put("message", "连接异常，请刷新页面");
            // 发送错误消息给发送者（如果能够获取到用户ID）
            try {
                SysUser currentUser = getCurrentUserFromSession(headerAccessor);
                if (currentUser != null) {
                    messagingTemplate.convertAndSendToUser(
                            currentUser.getId().toString(),
                            "/queue/messages",
                            error
                    );
                }
            } catch (Exception ex) {
                logger.error("发送错误消息失败: {}", ex.getMessage(), ex);
            }
        } catch (Exception e) {
            logger.error("WebSocket发送消息失败: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("type", "error");
            error.put("message", "发送消息失败: " + e.getMessage());
            // 发送错误消息给发送者（如果能够获取到用户ID）
            try {
                SysUser currentUser = getCurrentUserFromSession(headerAccessor);
                if (currentUser != null) {
                    messagingTemplate.convertAndSendToUser(
                            currentUser.getId().toString(),
                            "/queue/messages",
                            error
                    );
                }
            } catch (Exception ex) {
                logger.error("发送错误消息失败: {}", ex.getMessage(), ex);
            }
        }
    }

    /**
     * 用户上线通知
     */
    @MessageMapping("/user/online")
    public void userOnline(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        try {
            SysUser currentUser = getCurrentUserFromSession(headerAccessor);
            if (currentUser != null) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("type", "user_online");
                notification.put("userId", currentUser.getId());
                notification.put("username", currentUser.getUsername());
                
                // 广播用户上线消息（可以发送给相关联系人）
                messagingTemplate.convertAndSend("/topic/user.online", notification);
            }
        } catch (Exception e) {
            logger.error("用户上线通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 从WebSocket会话属性或HTTP Session中获取当前用户
     * 优先从WebSocket会话属性获取，如果失败则尝试从HTTP Session获取
     */
    private SysUser getCurrentUserFromSession(SimpMessageHeaderAccessor headerAccessor) {
        if (headerAccessor == null) {
            logger.warn("getCurrentUserFromSession: headerAccessor为null");
            return null;
        }
        
        String sessionId = headerAccessor.getSessionId();
        logger.debug("getCurrentUserFromSession: sessionId={}", sessionId);
        
        // 方法1：从WebSocket会话属性中获取（这是最可靠的方式，在握手时设置）
        Map<String, Object> sessionAttributes = headerAccessor.getSessionAttributes();
        if (sessionAttributes != null) {
            Object userObj = sessionAttributes.get("user");
            if (userObj instanceof SysUser) {
                SysUser user = (SysUser) userObj;
                logger.info("✅ 从WebSocket会话属性获取用户: userId={}, username={}, sessionId={}", 
                        user.getId(), user.getUsername(), sessionId);
                return user;
            } else {
                logger.warn("WebSocket会话属性中有user对象，但类型不正确: type={}, sessionId={}", 
                        userObj != null ? userObj.getClass() : "null", sessionId);
            }
        } else {
            logger.warn("WebSocket会话属性为null: sessionId={}", sessionId);
        }
        
        // 方法2：尝试从HTTP Session获取（通过sessionId查找）
        // 注意：在WebSocket消息处理线程中，无法直接访问HttpSession
        // 但我们可以通过sessionId从Redis Session中获取用户信息
        if (sessionId != null) {
            try {
                // 这里可以尝试从Redis Session中获取用户信息
                // 但需要注入SessionRepository，暂时先记录日志
                logger.warn("尝试从HTTP Session获取用户信息: sessionId={} (需要实现从Redis Session获取)", sessionId);
            } catch (Exception e) {
                logger.warn("从HTTP Session获取用户信息失败: sessionId={}, error={}", sessionId, e.getMessage());
            }
        }
        
        // 方法3：从Shiro Subject获取（可能失败，因为WebSocket线程中Shiro可能不可用）
        try {
            org.apache.shiro.subject.Subject subject = org.apache.shiro.SecurityUtils.getSubject();
            if (subject != null && subject.isAuthenticated()) {
                Object principal = subject.getPrincipal();
                if (principal instanceof SysUser) {
                    SysUser user = (SysUser) principal;
                    logger.info("✅ 从Shiro Subject获取用户: userId={}, username={}, sessionId={}", 
                            user.getId(), user.getUsername(), sessionId);
                    // 将用户信息保存到会话属性中，以便后续使用
                    if (sessionAttributes != null) {
                        sessionAttributes.put("user", user);
                        sessionAttributes.put("userId", user.getId());
                    }
                    return user;
                }
            }
        } catch (Exception e) {
            logger.debug("从Shiro Subject获取用户失败（这在WebSocket线程中是正常的）: sessionId={}, error={}", 
                    sessionId, e.getMessage());
        }
        
        // 如果所有方法都失败，记录详细警告
        logger.error("❌ 无法从WebSocket会话获取用户信息: sessionId={}, sessionAttributes={}, sessionAttributesKeys={}", 
                sessionId, 
                sessionAttributes,
                sessionAttributes != null ? sessionAttributes.keySet() : "null");
        return null;
    }
}

