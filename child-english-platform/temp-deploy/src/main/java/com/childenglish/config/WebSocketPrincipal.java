package com.childenglish.config;

import java.security.Principal;

/**
 * WebSocket Principal实现
 * 用于Spring WebSocket的用户识别
 */
public class WebSocketPrincipal implements Principal {
    
    private final String name;
    private final Long userId;
    
    public WebSocketPrincipal(String name, Long userId) {
        this.name = name;
        this.userId = userId;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        WebSocketPrincipal that = (WebSocketPrincipal) obj;
        return userId != null ? userId.equals(that.userId) : that.userId == null;
    }
    
    @Override
    public int hashCode() {
        return userId != null ? userId.hashCode() : 0;
    }
}

