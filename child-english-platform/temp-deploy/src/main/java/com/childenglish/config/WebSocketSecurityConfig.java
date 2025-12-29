package com.childenglish.config;

import com.childenglish.entity.SysUser;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * WebSocket握手拦截器，用于验证用户身份
 */
public class WebSocketSecurityConfig implements HandshakeInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketSecurityConfig.class);

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
            HttpSession session = servletRequest.getServletRequest().getSession(false);
            
            logger.debug("WebSocket握手开始: sessionId={}, sessionExists={}", 
                    session != null ? session.getId() : "null", session != null);
            
            if (session != null) {
                try {
                    String sessionId = session.getId();
                    logger.info("WebSocket握手: 获取到HTTP Session, sessionId={}, sessionAttributes={}", 
                            sessionId, getSessionAttributeNames(session));
                    
                    // 方法1：从HTTP Session中获取用户信息（优先使用，因为WebSocket线程中Shiro可能不可用）
                    Object userObj = session.getAttribute("currentUser");
                    if (userObj instanceof SysUser) {
                        SysUser user = (SysUser) userObj;
                        // 将用户信息存储到WebSocket会话属性中
                        attributes.put("user", user);
                        attributes.put("userId", user.getId());
                        logger.info("✅ WebSocket握手成功（从HTTP Session）: userId={}, username={}, sessionId={}", 
                                user.getId(), user.getUsername(), sessionId);
                        return true;
                    } else {
                        logger.warn("❌ WebSocket握手: HTTP Session中currentUser属性不存在或类型不正确: userObj={}, sessionId={}", 
                                userObj != null ? userObj.getClass().getName() : "null", sessionId);
                    }
                    
                    // 方法2：如果HTTP Session中没有，尝试从Shiro Subject获取（向后兼容）
                    try {
                        Subject subject = SecurityUtils.getSubject();
                        if (subject != null && subject.isAuthenticated()) {
                            Object principal = subject.getPrincipal();
                            if (principal instanceof SysUser) {
                                SysUser user = (SysUser) principal;
                                // 将用户信息存储到WebSocket会话属性中
                                attributes.put("user", user);
                                attributes.put("userId", user.getId());
                                // 同时保存到HTTP Session，以便后续使用
                                session.setAttribute("currentUser", user);
                                session.setAttribute("userId", user.getId());
                                logger.info("WebSocket握手成功（从Shiro Subject）: userId={}, username={}, sessionId={}", 
                                        user.getId(), user.getUsername(), session.getId());
                                return true;
                            }
                        }
                    } catch (Exception shiroEx) {
                        logger.debug("从Shiro Subject获取用户失败（这在WebSocket线程中是正常的）: {}", shiroEx.getMessage());
                    }
                    
                    logger.warn("WebSocket握手: HTTP Session中未找到用户信息: sessionId={}, sessionAttributes={}", 
                            session.getId(), getSessionAttributeNames(session));
                } catch (Exception e) {
                    // 如果获取用户失败，记录日志但不阻止连接（允许后续验证）
                    logger.error("WebSocket握手时获取用户信息失败: {}", e.getMessage(), e);
                }
            } else {
                logger.warn("WebSocket握手: HttpSession为null");
            }
        } else {
            logger.warn("WebSocket握手: 请求不是ServletServerHttpRequest类型");
        }
        
        // 允许连接，但会在消息处理时验证
        logger.info("WebSocket握手: 允许连接，但用户信息未设置，将在消息处理时验证");
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            logger.error("WebSocket握手后发生异常: {}", exception.getMessage(), exception);
        } else {
            logger.debug("WebSocket握手完成");
        }
    }
    
    /**
     * 获取Session属性名称列表（用于调试）
     */
    private String getSessionAttributeNames(HttpSession session) {
        try {
            java.util.Enumeration<String> attributeNames = session.getAttributeNames();
            java.util.ArrayList<String> names = new java.util.ArrayList<>();
            while (attributeNames.hasMoreElements()) {
                names.add(attributeNames.nextElement());
            }
            return names.toString();
        } catch (Exception e) {
            return "无法获取属性名称: " + e.getMessage();
        }
    }
}

