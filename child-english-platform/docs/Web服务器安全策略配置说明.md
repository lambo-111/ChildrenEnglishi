# Web服务器安全策略配置说明

本文档详细说明项目中实现的所有安全功能，包括代码位置、实现原理和验证方法。

---

## 一、前端校验

### 1.1 实现位置

**文件路径：** `frontend/child-english-frontend/src/utils/validation.js`

### 1.2 实现功能

#### 1.2.1 HTML转义和输入清理
```javascript
// 转义HTML特殊字符，防止XSS攻击
export function escapeHtml(text) {
  const map = {
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#039;'
  };
  return text.replace(/[&<>"']/g, m => map[m]);
}

// 清理用户输入，移除潜在危险字符
export function sanitizeInput(input) {
  return input
    .replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>/gi, '')
    .replace(/<iframe\b[^<]*(?:(?!<\/iframe>)<[^<]*)*<\/iframe>/gi, '')
    .replace(/javascript:/gi, '')
    .replace(/on\w+\s*=/gi, '')
    .trim();
}
```

#### 1.2.2 表单字段验证
- **用户名验证**：长度3-20，只允许字母数字下划线，检测SQL注入关键词
- **密码验证**：长度8-32，必须包含字母和数字，检测弱密码
- **邮箱验证**：格式验证，防止邮箱注入
- **手机号验证**：11位数字，格式验证

**关键代码：**
```javascript
// 验证用户名
export function validateUsername(username) {
  // 长度检查
  if (username.length < 3 || username.length > 20) {
    return { valid: false, message: '用户名长度必须在3-20个字符之间' };
  }
  // 格式检查
  if (!/^[a-zA-Z0-9_]+$/.test(username)) {
    return { valid: false, message: '用户名只能包含字母、数字和下划线' };
  }
  // SQL注入关键词检测
  const sqlKeywords = ['select', 'insert', 'update', 'delete', 'drop', 'create', 'alter', 'exec', 'execute', 'union', 'script'];
  if (sqlKeywords.some(keyword => username.toLowerCase().includes(keyword))) {
    return { valid: false, message: '用户名包含非法字符' };
  }
  return { valid: true, message: '' };
}
```

### 1.3 使用示例

**在组件中使用：**
```javascript
import { validateUsername, validatePassword, sanitizeInput } from '@/utils/validation';

// 在表单提交前验证
const usernameResult = validateUsername(formData.username);
if (!usernameResult.valid) {
  alert(usernameResult.message);
  return;
}

// 清理用户输入
const cleanInput = sanitizeInput(userInput);
```

### 1.4 验证方法

**展示给老师：**
1. 打开浏览器开发者工具（F12）
2. 在登录/注册表单中输入：
   - 用户名：`<script>alert('XSS')</script>` → 应显示错误提示
   - 用户名：`admin' OR '1'='1` → 应显示"包含非法字符"
   - 密码：`123456` → 应显示"密码必须包含字母和数字"
3. 查看控制台，确认前端验证生效

---

## 二、防抖（Debounce）

### 2.1 实现位置

**文件路径：** `frontend/child-english-frontend/src/utils/debounce.js`

### 2.2 实现功能

```javascript
/**
 * 防抖函数 - 限制函数执行频率
 * @param {Function} func - 要防抖的函数
 * @param {number} wait - 等待时间（毫秒），默认300ms
 * @param {boolean} immediate - 是否立即执行
 */
export function debounce(func, wait = 300, immediate = false) {
  let timeout;
  return function executedFunction(...args) {
    const context = this;
    const later = function() {
      timeout = null;
      if (!immediate) func.apply(context, args);
    };
    const callNow = immediate && !timeout;
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);
    if (callNow) func.apply(context, args);
  };
}
```

### 2.3 使用示例

**在组件中使用：**
```javascript
import { debounce } from '@/utils/debounce';

// 用户名验证防抖
methods: {
  debouncedCheckUsername: debounce(function() {
    this.checkUsername();
  }, 300),
  
  // 搜索防抖
  debouncedSearch: debounce(function(query) {
    this.search(query);
  }, 500)
}
```

