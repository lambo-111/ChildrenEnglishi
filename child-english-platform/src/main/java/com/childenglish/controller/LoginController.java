package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.entity.SysRolePermission;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.mapper.SysRolePermissionMapper;
import com.childenglish.utils.R;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    /**
     * 处理GET请求到/login端点（用于直接访问时提供提示）
     */
    @GetMapping("/login")
    public R loginGet() {
        return R.error("请使用POST方法提交登录请求。此端点仅支持POST方法。");
    }

    @PostMapping("/login")
    public R login(@RequestBody LoginRequest request) {
        try {
            System.out.println("登录请求: " + request.getUsername());

            // 从数据库查找用户（包含角色信息）
            SysUser user = sysUserMapper.findByUsername(request.getUsername());
            System.out.println("查询到的用户: " + (user != null ? user.getUsername() : "null"));
            System.out.println("用户角色: " + (user != null ? user.getRole() : "null"));

            if (user != null && user.getPassword().equals(request.getPassword())) {
                // 登录成功，返回用户信息和token
                Map<String, Object> data = new HashMap<>();
                data.put("user", user);
                data.put("token", "mock-token-" + System.currentTimeMillis());

                System.out.println("登录成功: " + user.getUsername() + " - 角色: " + user.getRole());
                return R.ok("登录成功").data(data);
            } else {
                System.out.println("登录失败: 用户名或密码错误");
                return R.error("用户名或密码错误");
            }
        } catch (Exception e) {
            System.out.println("登录异常: " + e.getMessage());
            e.printStackTrace();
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
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}