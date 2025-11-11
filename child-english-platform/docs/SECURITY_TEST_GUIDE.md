# 安全功能测试指南

本文档说明如何启动项目并测试各项安全功能的实现效果。

## 一、启动项目

### 1.1 启动后端服务

**方式一：使用IDE启动（推荐）**
1. 在IDE中打开 `ChildEnglishApplication.java`
2. 运行 `main` 方法
3. 后端服务将在 `http://localhost:8080` 启动

**方式二：使用Maven命令**
```bash
cd child-english-platform
mvn spring-boot:run
```

**方式三：使用JAR包**
```bash
cd child-english-platform
mvn clean package
java -jar target/child-english-platform-1.0.0.jar
```

### 1.2 启动前端服务

```bash
cd child-english-platform/frontend/child-english-frontend
npm install  # 首次运行需要
npm run dev
```

前端服务将在 `http://localhost:5173` 启动（Vite默认端口）

## 二、测试安全功能

### 2.1 测试前端校验

#### 测试用户名验证
1. 打开浏览器开发者工具（F12）
2. 访问前端页面，找到登录或注册表单
3. 尝试输入以下测试用例：

**测试用例：**
```javascript
// 在浏览器控制台测试
import { validateUsername } from '@/utils/validation';

// 测试1：空用户名
validateUsername('')  // 应该返回: { valid: false, message: '用户名不能为空' }

// 测试2：长度不足
validateUsername('ab')  // 应该返回: { valid: false, message: '用户名长度必须在3-20个字符之间' }

// 测试3：包含SQL注入关键词
validateUsername('admin; DROP TABLE users;--')  // 应该返回: { valid: false, message: '用户名包含非法字符' }

// 测试4：正常用户名
validateUsername('testuser123')  // 应该返回: { valid: true, message: '' }
```

#### 测试防抖功能
1. 打开浏览器控制台
2. 在输入框中快速输入，观察请求频率

```javascript
// 在浏览器控制台测试
import { debounce } from '@/utils/debounce';

let count = 0;
const debouncedFn = debounce(() => {
  count++;
  console.log('执行次数:', count);
}, 300);

// 快速调用10次，应该只执行1次
for (let i = 0; i < 10; i++) {
  debouncedFn();
}
```

### 2.2 测试XSS防护

#### 使用浏览器测试
1. 打开浏览器开发者工具（F12）-> Network标签
2. 发送包含XSS代码的请求：

**测试请求（使用Postman或curl）：**
```bash
# 测试XSS过滤
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test<script>alert(1)</script>",
    "password": "12345678",
    "email": "test@test.com"
  }'
```

**预期结果：**
- 后端日志中应该看到：`检测到XSS攻击尝试`
- 请求参数中的 `<script>` 标签被过滤或转义
- 查看后端日志：`logs/child-english.log`

#### 查看后端日志
```bash
# Windows
type logs\child-english.log | findstr "XSS"

# Linux/Mac
tail -f logs/child-english.log | grep "XSS"
```

### 2.3 测试CSRF防护

#### 测试CSRF Token
1. 打开浏览器开发者工具（F12）-> Network标签
2. 先发送GET请求获取Token：

```bash
# 获取CSRF Token
curl -X GET http://localhost:8080/login \
  -H "Cookie: JSESSIONID=your-session-id" \
  -v
```

**查看响应头：**
- 应该看到 `X-CSRF-TOKEN: xxx` 响应头

3. 发送POST请求时带上Token：

```bash
# 带Token的请求（应该成功）
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: your-token-here" \
  -H "Cookie: JSESSIONID=your-session-id" \
  -d '{"username": "test", "password": "12345678"}'

# 不带Token的请求（应该失败，返回403）
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -H "Cookie: JSESSIONID=your-session-id" \
  -d '{"username": "test", "password": "12345678"}'
```

**预期结果：**
- 不带Token的请求返回：`{"code":403,"message":"CSRF验证失败"}`

### 2.4 测试DoS防护（限流）

#### 测试请求频率限制
使用工具快速发送多个请求：

```bash
# 使用ab工具测试（Apache Bench）
ab -n 100 -c 10 http://localhost:8080/health

# 或使用curl循环
for i in {1..20}; do
  curl http://localhost:8080/health
  sleep 0.1
done
```

**预期结果：**
- 前10个请求成功（秒级限流：10请求/秒）
- 第11个请求返回：`{"code":429,"message":"请求过于频繁，请稍后再试"}`
- 查看后端日志：`IP xxx 触发秒级限流`

#### 查看限流日志
```bash
# Windows
type logs\child-english.log | findstr "限流"

# Linux/Mac
tail -f logs/child-english.log | grep "限流"
```

### 2.5 测试文件上传安全

#### 测试危险文件上传
1. 准备测试文件：
   - 创建一个 `test.php` 文件（包含恶意代码）
   - 创建一个 `test.exe` 文件
   - 创建一个正常的 `test.jpg` 文件

2. 使用Postman或前端界面上传文件：

```bash
# 测试上传PHP文件（应该被拒绝）
curl -X POST http://localhost:8080/file/upload \
  -F "file=@test.php"

# 测试上传EXE文件（应该被拒绝）
curl -X POST http://localhost:8080/file/upload \
  -F "file=@test.exe"

# 测试上传正常图片（应该成功）
curl -X POST http://localhost:8080/file/upload \
  -F "file=@test.jpg"
```

**预期结果：**
- 危险文件返回：`文件安全检查失败: 文件类型不安全` 或 `文件包含恶意代码`
- 正常文件上传成功