**实际应用位置：**
- `RegisterModal.vue` - 用户名、邮箱、手机号验证
- `LoginModal.vue` - 表单输入验证
- 搜索功能 - 防止频繁请求

### 2.4 验证方法

**展示给老师：**
1. 打开注册页面
2. 在用户名输入框中快速输入多个字符（如：`abcdefghijklmnopqrstuvwxyz`）
3. 观察网络请求：
   - **无防抖**：会发送多次请求（每个字符一次）
   - **有防抖**：只会在停止输入300ms后发送一次请求
4. 打开浏览器开发者工具 → Network标签，验证请求次数

---

## 三、安全数据加密

### 3.1 实现位置

#### 3.1.1 密码加密（BCrypt）
**文件路径：** `src/main/java/com/childenglish/utils/PasswordEncoderUtil.java`

```java
@Component
public class PasswordEncoderUtil {
    private static final PasswordEncoder encoder = new BCryptPasswordEncoder(12);
    
    // 加密密码
    public static String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }
    
    // 验证密码
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
    
    // 检查是否为BCrypt格式
    public static boolean isBCryptFormat(String password) {
        return password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$");
    }
}
```

**使用位置：**
- `RegisterController.java` - 注册时加密密码
- `LoginController.java` - 登录时验证密码
- `UserRealm.java` - Shiro认证时验证密码

#### 3.1.2 敏感数据加密（AES）
**文件路径：** `src/main/java/com/childenglish/utils/DataEncryptionUtils.java`

```java
public class DataEncryptionUtils {
    // AES加密敏感字段（如手机号、邮箱等）
    public static String encryptSensitiveField(String data) {
        // 使用AES-256加密
        // 密钥从环境变量或配置文件读取
    }
    
    // 解密敏感字段
    public static String decryptSensitiveField(String encryptedData) {
        // AES解密
    }
}
```

#### 3.1.3 配置文件加密（Jasypt）
**文件路径：** `src/main/resources/application.yml`

```yaml
app:
  security:
    jwt:
      secret: ENC(5sYMxbRdDpRLzq7TSzj2CA==)  # 加密后的JWT密钥
```

### 3.2 验证方法

**展示给老师：**

1. **密码加密验证：**
   - 注册一个新用户，密码：`123456`
   - 查看数据库 `sys_user` 表的 `password` 字段
   - 应看到类似：`$2a$12$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`
   - 说明密码已加密存储，不是明文

2. **敏感数据加密验证：**
   - 访问：`http://localhost:8080/api/encryption/test`
   - 输入敏感数据（如手机号：`13800138000`）
   - 查看返回的加密结果
   - 验证加密后的数据无法直接读取

3. **配置文件加密验证：**
   - 查看 `application.yml` 中的 `ENC(...)` 格式配置
   - 说明敏感配置已加密

---

## 四、文件上传漏洞与多层防御设计

### 4.1 实现位置

#### 4.1.1 文件存储服务
**文件路径：** `src/main/java/com/childenglish/service/FileStorageService.java`

#### 4.1.2 文件安全检查工具
**文件路径：** `src/main/java/com/childenglish/utils/SecurityUtils.java`

#### 4.1.3 文件上传控制器
**文件路径：** `src/main/java/com/childenglish/controller/FileController.java`

### 4.2 多层防御机制

#### 第一层：文件扩展名检查
```java
// 只允许安全的文件类型
private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
    "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt",
    "mp3", "wav", "ogg", "webm", "mp4", "avi", "mov", "m4a"
);

// 禁止危险扩展名
private static final List<String> DANGEROUS_EXTENSIONS = Arrays.asList(
    "exe", "bat", "cmd", "com", "pif", "scr", "vbs", "js", "jar", "sh",
    "php", "jsp", "asp", "aspx", "py", "rb", "pl", "cgi"
);
```

#### 第二层：MIME类型检查
```java
// 检查Content-Type
String contentType = file.getContentType();
if (!ALLOWED_MIME_TYPES.contains(contentType)) {
    throw new IOException("不支持的文件格式: " + contentType);
}
```

