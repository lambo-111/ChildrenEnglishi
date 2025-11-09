# Web安全控制实现文档

本文档说明项目中实现的各种Web安全控制功能。

## 一、前端安全功能

### 1.1 前端校验 (`src/utils/validation.js`)

提供了完整的表单验证工具，包括：

- **用户名验证**: 长度、字符限制、SQL注入关键词检测
- **密码验证**: 强度检查、弱密码检测
- **邮箱验证**: 格式验证、注入防护
- **手机号验证**: 格式验证
- **文件验证**: 类型、大小检查
- **XSS检测**: 检测跨站脚本攻击代码
- **SQL注入检测**: 检测SQL注入关键词

**使用示例**:
```javascript
import { validateUsername, validatePassword, validateEmail } from '@/utils/validation';

const usernameResult = validateUsername(username);
if (!usernameResult.valid) {
  console.error(usernameResult.message);
}
```

### 1.2 防抖和节流 (`src/utils/debounce.js`)

提供了防抖和节流函数，防止频繁请求：

- **防抖函数**: `debounce(func, wait, immediate)`
- **节流函数**: `throttle(func, limit)`
- **Vue组合式API**: `useDebounce`, `useThrottle`

**使用示例**:
```javascript
import { debounce } from '@/utils/debounce';

const debouncedSearch = debounce((query) => {
  // 执行搜索
  searchApi(query);
}, 300);

// 在输入框中使用
<input @input="debouncedSearch($event.target.value)" />
```

### 1.3 CSRF Token支持

前端API已自动处理CSRF Token：

- 自动从响应头获取CSRF Token
- 自动在请求头中添加CSRF Token
- Token存储在localStorage中

## 二、后端安全功能

### 2.1 XSS防护 (`XSSFilter`)

实现了多层XSS防护：

1. **请求参数过滤**: 自动清理所有请求参数中的XSS代码
2. **OWASP HTML Sanitizer**: 使用OWASP标准库清理HTML
3. **模式匹配**: 检测常见的XSS攻击模式
4. **HTML转义**: 转义HTML特殊字符

**配置位置**: `SecurityConfig.java`

### 2.2 CSRF防护 (`CSRFFilter`)

实现了CSRF Token验证：

1. **Token生成**: GET请求时自动生成CSRF Token
2. **Token验证**: POST/PUT/DELETE请求时验证Token
3. **排除路径**: 健康检查等路径不需要验证

**配置位置**: `SecurityConfig.java`

### 2.3 DoS防护 (`RateLimitFilter`)

实现了基于IP的请求频率限制：

1. **秒级限流**: 每个IP最多10请求/秒
2. **分钟级限流**: 每个IP最多60请求/分钟
3. **自动清理**: 自动清理过期记录
4. **IP识别**: 支持代理服务器后的真实IP

**配置位置**: `SecurityConfig.java`

### 2.4 文件上传安全 (`SecurityUtils`)

实现了多层文件安全检查：

1. **文件类型检测**: 
   - 扩展名检查
   - MIME类型检查
   - Tika真实文件类型检测（防止伪造扩展名）

2. **恶意代码扫描**:
   - 扫描文件内容中的恶意代码模式
   - 检测PHP、JSP、ASP等脚本代码
   - 检测eval、exec等危险函数

3. **危险文件过滤**:
   - 禁止上传可执行文件（exe、bat、sh等）
   - 禁止上传脚本文件（php、jsp、asp等）

**使用位置**: `FileStorageService.validateFile()`

### 2.5 数据加密 (`DataEncryptionUtils`)

提供了敏感数据加密功能：

1. **AES加密**: 使用AES算法加密敏感数据
2. **Jasypt集成**: 支持配置文件加密
3. **密钥管理**: 支持环境变量配置密钥

**使用示例**:
```java
// 加密
String encrypted = DataEncryptionUtils.encryptSensitiveField("13800138000");

// 解密
String decrypted = DataEncryptionUtils.decryptSensitiveField(encrypted);
```

### 2.6 SQL注入防护

MyBatis已使用参数化查询，所有查询都使用`#{param}`格式：

- ✅ 所有Mapper接口都使用`@Param`注解
- ✅ 所有SQL语句都使用`#{param}`而不是字符串拼接
- ✅ 没有发现SQL注入漏洞

## 三、安全配置

### 3.1 依赖配置 (`pom.xml`)

已添加以下安全依赖：

- `owasp-java-html-sanitizer`: XSS防护
- `bucket4j-core`: 限流（可选，当前使用自定义实现）
- `commons-validator`: 数据验证
- `tika-core` & `tika-parsers-standard-package`: 文件类型检测

### 3.2 过滤器顺序

安全过滤器的执行顺序：

1. XSSFilter (order=1)
2. CSRFFilter (order=2)
3. RateLimitFilter (order=3)
4. CharacterEncodingFilter (order=4)

## 四、使用建议

### 4.1 前端

1. **表单验证**: 使用`validation.js`中的验证函数
2. **防抖处理**: 对搜索、提交等操作使用防抖
3. **输入清理**: 使用`sanitizeInput()`清理用户输入

### 4.2 后端

1. **敏感数据**: 使用`DataEncryptionUtils`加密敏感字段
2. **文件上传**: 已自动应用安全检查，无需额外处理
3. **自定义验证**: 在Controller中添加业务逻辑验证

### 4.3 配置

1. **密钥管理**: 使用环境变量配置加密密钥
2. **限流配置**: 根据实际需求调整限流参数
3. **排除路径**: 在过滤器中配置不需要安全检查的路径

## 五、安全检查清单

- [x] 前端校验
- [x] 防抖处理
- [x] 安全数据加密
- [x] SQL注入防护（参数化查询）
- [x] XSS防护
- [x] 文件上传多层防御
- [x] CSRF防护
- [x] DoS防护（限流）

## 六、注意事项

1. **生产环境**: 
   - 必须使用环境变量配置加密密钥
   - 调整限流参数以适应实际流量
   - 定期更新安全依赖版本

2. **性能影响**:
   - XSS过滤可能影响性能，建议对静态资源路径排除
   - 限流使用内存存储，集群环境需要共享存储

3. **日志监控**:
   - 监控安全过滤器的警告日志
   - 记录所有安全事件