#### 查看文件安全检查日志
```bash
# Windows
type logs\child-english.log | findstr "文件安全检查"

# Linux/Mac
tail -f logs/child-english.log | grep "文件安全检查"
```

### 2.6 测试SQL注入防护

#### 验证参数化查询
查看MyBatis Mapper文件，确认所有查询都使用 `#{param}` 而不是 `${param}`：

```bash
# 搜索是否有不安全的查询
grep -r "\${" child-english-platform/src/main/java/com/childenglish/mapper/
```

**预期结果：**
- 不应该找到任何 `${param}` 的使用
- 所有查询都应该使用 `#{param}`

#### 测试SQL注入尝试
```bash
# 尝试SQL注入（应该被参数化查询防护）
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin'\'' OR '\''1'\''='\''1",
    "password": "123456"
  }'
```

**预期结果：**
- 查询应该将整个字符串作为参数值，不会执行SQL注入
- 登录应该失败（因为用户名不匹配）

### 2.7 测试数据加密

#### 测试加密功能
在Java代码中测试：

```java
// 在Controller或Service中测试
import com.childenglish.utils.DataEncryptionUtils;

// 测试加密
String original = "13800138000";
String encrypted = DataEncryptionUtils.encryptSensitiveField(original);
System.out.println("加密后: " + encrypted);

// 测试解密
String decrypted = DataEncryptionUtils.decryptSensitiveField(encrypted);
System.out.println("解密后: " + decrypted);
// 应该输出: 13800138000
```

## 三、使用浏览器开发者工具验证

### 3.1 查看请求头
1. 打开浏览器开发者工具（F12）
2. 切换到 Network 标签
3. 发送一个请求
4. 查看请求头，应该包含：
   - `X-CSRF-TOKEN: xxx`（POST/PUT/DELETE请求）

### 3.2 查看响应头
1. 在 Network 标签中查看响应
2. GET请求的响应头应该包含：
   - `X-CSRF-TOKEN: xxx`

### 3.3 查看控制台日志
1. 打开 Console 标签
2. 查看前端验证和防抖的日志输出

## 四、查看后端日志

### 4.1 实时查看日志
```bash
# Windows PowerShell
Get-Content logs\child-english.log -Wait -Tail 50

# Linux/Mac
tail -f logs/child-english.log
```

### 4.2 搜索安全相关日志
```bash
# Windows
type logs\child-english.log | findstr /i "XSS CSRF 限流 安全"

# Linux/Mac
grep -i "XSS\|CSRF\|限流\|安全" logs/child-english.log
```

## 五、使用Postman测试

### 5.1 导入测试集合
可以创建Postman Collection，包含以下测试：

1. **获取CSRF Token**
   - GET `http://localhost:8080/login`
   - 从响应头提取 `X-CSRF-TOKEN`
   - 保存到环境变量

2. **测试XSS防护**
   - POST `http://localhost:8080/api/register`
   - Body: `{"username": "<script>alert(1)</script>"}`

3. **测试CSRF防护**
   - POST `http://localhost:8080/api/register`
   - Header: `X-CSRF-TOKEN: {{csrfToken}}`

4. **测试限流**
   - 使用Postman Runner快速发送多个请求

5. **测试文件上传**
   - POST `http://localhost:8080/file/upload`
   - Body: form-data
   - Key: `file`, Type: File

## 六、快速测试脚本

创建一个测试脚本 `test-security.sh`（Linux/Mac）或 `test-security.bat`（Windows）：

```bash
#!/bin/bash
echo "=== 测试安全功能 ==="

echo "1. 测试XSS防护..."
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -d '{"username": "test<script>alert(1)</script>", "password": "12345678"}'

echo -e "\n2. 测试限流..."
for i in {1..15}; do
  echo "请求 $i"
  curl -s http://localhost:8080/health | head -c 50
  echo ""
  sleep 0.1
done

echo -e "\n3. 测试CSRF（需要先获取Token）..."
# 先获取Token
TOKEN=$(curl -s -X GET http://localhost:8080/login -c cookies.txt | grep -i csrf | cut -d: -f2)
echo "Token: $TOKEN"
```

## 七、验证清单

- [ ] 前端验证：输入非法用户名/密码，应该显示错误提示
- [ ] 防抖功能：快速输入时，请求不会频繁发送
- [ ] XSS防护：包含 `<script>` 的请求被过滤
- [ ] CSRF防护：不带Token的POST请求返回403
- [ ] 限流功能：快速发送请求时，超过限制返回429
- [ ] 文件上传：危险文件被拒绝，正常文件可以上传
- [ ] SQL注入：参数化查询正常工作
- [ ] 数据加密：敏感数据可以加密/解密

## 八、常见问题

### Q1: 后端启动失败？
**A:** 检查：
- MySQL是否启动
- Redis是否启动
- 端口8080是否被占用
- 查看启动日志中的错误信息

### Q2: 前端无法连接后端？
**A:** 检查：
- 后端是否正常启动
- `childEnglishApi.js` 中的API地址是否正确
- 浏览器控制台是否有CORS错误

### Q3: CSRF Token获取不到？
**A:** 检查：
- 是否先发送了GET请求
- 响应头中是否包含 `X-CSRF-TOKEN`
- Session是否正常

### Q4: 限流不生效？
**A:** 检查：
- 过滤器是否已注册
- 请求路径是否在排除列表中
- 查看日志确认过滤器是否执行