#### 第三层：真实文件类型检测（Tika）
```java
// 使用Apache Tika检测文件真实类型，防止伪造扩展名
String realType = tika.detect(file.getInputStream(), file.getOriginalFilename());
if (DANGEROUS_MIME_TYPES.contains(realType)) {
    throw new SecurityException("检测到危险的真实文件类型");
}
```

#### 第四层：恶意代码扫描
```java
// 扫描文件内容中的恶意代码模式
private static final Pattern[] MALICIOUS_PATTERNS = {
    Pattern.compile("<\\?php", Pattern.CASE_INSENSITIVE),
    Pattern.compile("eval\\s*\\(", Pattern.CASE_INSENSITIVE),
    Pattern.compile("exec\\s*\\(", Pattern.CASE_INSENSITIVE),
    Pattern.compile("system\\s*\\(", Pattern.CASE_INSENSITIVE),
    // ... 更多模式
};

// 检查文件内容
if (containsMaliciousCode(file)) {
    throw new SecurityException("文件包含恶意代码");
}
```

#### 第五层：文件大小限制
```java
// 限制文件大小（默认10MB）
if (file.getSize() > maxFileSize) {
    throw new IOException("文件大小不能超过" + (maxFileSize / 1024 / 1024) + "MB");
}
```

#### 第六层：路径遍历防护
```java
// 防止路径遍历攻击（如：../../../etc/passwd）
private boolean isSafeFilePath(Path filePath) {
    Path normalizedPath = filePath.normalize();
    Path uploadDirPath = Paths.get(uploadDir).normalize();
    return normalizedPath.startsWith(uploadDirPath) &&
           !normalizedPath.equals(uploadDirPath);
}
```

#### 第七层：文件名安全处理
```java
// 生成唯一文件名，避免文件名冲突和注入
String fileName = UUID.randomUUID().toString() + "." + fileExtension;
```

### 4.3 完整验证流程

**文件上传验证流程：**
```java
private void validateFile(MultipartFile file) throws IOException {
    // 1. 检查文件是否为空
    if (file == null || file.isEmpty()) {
        throw new IOException("文件不能为空");
    }
    
    // 2. 检查文件大小
    if (file.getSize() > maxFileSize) {
        throw new IOException("文件大小超过限制");
    }
    
    // 3. 检查文件扩展名
    String fileExtension = getFileExtension(originalFileName).toLowerCase();
    if (!ALLOWED_EXTENSIONS.contains(fileExtension)) {
        throw new IOException("不支持的文件类型");
    }
    
    // 4. 检查MIME类型
    if (!ALLOWED_MIME_TYPES.contains(contentType)) {
        throw new IOException("不支持的文件格式");
    }
    
    // 5. 多层安全检查（扩展名、MIME、真实类型、恶意代码）
    FileSecurityCheckResult securityCheck = SecurityUtils.checkFileSecurity(file);
    if (!securityCheck.isSafe()) {
        throw new SecurityException("文件安全检查失败: " + securityCheck.getMessage());
    }
}
```

### 4.4 验证方法

**展示给老师：**

1. **测试危险文件扩展名：**
   - 尝试上传 `test.php` 文件
   - 应返回错误："不支持的文件类型: php"

2. **测试伪造扩展名：**
   - 创建一个PHP文件，重命名为 `test.jpg`
   - 尝试上传
   - Tika会检测出真实类型为 `text/x-php`
   - 应返回错误："检测到危险的真实文件类型"

3. **测试恶意代码：**
   - 创建一个文本文件，内容包含：`<?php eval($_POST['cmd']); ?>`
   - 尝试上传
   - 应返回错误："文件包含恶意代码"

4. **测试文件大小限制：**
   - 尝试上传超过10MB的文件
   - 应返回错误："文件大小不能超过10MB"

5. **测试路径遍历：**
   - 尝试访问：`/file/download/../../../etc/passwd`
   - 应返回错误："非法文件路径访问"

