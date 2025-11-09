package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.entity.SysRolePermission;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.mapper.SysRolePermissionMapper;
import com.childenglish.controller.CaptchaController;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.PasswordEncoderUtil;
import com.childenglish.utils.R;
import com.childenglish.utils.SecurityAuditLogger;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class LoginController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CaptchaController captchaController;

    /**
     * 处理GET请求到/login端点（用于直接访问时提供提示）
     */
    @GetMapping("/login")
    public R loginGet() {
        return R.error("请使用POST方法提交登录请求。此端点仅支持POST方法。");
    }

    /**
     * 获取CSRF Token（备选端点，如果/api/csrf-token不可用）
     * CSRFFilter会自动将X-CSRF-TOKEN添加到响应头中
     */
    @GetMapping("/csrf-token")
    public R getCsrfToken() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "CSRF token已添加到响应头 X-CSRF-TOKEN 中");
        data.put("code", 200);
        return R.ok("CSRF Token获取成功").data(data);
    }

    @PostMapping("/login")
    public R login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest, HttpSession session) {
        String ipAddress = SecurityAuditLogger.getClientIp(httpRequest);
        String userAgent = SecurityAuditLogger.getUserAgent(httpRequest);
        
        try {
            System.out.println("登录请求: " + request.getUsername());
            
            // 验证验证码
            if (request.getCaptcha() == null || request.getCaptcha().trim().isEmpty()) {
                return R.error("验证码不能为空");
            }
            
            if (!captchaController.verifyCaptchaFromSession(session, request.getCaptcha())) {
                SecurityAuditLogger.logLogin(request.getUsername(), false, ipAddress, userAgent);
                return R.error("验证码错误或已过期");
            }

            // 从数据库查找用户（包含角色信息）
            SysUser user = sysUserMapper.findByUsername(request.getUsername());
            System.out.println("查询到的用户: " + (user != null ? user.getUsername() : "null"));
            System.out.println("用户角色: " + (user != null ? user.getRole() : "null"));

            if (user == null) {
                System.out.println("登录失败: 用户不存在");
                // 记录登录失败日志
                SecurityAuditLogger.logLogin(request.getUsername(), false, ipAddress, userAgent);
                return R.error("用户名或密码错误");
            }

            // 使用BCrypt验证密码
            boolean passwordMatches;
            if (PasswordEncoderUtil.isBCryptFormat(user.getPassword())) {
                // BCrypt格式密码
                passwordMatches = PasswordEncoderUtil.matches(request.getPassword(), user.getPassword());
            } else {
                // 兼容旧密码（迁移期间）
                passwordMatches = user.getPassword().equals(request.getPassword());
                // 如果是旧密码且验证成功，自动升级为BCrypt
                if (passwordMatches) {
                    String encodedPassword = PasswordEncoderUtil.encode(request.getPassword());
                    user.setPassword(encodedPassword);
                    sysUserMapper.updatePassword(user.getId(), encodedPassword);
                    System.out.println("密码已自动升级为BCrypt格式");
                }
            }

            if (passwordMatches) {
                // 生成JWT Token
                String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
                
                // 登录成功，返回用户信息和token
                Map<String, Object> data = new HashMap<>();
                data.put("user", user);
                data.put("token", token);

                System.out.println("登录成功: " + user.getUsername() + " - 角色: " + user.getRole());
                
                // 记录登录成功日志
                SecurityAuditLogger.logLogin(user.getUsername(), true, ipAddress, userAgent);
                
                return R.ok("登录成功").data(data);
            } else {
                System.out.println("登录失败: 用户名或密码错误");
                // 记录登录失败日志
                SecurityAuditLogger.logLogin(request.getUsername(), false, ipAddress, userAgent);
                return R.error("用户名或密码错误");
            }
        } catch (Exception e) {
            System.out.println("登录异常: " + e.getMessage());
            e.printStackTrace();
            // 记录登录异常日志
            SecurityAuditLogger.logLogin(request.getUsername(), false, ipAddress, userAgent);
            return R.error("登录失败: " + e.getMessage());
        }
    }

    @GetMapping("/user/info")
    public R getUserInfo() {
        try {
            Subject subject = SecurityUtils.getSubject();
            if (subject.isAuthenticated()) {
                SysUser currentUser = (SysUser) subject.getPrincipal();
                Map<String, Object> data = new HashMap<>();
                data.put("user", currentUser);
                return R.ok().data(data);
            } else {
                return R.error("用户未登录");
            }
        } catch (Exception e) {
            System.err.println("获取用户信息失败: " + e.getMessage());
            return R.error("获取用户信息失败");
        }
    }

    /**
     * 获取当前用户权限列表 - 修改为支持根据用户ID查询
     */
    @GetMapping("/user/permissions")
    public R getUserPermissions(@RequestParam(required = false) Long userId) {
        try {
            Long targetUserId = userId;

            // 如果没有提供userId，尝试从Shiro会话获取当前用户
            if (targetUserId == null) {
                Subject subject = SecurityUtils.getSubject();
                if (subject.isAuthenticated()) {
                    SysUser currentUser = (SysUser) subject.getPrincipal();
                    targetUserId = currentUser.getId();
                }
            }

            if (targetUserId == null) {
                return R.error("无法确定用户ID");
            }

            System.out.println("获取用户权限，用户ID: " + targetUserId);

            // 从数据库查询用户权限
            List<SysRolePermission> permissions = sysRolePermissionMapper.findByUserId(targetUserId);
            List<String> permissionCodes = permissions.stream()
                    .map(SysRolePermission::getPermissionCode)
                    .filter(code -> code != null && !code.trim().isEmpty())
                    .collect(Collectors.toList());

            Map<String, Object> data = new HashMap<>();
            data.put("permissions", permissionCodes);
            data.put("userId", targetUserId);

            System.out.println("用户 " + targetUserId + " 的权限: " + permissionCodes);

            return R.ok("获取权限成功").data(data);

        } catch (Exception e) {
            System.err.println("获取用户权限失败: " + e.getMessage());
            e.printStackTrace();
            return R.error("获取权限失败: " + e.getMessage());
        }
    }

    // 登录请求对象
    public static class LoginRequest {
        @javax.validation.constraints.NotBlank(message = "用户名不能为空")
        private String username;

        @javax.validation.constraints.NotBlank(message = "密码不能为空")
        private String password;

        private String captcha; // 验证码

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getCaptcha() { return captcha; }
        public void setCaptcha(String captcha) { this.captcha = captcha; }
    }
}