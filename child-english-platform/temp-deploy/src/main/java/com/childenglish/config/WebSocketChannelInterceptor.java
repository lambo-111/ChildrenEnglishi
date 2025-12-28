package com.childenglish.config;

import com.childenglish.entity.SysUser;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionConnectedEvent;

import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * WebSocket Channel拦截器
 * 用于在连接时设置Principal，使convertAndSendToUser能够正确工作
 */
public class WebSocketChannelInterceptor implements ChannelInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketChannelInterceptor.class);

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        
        if (accessor != null) {
            StompCommand command = accessor.getCommand();
            
            // 在CONNECT和SUBSCRIBE命令时，从会话属性或Shiro Subject中获取用户信息并设置Principal
            if (StompCommand.CONNECT.equals(command) || StompCommand.SUBSCRIBE.equals(command) || StompCommand.SEND.equals(command)) {
                // 如果还没有设置Principal，尝试获取用户信息
                if (accessor.getUser() == null) {
                    SysUser user = null;
                    
                    // 方法1：从WebSocket会话属性中获取
                    Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
                    if (sessionAttributes != null) {
                        Object userObj = sessionAttributes.get("user");
                        if (userObj instanceof SysUser) {
                            user = (SysUser) userObj;
                            logger.debug("从WebSocket会话属性获取用户: userId={}", user.getId());
                        }
                    }
                    
                    // 方法2：如果会话属性中没有，尝试从Shiro Subject获取（可能失败，因为WebSocket线程中Shiro可能不可用）
                    if (user == null) {
                        try {
                            Subject subject = SecurityUtils.getSubject();
                            if (subject != null && subject.isAuthenticated()) {
                                Object principal = subject.getPrincipal();
                                if (principal instanceof SysUser) {
                                    user = (SysUser) principal;
                                    logger.debug("从Shiro Subject获取用户: userId={}", user.getId());
                                    // 将用户信息保存到会话属性中，以便后续使用
                                    if (sessionAttributes != null) {
                                        sessionAttributes.put("user", user);
                                        sessionAttributes.put("userId", user.getId());
                                    }
                                }
                            }
                        } catch (Exception e) {
                            // 在WebSocket线程中，Shiro SecurityManager可能不可用，这是正常的
                            logger.debug("从Shiro Subject获取用户失败（这在WebSocket线程中是正常的）: {}", e.getMessage());
                        }
                    }
                    
                    // 如果找到了用户，设置Principal
                    if (user != null) {
                        WebSocketPrincipal principal = new WebSocketPrincipal(user.getId().toString(), user.getId());
                        accessor.setUser(principal);
                        logger.info("WebSocket {} 时设置Principal: userId={}, username={}, principalName={}", 
                                command, user.getId(), user.getUsername(), principal.getName());
                    } else {
                        logger.warn("WebSocket {} 时无法获取用户信息: sessionAttributes={}", 
                                command, sessionAttributes);
                    }
                } else {
                    // Principal已设置，记录日志
                    logger.debug("WebSocket {} 时Principal已存在: {}", command, accessor.getUser().getName());
                }
            }
        }
        
        return message;
    }
}