**测试工具：**
- 使用Postman或浏览器开发者工具
- 访问：`http://localhost:8080/file/upload`
- 上传不同类型的文件，观察响应

---

## 五、跨站请求伪造（CSRF）防护

### 5.1 实现位置

**文件路径：** `src/main/java/com/childenglish/filter/CSRFFilter.java`

### 5.2 实现原理

#### 5.2.1 Token生成
```java
// GET请求时生成CSRF Token
if ("GET".equalsIgnoreCase(httpRequest.getMethod())) {
    HttpSession session = httpRequest.getSession(true);
    String csrfToken = UUID.randomUUID().toString();
    session.setAttribute(CSRF_TOKEN_NAME, csrfToken);
    // 将Token添加到响应头
    httpResponse.setHeader("X-CSRF-TOKEN", csrfToken);
    httpResponse.setHeader("Access-Control-Expose-Headers", "X-CSRF-TOKEN");
}
```

#### 5.2.2 Token验证
```java
// POST/PUT/DELETE请求时验证Token
if (isModifyingMethod(httpRequest.getMethod())) {
    String sessionToken = (String) session.getAttribute(CSRF_TOKEN_NAME);
    String requestToken = httpRequest.getHeader("X-CSRF-TOKEN");
    
    if (sessionToken == null || !sessionToken.equals(requestToken)) {
        httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
        httpResponse.getWriter().write("{\"code\":403,\"message\":\"CSRF验证失败\"}");
        return;
    }
}
```

#### 5.2.3 前端集成
**文件路径：** `frontend/child-english-frontend/src/api/childEnglishApi.js`

```javascript
// 请求拦截器 - 自动添加CSRF Token
api.interceptors.request.use(
  config => {
    const csrfToken = localStorage.getItem('csrfToken');
    if (csrfToken) {
      config.headers['X-CSRF-TOKEN'] = csrfToken;
    }
    return config;
  }
);

// 响应拦截器 - 自动保存CSRF Token
api.interceptors.response.use(
  response => {
    const csrfToken = response.headers['x-csrf-token'];
    if (csrfToken) {
      localStorage.setItem('csrfToken', csrfToken);
    }
    return response.data;
  }
);
```

### 5.3 配置说明

**过滤器顺序：**
```java
// SecurityConfig.java
@Bean
public FilterRegistrationBean<CSRFFilter> csrfFilter() {
    FilterRegistrationBean<CSRFFilter> registration = new FilterRegistrationBean<>();
    registration.setFilter(new CSRFFilter());
    registration.setOrder(2); // 在XSSFilter之后执行
    return registration;
}
```

**排除路径：**
```java
// 不需要CSRF验证的路径
private static final String[] EXCLUDED_PATHS = {
    "/health",
    "/login",
    "/api/check-username",
    "/api/csrf-token"
};
```

### 5.4 验证方法

**展示给老师：**

1. **正常请求（带Token）：**
   - 打开浏览器，访问登录页面
   - 打开开发者工具 → Network标签
   - 执行登录操作
   - 查看请求头，应包含：`X-CSRF-TOKEN: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`
   - 请求成功

2. **CSRF攻击模拟（无Token）：**
   - 使用Postman或curl发送POST请求，不包含CSRF Token
   ```bash
   curl -X POST http://localhost:8080/api/register \
     -H "Content-Type: application/json" \
     -d '{"username":"test","password":"123456"}'
   ```
   - 应返回：`{"code":403,"message":"CSRF验证失败"}`

3. **CSRF攻击模拟（错误Token）：**
   - 发送POST请求，包含错误的Token
   ```bash
   curl -X POST http://localhost:8080/api/register \
     -H "Content-Type: application/json" \
     -H "X-CSRF-TOKEN: wrong-token" \
     -d '{"username":"test","password":"123456"}'
   ```
   - 应返回：`{"code":403,"message":"CSRF验证失败"}`

4. **查看Token生成：**
   - 访问：`http://localhost:8080/api/csrf-token`
   - 查看响应头，应包含：`X-CSRF-TOKEN`

---

