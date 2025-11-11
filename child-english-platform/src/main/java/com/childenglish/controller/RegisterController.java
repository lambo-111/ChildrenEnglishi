package com.childenglish.controller;

import com.childenglish.entity.ParentChildRelation;
import com.childenglish.entity.SysClass;
import com.childenglish.entity.SysStudentClass;
import com.childenglish.entity.SysUser;
import com.childenglish.mapper.ParentChildRelationMapper;
import com.childenglish.mapper.SysClassMapper;
import com.childenglish.mapper.SysRoleMapper;
import com.childenglish.mapper.SysStudentClassMapper;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.controller.CaptchaController;
import com.childenglish.utils.DataEncryptionUtils;
import com.childenglish.utils.PasswordEncoderUtil;
import com.childenglish.utils.R;
import com.childenglish.utils.SecurityAuditLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class RegisterController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private ParentChildRelationMapper parentChildRelationMapper;

    @Autowired
    private SysClassMapper sysClassMapper;

    @Autowired
    private SysStudentClassMapper sysStudentClassMapper;

    @Autowired
    private CaptchaController captchaController;

    // 正则表达式常量
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,20}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{8,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern NICKNAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z0-9_]{2,20}$");

    @GetMapping("/hello")
    public String hello() {
        return "Hello from RegisterController";
    }

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    /**
     * 检查用户名是否可用
     */
    @GetMapping("/check-username")
    public R checkUsername(@RequestParam String username) {
        // 用户名格式验证
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return R.error("用户名必须为4-20位字母、数字或下划线");
        }

        SysUser user = sysUserMapper.findByUsername(username);
        return user == null ? R.ok("用户名可用") : R.error("用户名已存在");
    }

    /**
     * 用户注册主接口 - 添加完整数据校验
     */
    @PostMapping("/register")
    @Transactional
    public R register(@Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest, HttpSession session) {
        String ipAddress = SecurityAuditLogger.getClientIp(httpRequest);
        String userAgent = SecurityAuditLogger.getUserAgent(httpRequest);
        try {
            // 验证验证码
            if (request.getCaptcha() == null || request.getCaptcha().trim().isEmpty()) {
                return R.error("验证码不能为空");
            }
            
            if (!captchaController.verifyCaptchaFromSession(session, request.getCaptcha())) {
                SecurityAuditLogger.logRegister(request.getUsername(), request.getRole(), false, ipAddress, userAgent);
                return R.error("验证码错误或已过期");
            }
            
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

            // 用户名格式验证
            if (!USERNAME_PATTERN.matcher(request.getUsername()).matches()) {
                return R.error("用户名必须为4-20位字母、数字或下划线");
            }

            // 密码强度验证
            if (!PASSWORD_PATTERN.matcher(request.getPassword()).matches()) {
                return R.error("密码必须为8-20位，且包含字母和数字");
            }

            // 昵称验证（可选）
            if (request.getNickname() != null && !request.getNickname().trim().isEmpty()) {
                if (!NICKNAME_PATTERN.matcher(request.getNickname()).matches()) {
                    return R.error("昵称必须为2-20位汉字、字母、数字或下划线");
                }
            }

            // 邮箱验证（可选）
            if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
                    return R.error("邮箱格式不正确");
                }
            }

            // 手机号验证（可选）
            if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
                if (!PHONE_PATTERN.matcher(request.getPhone()).matches()) {
                    return R.error("手机号格式不正确");
                }
            }

            // 检查用户名是否已存在
            SysUser existingUser = sysUserMapper.findByUsername(request.getUsername());
            if (existingUser != null) {
                return R.error("用户名已存在");
            }

            // 创建用户
            SysUser user = new SysUser();
            user.setUsername(request.getUsername().trim());
            // 使用BCrypt加密密码
            user.setPassword(PasswordEncoderUtil.encode(request.getPassword()));
            user.setRole(request.getRole());
            user.setNickname(request.getNickname() != null ? request.getNickname().trim() : null);
            
            // 处理邮箱和手机号（加密存储）
            if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                String email = request.getEmail().trim();
                // 如果前端已加密，先解密再加密存储
                try {
                    email = DataEncryptionUtils.decrypt(email);
                } catch (Exception e) {
                    // 如果解密失败，说明是明文，直接使用
                }
                // 加密存储
                user.setEmail(DataEncryptionUtils.encryptSensitiveField(email));
            } else {
                user.setEmail(null);
            }
            
            if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
                String phone = request.getPhone().trim();
                // 如果前端已加密，先解密再加密存储
                try {
                    phone = DataEncryptionUtils.decrypt(phone);
                } catch (Exception e) {
                    // 如果解密失败，说明是明文，直接使用
                }
                // 加密存储
                user.setPhone(DataEncryptionUtils.encryptSensitiveField(phone));
            } else {
                user.setPhone(null);
            }
            
            user.setCreatedTime(LocalDateTime.now());
            
            // 根据角色设置用户类型：00=管理员, 01=家长, 02=幼儿, 03=教师
            String userType = "01"; // 默认为家长
            if ("admin".equals(request.getRole())) {
                userType = "00";
            } else if ("parent".equals(request.getRole())) {
                userType = "01";
            } else if ("child".equals(request.getRole())) {
                userType = "02";
            } else if ("teacher".equals(request.getRole())) {
                userType = "03";
            }
            user.setUserType(userType);

            int result = sysUserMapper.insert(user);
            if (result > 0) {
                // 插入用户角色关联
                Long roleId = sysRoleMapper.findRoleIdByRoleKey(user.getRole());
                if (roleId != null) {
                    int roleResult = sysRoleMapper.insertUserRole(user.getId(), roleId);
                    if (roleResult <= 0) {
                        throw new RuntimeException("分配用户角色失败");
                    }
                } else {
                    throw new RuntimeException("未找到角色: " + user.getRole());
                }

                Map<String, Object> data = new HashMap<>();
                data.put("userId", user.getId());
                data.put("username", user.getUsername());
                data.put("role", user.getRole());
                
                // 记录注册成功日志
                SecurityAuditLogger.logRegister(user.getUsername(), user.getRole(), true, ipAddress, userAgent);
                
                return R.ok("注册成功").data(data);
            } else {
                // 记录注册失败日志
                SecurityAuditLogger.logRegister(request.getUsername(), request.getRole(), false, ipAddress, userAgent);
                return R.error("注册失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 记录注册异常日志
            SecurityAuditLogger.logRegister(request.getUsername(), request.getRole(), false, ipAddress, userAgent);
            return R.error("注册过程中出现错误: " + e.getMessage());
        }
    }

    /**
     * 家长注册儿童账户 - 添加完整数据校验
     */
    @PostMapping("/register-child")
    @Transactional
    public R registerChild(@RequestBody ChildRegisterRequest request) {
        try {
            // 参数校验
            if (request.getParentId() == null) {
                return R.error("家长ID不能为空");
            }
            if (request.getChildUsername() == null || request.getChildUsername().trim().isEmpty()) {
                return R.error("儿童用户名不能为空");
            }
            if (request.getChildPassword() == null || request.getChildPassword().trim().isEmpty()) {
                return R.error("儿童密码不能为空");
            }
            if (!request.getChildPassword().equals(request.getConfirmPassword())) {
                return R.error("两次密码输入不一致");
            }
            if (request.getAge() == null) {
                return R.error("年龄不能为空");
            }
            if (request.getEnglishLevel() == null) {
                return R.error("英语水平不能为空");
            }

            // 儿童用户名格式验证
            if (!USERNAME_PATTERN.matcher(request.getChildUsername()).matches()) {
                return R.error("儿童用户名必须为4-20位字母、数字或下划线");
            }

            // 儿童密码强度验证
            if (!PASSWORD_PATTERN.matcher(request.getChildPassword()).matches()) {
                return R.error("儿童密码必须为8-20位，且包含字母和数字");
            }

            // 年龄验证
            int age = request.getAge();
            if (age < 3 || age > 14) {
                return R.error("年龄必须在3-14岁之间");
            }

            // 兴趣爱好验证（可选）
            if (request.getInterests() != null && request.getInterests().length() > 100) {
                return R.error("兴趣爱好不能超过100个字符");
            }

            // 检查家长是否存在
            SysUser parent = sysUserMapper.findById(request.getParentId());
            if (parent == null) {
                return R.error("家长用户不存在");
            }

            // 检查儿童用户名是否已存在
            SysUser existingChild = sysUserMapper.findByUsername(request.getChildUsername());
            if (existingChild != null) {
                return R.error("儿童用户名已存在");
            }

            // 昵称验证（可选）
            if (request.getChildNickname() != null && !request.getChildNickname().trim().isEmpty()) {
                if (!NICKNAME_PATTERN.matcher(request.getChildNickname()).matches()) {
                    return R.error("儿童昵称必须为2-20位汉字、字母、数字或下划线");
                }
            }

            // 创建儿童用户
            SysUser childUser = new SysUser();
            childUser.setUsername(request.getChildUsername().trim());
            // 使用BCrypt加密密码
            childUser.setPassword(PasswordEncoderUtil.encode(request.getChildPassword()));
            childUser.setRole("child");
            childUser.setUserType("02"); // 02=幼儿
            childUser.setNickname(request.getChildNickname() != null ? request.getChildNickname().trim() : null);
            childUser.setCreatedTime(LocalDateTime.now());

            int childResult = sysUserMapper.insert(childUser);
            if (childResult <= 0) {
                return R.error("创建儿童账户失败");
            }

            // 插入儿童用户角色关联
            Long childRoleId = sysRoleMapper.findRoleIdByRoleKey("child");
            if (childRoleId != null) {
                int childRoleResult = sysRoleMapper.insertUserRole(childUser.getId(), childRoleId);
                if (childRoleResult <= 0) {
                    throw new RuntimeException("分配儿童角色失败");
                }
            } else {
                throw new RuntimeException("未找到儿童角色");
            }

            // 创建亲子关系
            ParentChildRelation relation = new ParentChildRelation();
            relation.setParentId(request.getParentId());
            relation.setChildId(childUser.getId());
            relation.setRelationType("parent");
            relation.setStatus("0");
            relation.setCreateTime(LocalDateTime.now());
            relation.setUpdateTime(LocalDateTime.now());

            int relationResult = parentChildRelationMapper.insert(relation);
            if (relationResult <= 0) {
                throw new RuntimeException("创建亲子关系失败");
            }

            // 根据年龄分配班级
            String ageRange = getAgeRange(request.getAge());
            SysClass assignedClass = sysClassMapper.findAvailableClassByAgeRange(ageRange);
            
            String assignedClassName = "未分配班级";
            Long assignedClassId = null;
            
            if (assignedClass != null) {
                assignedClassId = assignedClass.getClassId();
                assignedClassName = assignedClass.getClassName();
                
                // 创建学生班级关联
                SysStudentClass studentClass = new SysStudentClass();
                studentClass.setStudentId(childUser.getId());
                studentClass.setClassId(assignedClassId);
                studentClass.setJoinTime(LocalDateTime.now());
                studentClass.setStatus("0");
                studentClass.setCreateTime(LocalDateTime.now());
                
                int studentClassResult = sysStudentClassMapper.insert(studentClass);
                if (studentClassResult <= 0) {
                    throw new RuntimeException("分配班级失败");
                }
                
                // 更新班级当前学生数
                int newCurrentStudents = (assignedClass.getCurrentStudents() != null ? assignedClass.getCurrentStudents() : 0) + 1;
                sysClassMapper.updateCurrentStudents(assignedClassId, newCurrentStudents);
            } else {
                // 如果没有可用班级，使用默认班级名称
                assignedClassName = assignClassByAge(request.getAge());
            }

            Map<String, Object> data = new HashMap<>();
            data.put("childId", childUser.getId());
            data.put("childUsername", childUser.getUsername());
            data.put("assignedClass", assignedClassName);
            data.put("assignedClassId", assignedClassId);
            data.put("age", request.getAge());
            data.put("englishLevel", request.getEnglishLevel());
            data.put("interests", request.getInterests());

            return R.ok("儿童注册成功").data(data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("儿童注册失败: " + e.getMessage());
        }
    }

    /**
     * 根据年龄获取年龄范围字符串
     */
    private String getAgeRange(Integer age) {
        if (age == null) {
            return "5-6岁";
        }
        if (age >= 3 && age <= 4) {
            return "3-4岁";
        } else if (age >= 5 && age <= 6) {
            return "5-6岁";
        } else if (age >= 7 && age <= 8) {
            return "7-8岁";
        } else if (age >= 9 && age <= 10) {
            return "9-10岁";
        } else {
            return "5-6岁"; // 默认
        }
    }

    /**
     * 根据年龄分配班级（返回班级名称，用于显示）
     */
    private String assignClassByAge(Integer age) {
        if (age == null) {
            return "少儿英语基础班";
        }
        if (age >= 3 && age <= 4) {
            return "幼儿英语启蒙班";
        } else if (age >= 5 && age <= 6) {
            return "少儿英语基础班";
        } else if (age >= 7 && age <= 8) {
            return "少儿英语进阶班";
        } else if (age >= 9 && age <= 10) {
            return "少儿英语提高班";
        } else {
            return "少儿英语基础班";
        }
    }

    /**
     * 验证密码强度
     */
    @PostMapping("/validate-password")
    public R validatePassword(@RequestBody PasswordRequest request) {
        String password = request.getPassword();

        if (password == null || password.trim().isEmpty()) {
            return R.error("密码不能为空");
        }

        if (password.length() < 8 || password.length() > 20) {
            return R.error("密码长度必须为8-20位");
        }

        boolean hasLetter = false;
        boolean hasNumber = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasNumber = true;
            } else if ("@$!%*#?&".indexOf(c) >= 0) {
                hasSpecial = true;
            }
        }

        if (!hasLetter || !hasNumber) {
            return R.error("密码必须包含字母和数字");
        }

        // 计算密码强度
        int strength = 0;
        if (password.length() >= 8) strength++;
        if (hasLetter && hasNumber) strength++;
        if (hasSpecial) strength++;
        if (password.length() >= 12) strength++;

        String strengthLevel;
        if (strength <= 2) {
            strengthLevel = "弱";
        } else if (strength == 3) {
            strengthLevel = "中";
        } else {
            strengthLevel = "强";
        }

        Map<String, Object> data = new HashMap<>();
        data.put("strength", strengthLevel);
        data.put("score", strength);
        data.put("hasLetter", hasLetter);
        data.put("hasNumber", hasNumber);
        data.put("hasSpecial", hasSpecial);

        return R.ok("密码强度合适").data(data);
    }

    /**
     * 验证邮箱格式
     */
    @PostMapping("/validate-email")
    public R validateEmail(@RequestBody EmailRequest request) {
        String email = request.getEmail();

        if (email == null || email.trim().isEmpty()) {
            return R.ok("邮箱为空");
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return R.error("邮箱格式不正确");
        }

        return R.ok("邮箱格式正确");
    }

    /**
     * 验证手机号格式
     */
    @PostMapping("/validate-phone")
    public R validatePhone(@RequestBody PhoneRequest request) {
        String phone = request.getPhone();

        if (phone == null || phone.trim().isEmpty()) {
            return R.ok("手机号为空");
        }

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return R.error("手机号格式不正确");
        }

        return R.ok("手机号格式正确");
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

    // 请求参数类
    public static class RegisterRequest {
        @javax.validation.constraints.NotBlank(message = "用户名不能为空")
        @javax.validation.constraints.Pattern(regexp = "^[a-zA-Z0-9_]{4,20}$", message = "用户名必须为4-20位字母、数字或下划线")
        private String username;

        @javax.validation.constraints.NotBlank(message = "密码不能为空")
        @javax.validation.constraints.Size(min = 8, max = 20, message = "密码长度必须在8-20位之间")
        @javax.validation.constraints.Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{8,20}$", 
            message = "密码必须包含字母和数字")
        private String password;

        @javax.validation.constraints.NotBlank(message = "确认密码不能为空")
        private String confirmPassword;

        @javax.validation.constraints.NotBlank(message = "角色不能为空")
        private String role;

        @javax.validation.constraints.Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z0-9_]{2,20}$", 
            message = "昵称必须为2-20位汉字、字母、数字或下划线")
        private String nickname;

        @javax.validation.constraints.Email(message = "邮箱格式不正确")
        private String email;

        @javax.validation.constraints.Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phone;

        private String captcha; // 验证码

        // getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getCaptcha() { return captcha; }
        public void setCaptcha(String captcha) { this.captcha = captcha; }
    }

    public static class ChildRegisterRequest {
        private Long parentId;
        private String childUsername;
        private String childPassword;
        private String confirmPassword;
        private String childNickname;
        private Integer age;
        private String englishLevel;
        private String interests;

        // getters and setters
        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }
        public String getChildUsername() { return childUsername; }
        public void setChildUsername(String childUsername) { this.childUsername = childUsername; }
        public String getChildPassword() { return childPassword; }
        public void setChildPassword(String childPassword) { this.childPassword = childPassword; }
        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
        public String getChildNickname() { return childNickname; }
        public void setChildNickname(String childNickname) { this.childNickname = childNickname; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public String getEnglishLevel() { return englishLevel; }
        public void setEnglishLevel(String englishLevel) { this.englishLevel = englishLevel; }
        public String getInterests() { return interests; }
        public void setInterests(String interests) { this.interests = interests; }
    }

    public static class PasswordRequest {
        private String password;
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class EmailRequest {
        private String email;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public static class PhoneRequest {
        private String phone;
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }
}