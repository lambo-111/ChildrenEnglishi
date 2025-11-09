package com.childenglish.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 用于生成和验证JWT Token
 */
@Component
public class JwtUtil {

    @Value("${app.security.jwt.secret:ChildEnglishPlatform2024SecretKey!@#$%^&*()}")
    private String secret;

    @Value("${app.security.jwt.expiration:86400000}")
    private Long expiration; // 默认24小时

    /**
     * 获取安全的密钥
     * 确保密钥长度至少为256位（32字节），对于HS512最好使用64字节（512位）
     * 使用SHA-512哈希确保密钥长度符合要求
     */
    private SecretKey getSecretKey() {
        try {
            byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
            
            // 如果密钥长度不足64字节（512位），使用SHA-512扩展
            if (keyBytes.length < 64) {
                MessageDigest digest = MessageDigest.getInstance("SHA-512");
                // 使用原始密钥和固定盐值进行哈希，SHA-512输出正好是64字节
                byte[] hash = digest.digest((secret + "ChildEnglishPlatform2024JWTSecretKeyExtension").getBytes(StandardCharsets.UTF_8));
                
                // SHA-512输出正好是64字节，直接使用
                return Keys.hmacShaKeyFor(hash);
            } else {
                // 如果密钥已经足够长，使用前64字节
                int length = Math.min(keyBytes.length, 64);
                byte[] finalKey = new byte[length];
                System.arraycopy(keyBytes, 0, finalKey, 0, length);
                // 如果还是不够64字节，用SHA-512扩展
                if (length < 64) {
                    MessageDigest digest = MessageDigest.getInstance("SHA-512");
                    byte[] hash = digest.digest((secret + "ChildEnglishPlatform2024JWTSecretKeyExtension").getBytes(StandardCharsets.UTF_8));
                    return Keys.hmacShaKeyFor(hash);
                }
                return Keys.hmacShaKeyFor(finalKey);
            }
        } catch (Exception e) {
            // 如果出错，使用默认的安全密钥生成方法
            return Keys.secretKeyFor(SignatureAlgorithm.HS512);
        }
    }

    /**
     * 生成JWT Token
     */
    public String generateToken(Long userId, String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);
        return generateToken(claims, username);
    }

    /**
     * 生成JWT Token（带自定义claims）
     */
    private String generateToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        SecretKey key = getSecretKey();

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 从Token中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            Object userId = claims.get("userId");
            if (userId instanceof Integer) {
                return ((Integer) userId).longValue();
            } else if (userId instanceof Long) {
                return (Long) userId;
            }
        }
        return null;
    }

    /**
     * 从Token中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * 从Token中获取角色
     */
    public String getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? (String) claims.get("role") : null;
    }

    /**
     * 从Token中获取Claims
     */
    private Claims getClaimsFromToken(String token) {
        try {
            SecretKey key = getSecretKey();
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * 验证Token是否有效
     */
    public boolean validateToken(String token) {
        try {
            SecretKey key = getSecretKey();
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 检查Token是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims != null) {
                Date expiration = claims.getExpiration();
                return expiration.before(new Date());
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 刷新Token
     */
    public String refreshToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            Long userId = getUserIdFromToken(token);
            String username = getUsernameFromToken(token);
            String role = getRoleFromToken(token);
            return generateToken(userId, username, role);
        }
        return null;
    }
}