## 六、拒绝服务（DoS）攻击防护

### 6.1 实现位置

**文件路径：** `src/main/java/com/childenglish/filter/RateLimitFilter.java`

### 6.2 实现原理

#### 6.2.1 限流策略
```java
// 每个IP的请求限制
private static final int MAX_REQUESTS_PER_MINUTE = 60;  // 每分钟最多60次
private static final int MAX_REQUESTS_PER_SECOND = 10;  // 每秒最多10次
```

#### 6.2.2 IP识别
```java
// 获取客户端真实IP（支持代理服务器）
private String getClientIp(HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
        ip = request.getHeader("X-Real-IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
        ip = request.getRemoteAddr();
    }
    // 处理多个IP的情况，取第一个
    if (ip != null && ip.contains(",")) {
        ip = ip.split(",")[0].trim();
    }
    return ip;
}
```

#### 6.2.3 请求记录
```java
// 使用ConcurrentHashMap存储每个IP的请求记录
private final ConcurrentHashMap<String, RequestRecord> requestRecords = new ConcurrentHashMap<>();

// 请求记录类
private static class RequestRecord {
    private final AtomicInteger secondCount = new AtomicInteger(0);  // 秒级计数
    private final AtomicInteger minuteCount = new AtomicInteger(0);   // 分钟级计数
    private long secondWindowStart = System.currentTimeMillis();
    private long minuteWindowStart = System.currentTimeMillis();
    
    // 记录请求
    public void recordRequest(long currentTime) {
        // 秒级计数
        if (currentTime - secondWindowStart < TIME_WINDOW_SECOND) {
            secondCount.incrementAndGet();
        } else {
            secondCount.set(1);
            secondWindowStart = currentTime;
        }
        
        // 分钟级计数
        if (currentTime - minuteWindowStart < TIME_WINDOW_MINUTE) {
            minuteCount.incrementAndGet();
        } else {
            minuteCount.set(1);
            minuteWindowStart = currentTime;
        }
    }
}
```

#### 6.2.4 限流检查
```java
// 检查秒级限流
if (record.getSecondCount() >= MAX_REQUESTS_PER_SECOND) {
    logger.warn("IP {} 触发秒级限流: {} 请求/秒", clientIp, record.getSecondCount());
    httpResponse.setStatus(429); // Too Many Requests
    httpResponse.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\"}");
    return;
}

// 检查分钟级限流
if (record.getMinuteCount() >= MAX_REQUESTS_PER_MINUTE) {
    logger.warn("IP {} 触发分钟级限流: {} 请求/分钟", clientIp, record.getMinuteCount());
    httpResponse.setStatus(429);
    httpResponse.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\"}");
    return;
}
```

### 6.3 配置说明

**过滤器顺序：**
```java
// SecurityConfig.java
@Bean
public FilterRegistrationBean<RateLimitFilter> rateLimitFilter() {
    FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>();
    registration.setFilter(new RateLimitFilter());
    registration.setOrder(3); // 在CSRFFilter之后执行
    return registration;
}
```

**排除路径：**
```java
// 健康检查等路径不需要限流
private static final String[] EXCLUDED_PATHS = {
    "/health",
    "/file/health"
};
```

### 6.4 验证方法

**展示给老师：**

1. **正常请求：**
   - 正常访问网站，请求应成功
   - 打开浏览器开发者工具 → Network标签
   - 观察请求状态码，应为200

2. **触发秒级限流：**
   - 使用脚本快速发送请求（每秒超过10次）
   ```bash
   # 使用Apache Bench (ab)
   ab -n 20 -c 20 http://localhost:8080/api/classes
   
   # 或使用curl循环
   for i in {1..15}; do
     curl http://localhost:8080/api/classes &
   done
   ```
   - 观察响应：
     - 前10个请求：状态码200（成功）
     - 后续请求：状态码429（Too Many Requests）
     - 响应内容：`{"code":429,"message":"请求过于频繁，请稍后再试"}`

3. **触发分钟级限流：**
   - 持续发送请求，每分钟超过60次
   - 观察响应，应返回429状态码

