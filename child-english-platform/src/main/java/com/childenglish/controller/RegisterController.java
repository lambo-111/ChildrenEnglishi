package com.childenglish.controller;


import com.childenglish.entity.ParentChildRelation;
import com.childenglish.entity.SysUser;
import com.childenglish.mapper.ParentChildRelationMapper;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class RegisterController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ParentChildRelationMapper parentChildRelationMapper;
    @GetMapping("/hello") // ✅ 明确支持 GET
    public String hello() {
        return "Hello from RegisterController";
    }
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    /**
     * 检查用户名是否可用
     * 修复路径重复问题：@GetMapping("/check-username")
     */
    @GetMapping("/check-username")
    public R checkUsername(@RequestParam String username) {
        SysUser user = sysUserMapper.findByUsername(username);
        return user == null ? R.ok("用户名可用") : R.error("用户名已存在");
    }

    /**
     * 用户注册主接口
     */
    @PostMapping("/register")
    @Transactional
    public R register(@RequestBody RegisterRequest request) {
        try {
            // 参数校验
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return R.error("用户名不能为空");
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return R.error("密码不能为空");
            }
            if (!request.getPassword().equals(request.getConfirmPassword())) {
                return R.error("两次密码输入不一致");
            }
            if (request.getRole() == null) {
                return R.error("角色不能为空");
            }

            // 用户名重复检查
            SysUser existingUser = sysUserMapper.findByUsername(request.getUsername());
            if (existingUser != null) {
                return R.error("用户名已存在");
            }

            // 构造用户对象
            SysUser user = new SysUser();
            user.setUsername(request.getUsername());
            user.setPassword(request.getPassword()); // 实际项目应加密
            user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
            user.setRole(request.getRole());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setCreatedTime(LocalDateTime.now());
            user.setUserType(mapRoleToUserType(request.getRole()));

            // 入库
            int result = sysUserMapper.insert(user);
            if (result <= 0) {
                return R.error("用户注册失败");
            }

            // 如果是家长注册儿童，走子流程
            if ("child".equals(request.getRole()) && request.getParentId() != null) {
                return registerChildAndBindParent(user, request.getParentId(), request);
            }

            // 家长注册：提示继续注册儿童
            if ("parent".equals(request.getRole())) {
                Map<String, Object> data = new HashMap<>();
                data.put("user", user);
                data.put("nextStep", "register_child");
                data.put("message", "家长注册成功，请继续注册儿童账户");
                return R.ok("注册成功").data(data);
            }

            // 管理员 / 老师直接返回
            Map<String, Object> data = new HashMap<>();
            data.put("user", user);
            data.put("token", "mock-token-" + UUID.randomUUID());
            return R.ok("注册成功").data(data);

        } catch (Exception e) {
            return R.error("注册失败: " + e.getMessage());
        }
    }

    /**
     * 获取班级列表
     */
    @GetMapping("/classes")
    public R getClasses() {
        try {
            Map<String, Object> classes = new HashMap<>();
            classes.put("classes", new String[]{
                    "启蒙班（3-4岁）", "基础班（5-6岁）", "进阶班（7-8岁）", "提高班（9-10岁）"
            });
            return R.ok("获取班级列表成功").data(classes);
        } catch (Exception e) {
            return R.error("获取班级列表失败: " + e.getMessage());
        }
    }

    // ===== 私有方法 =====

    private R registerChildAndBindParent(SysUser childUser, Long parentId, RegisterRequest request) {
        try {
            SysUser parent = sysUserMapper.findById(parentId);
            if (parent == null) {
                return R.error("家长用户不存在");
            }

            ParentChildRelation relation = new ParentChildRelation();
            relation.setParentId(parentId);
            relation.setChildId(childUser.getId());
            relation.setCreateTime(LocalDateTime.now());

            int relationResult = parentChildRelationMapper.insert(relation);
            if (relationResult <= 0) {
                return R.error("绑定家长失败");
            }

            String assignedClass = assignClassByAge(request.getChildAge());

            Map<String, Object> childInfo = new HashMap<>();
            childInfo.put("age", request.getChildAge());
            childInfo.put("englishLevel", request.getEnglishLevel());
            childInfo.put("interests", request.getInterests());

            Map<String, Object> data = new HashMap<>();
            data.put("user", childUser);
            data.put("parent", parent);
            data.put("assignedClass", assignedClass);
            data.put("childInfo", childInfo);
            data.put("token", "mock-token-" + UUID.randomUUID());

            return R.ok("儿童注册成功").data(data);

        } catch (Exception e) {
            return R.error("儿童注册失败: " + e.getMessage());
        }
    }

    private String assignClassByAge(Integer age) {
        if (age == null) return "启蒙班";
        if (age <= 4) return "启蒙班";
        if (age <= 6) return "基础班";
        if (age <= 8) return "进阶班";
        return "提高班";
    }

    private String mapRoleToUserType(String role) {
        switch (role) {
            case "admin": return "00";
            case "parent": return "01";
            case "child": return "02";
            case "teacher": return "03";
            default: return "02";
        }
    }
}