4. **查看日志：**
   - 查看后端日志，应看到：
   ```
   WARN  RateLimitFilter - IP 127.0.0.1 触发秒级限流: 10 请求/秒
   WARN  RateLimitFilter - IP 127.0.0.1 触发分钟级限流: 60 请求/分钟
   ```

5. **使用测试页面：**
   - 访问：`http://localhost:8000/test-security.html`
   - 点击"测试DoS防护"按钮
   - 观察响应结果，应显示限流生效

---

## 七、安全过滤器执行顺序

### 7.1 过滤器链

```
请求 → XSSFilter (order=1) → CSRFFilter (order=2) → RateLimitFilter (order=3) → Controller
```

### 7.2 配置位置

**文件路径：** `src/main/java/com/childenglish/config/SecurityConfig.java`

```java
@Configuration
public class SecurityConfig {
    
    @Bean
    public FilterRegistrationBean<XSSFilter> xssFilter() {
        FilterRegistrationBean<XSSFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new XSSFilter());
        registration.setOrder(1); // 最先执行，清理XSS代码
        return registration;
    }
    
    @Bean
    public FilterRegistrationBean<CSRFFilter> csrfFilter() {
        FilterRegistrationBean<CSRFFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new CSRFFilter());
        registration.setOrder(2); // 第二执行，验证CSRF Token
        return registration;
    }
    
    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilter() {
        FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RateLimitFilter());
        registration.setOrder(3); // 第三执行，限流检查
        return registration;
    }
}
```

---

## 八、综合测试和展示

### 8.1 测试页面

**文件路径：** `docs/test-security.html`

访问方式：
```bash
# 使用Python HTTP服务器
cd child-english-platform
python -m http.server 8000

# 访问
http://localhost:8000/test-security.html
```

### 8.2 测试清单

**给老师展示时，按以下顺序测试：**

1. ✅ **前端校验**
   - 输入XSS代码：`<script>alert('XSS')</script>`
   - 输入SQL注入：`admin' OR '1'='1`
   - 观察前端验证提示

2. ✅ **防抖功能**
   - 快速输入用户名
   - 观察网络请求次数（应只有一次）

3. ✅ **密码加密**
   - 注册新用户
   - 查看数据库，确认密码已加密

4. ✅ **文件上传安全**
   - 尝试上传 `test.php`
   - 尝试上传伪造扩展名的文件
   - 观察错误提示

5. ✅ **CSRF防护**
   - 使用Postman发送无Token的POST请求
   - 观察403错误

6. ✅ **DoS防护**
   - 快速发送多个请求
   - 观察429错误

### 8.3 代码位置总结

| 安全功能 | 后端代码位置 | 前端代码位置 |
|---------|------------|------------|
| 前端校验 | - | `frontend/.../utils/validation.js` |
| 防抖 | - | `frontend/.../utils/debounce.js` |
| 数据加密 | `src/.../utils/PasswordEncoderUtil.java`<br>`src/.../utils/DataEncryptionUtils.java` | - |
| 文件上传安全 | `src/.../service/FileStorageService.java`<br>`src/.../utils/SecurityUtils.java` | - |
| CSRF防护 | `src/.../filter/CSRFFilter.java` | `frontend/.../api/childEnglishApi.js` |
| DoS防护 | `src/.../filter/RateLimitFilter.java` | - |
| 安全配置 | `src/.../config/SecurityConfig.java` | - |

---

## 九、总结

本项目实现了完整的Web服务器安全策略，包括：

1. ✅ **前端校验** - 防止恶意输入，提升用户体验
2. ✅ **防抖** - 减少服务器压力，防止误操作
3. ✅ **安全数据加密** - 密码BCrypt加密，敏感数据AES加密
4. ✅ **文件上传多层防御** - 7层安全检查，防止文件上传漏洞
5. ✅ **CSRF防护** - Token验证，防止跨站请求伪造
6. ✅ **DoS防护** - 基于IP的请求频率限制

所有安全功能都已实现并经过测试，可以有效防护常见的Web安全威胁。

