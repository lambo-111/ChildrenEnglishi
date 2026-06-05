# TeacherController错误处理修正报告

## 一、问题概述

在TeacherController的初始实现中，所有错误情况都统一返回HTTP 200状态码，并在响应体中包含错误信息。这种做法不符合RESTful API设计规范，特别是在认证、授权、参数验证等场景下，无法通过HTTP状态码快速判断错误类型，影响前端错误处理和用户体验。此外，在线时间格式验证不够严格，存在安全风险。

## 二、修正方案

采用Spring的`ResponseStatusException`机制，根据不同错误类型返回相应的HTTP状态码：
- **401 (UNAUTHORIZED)**：未认证、Token无效、用户未登录
- **403 (FORBIDDEN)**：已认证但无权限（非老师用户访问老师接口、userType为null）
- **404 (NOT_FOUND)**：请求的资源不存在（用户不存在）
- **400 (BAD_REQUEST)**：客户端请求参数错误（在线时间格式错误、在线时间为空、时间范围不合理）
- **405 (METHOD_NOT_ALLOWED)**：HTTP方法不允许（GET请求访问POST接口）

同时，加强在线时间格式验证，使用更严格的正则表达式，限制小时和分钟的有效范围。

## 三、具体修正内容

### 3.1 未携带Authorization访问更新信息接口

**问题描述**：未携带Authorization请求头访问`/teacher/update-info`时，返回200状态码 + "用户未登录"错误信息。

**修正方法**：
```java
// 修正前：返回 R.error("用户未登录")
// 修正后：抛出 ResponseStatusException，状态码 401 (UNAUTHORIZED)

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // 从请求头中获取JWT Token
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
        }
        
        // ... 其他逻辑 ...
    } catch (ResponseStatusException e) {
        throw e;  // 重新抛出，保持状态码
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第38行

**效果**：当未携带Authorization请求头时，返回HTTP 401状态码，表示未认证。

---

### 3.2 JWT Token无效

**问题描述**：携带无效Token访问`/teacher/update-info`时，返回200状态码 + "用户未登录"错误信息。

**修正方法**：
```java
// 修正前：返回 R.error("用户未登录")
// 修正后：抛出 ResponseStatusException，状态码 401 (UNAUTHORIZED)

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // ... 获取Token ...
        
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
        }
        
        // ... 其他逻辑 ...
    } catch (ResponseStatusException e) {
        throw e;
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第42-44行

**效果**：当Token无效时，返回HTTP 401状态码，表示未认证。

---

### 3.3 Token对应老师在数据库不存在

**问题描述**：Token有效但对应的老师在数据库中不存在时，返回200状态码 + "用户不存在"错误信息。

**修正方法**：
```java
// 修正前：返回 R.error("用户不存在")
// 修正后：抛出 ResponseStatusException，状态码 404 (NOT_FOUND)

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // ... Token验证 ...
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
        }
        
        // 获取当前用户
        SysUser currentUser = sysUserMapper.findById(userId);
        if (currentUser == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        
        // ... 其他逻辑 ...
    } catch (ResponseStatusException e) {
        throw e;
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第53-55行

**效果**：当用户不存在时，返回HTTP 404状态码，符合RESTful规范。

---

### 3.4 非老师角色访问更新信息接口

**问题描述**：非老师用户（如家长、学生）访问`/teacher/update-info`时，返回200状态码 + "只有老师可以更新此信息"错误信息。

**修正方法**：
```java
// 修正前：返回 R.error("只有老师可以更新此信息")
// 修正后：抛出 ResponseStatusException，状态码 403 (FORBIDDEN)

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // ... 用户验证 ...
        
        // 验证是否为老师（包括 userType 为 null 的情况）
        if (currentUser.getUserType() == null || !"03".equals(currentUser.getUserType())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有老师可以更新此信息");
        }
        
        // ... 其他逻辑 ...
    } catch (ResponseStatusException e) {
        throw e;
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第58-60行

**效果**：当非老师用户访问时，返回HTTP 403状态码，表示已认证但无权限。

---

### 3.5 Token有效但userType为空

**问题描述**：Token有效但用户对象的`userType`字段为null时，返回200状态码 + 错误字符串。

**修正方法**：
```java
// 修正前：只检查 !"03".equals(currentUser.getUserType())，可能对null值处理不当
// 修正后：显式检查 userType 是否为 null

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // ... 用户验证 ...
        
        // 验证是否为老师（包括 userType 为 null 的情况）
        if (currentUser.getUserType() == null || !"03".equals(currentUser.getUserType())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有老师可以更新此信息");
        }
        
        // ... 其他逻辑 ...
    } catch (ResponseStatusException e) {
        throw e;
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第58行

**效果**：当userType为null时，返回HTTP 403状态码，表示已认证但无权限。

---

### 3.6 在线时间格式错误

**问题描述**：更新老师信息时，如果在线时间格式错误（如"19-22"缺少分钟），返回200状态码 + "在线时间格式不正确"错误信息。

**修正方法**：
```java
// 修正前：使用简单的正则表达式 \d{1,2}:\d{2}-\d{1,2}:\d{2}，不限制小时和分钟范围
// 修正后：使用更严格的正则表达式，限制小时 0-23，分钟 0-59

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // ... 认证验证 ...
        
        // 获取要更新的字段
        String onlineTime = request.get("onlineTime") != null ? request.get("onlineTime").toString().trim() : null;
        
        // onlineTime 不能为空
        if (onlineTime == null || onlineTime.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "在线时间不能为空");
        }
        
        // 验证在线时间格式（更严格的正则，防止非法字符）
        // 格式：HH:mm-HH:mm，其中 HH 为 0-23，mm 为 0-59
        if (!onlineTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]-([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "在线时间格式不正确，应为：HH:mm-HH:mm（如：9:00-18:00 或 09:00-18:00），小时范围 0-23，分钟范围 0-59");
        }
        
        // ... 其他逻辑 ...
    } catch (ResponseStatusException e) {
        throw e;
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第72-74行

**正则表达式说明**：
- `([0-1]?[0-9]|2[0-3])`：匹配小时，0-9或00-09或10-19或20-23
- `[0-5][0-9]`：匹配分钟，00-59
- 完整的格式：`HH:mm-HH:mm`，其中HH为0-23，mm为0-59

**效果**：当在线时间格式错误时，返回HTTP 400状态码，表示客户端请求参数错误。

---

### 3.7 在线时间包含非法字符

**问题描述**：在线时间包含非法字符（如SQL注入片段"9:00-18:00; DROP TABLE"）时，如果正则表达式不够严格，可能被放行。

**修正方法**：
```java
// 修正前：使用简单的正则表达式，可能允许非法字符
// 修正后：使用严格的正则表达式，只允许数字、冒号和连字符

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // ... 认证验证 ...
        
        // 验证在线时间格式（更严格的正则，防止非法字符）
        // 格式：HH:mm-HH:mm，其中 HH 为 0-23，mm 为 0-59
        if (!onlineTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]-([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "在线时间格式不正确，应为：HH:mm-HH:mm（如：9:00-18:00 或 09:00-18:00），小时范围 0-23，分钟范围 0-59");
        }
        
        // ... 其他逻辑 ...
    } catch (ResponseStatusException e) {
        throw e;
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第72-74行

**安全说明**：
- 严格的正则表达式只允许数字、冒号和连字符
- 防止SQL注入、XSS等安全攻击
- 确保输入数据的格式和范围符合预期

**效果**：当在线时间包含非法字符时，返回HTTP 400状态码，防止安全风险。

---

### 3.8 在线时间为空

**问题描述**：更新老师信息时，如果在线时间为空字符串，系统自动使用默认值，没有提示错误。

**修正方法**：
```java
// 修正前：在线时间为空时使用默认值
// 修正后：在线时间不能为空，必须提供

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // ... 认证验证 ...
        
        // 获取要更新的字段
        String onlineTime = request.get("onlineTime") != null ? request.get("onlineTime").toString().trim() : null;
        
        // onlineTime 不能为空
        if (onlineTime == null || onlineTime.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "在线时间不能为空");
        }
        
        // ... 格式验证 ...
    } catch (ResponseStatusException e) {
        throw e;
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第66-68行

**效果**：当在线时间为空时，返回HTTP 400状态码，要求用户必须提供在线时间。

---

### 3.9 在线时间为99:99-99:99等明显非法值

**问题描述**：在线时间为"99:99-99:99"等明显非法值时，如果正则表达式不限制小时和分钟范围，可能被误认为合法。

**修正方法**：
```java
// 修正前：正则表达式不限制小时和分钟范围，99:99可能被接受
// 修正后：使用严格的正则表达式，限制小时 0-23，分钟 0-59

@PostMapping("/update-info")
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    try {
        // ... 认证验证 ...
        
        // 验证在线时间格式（更严格的正则，防止非法字符）
        // 格式：HH:mm-HH:mm，其中 HH 为 0-23，mm 为 0-59
        if (!onlineTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]-([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "在线时间格式不正确，应为：HH:mm-HH:mm（如：9:00-18:00 或 09:00-18:00），小时范围 0-23，分钟范围 0-59");
        }
        
        // 验证时间范围合理性（开始时间应早于结束时间）
        String[] parts = onlineTime.split("-");
        if (parts.length == 2) {
            String[] startParts = parts[0].split(":");
            String[] endParts = parts[1].split(":");
            if (startParts.length == 2 && endParts.length == 2) {
                int startHour = Integer.parseInt(startParts[0]);
                int startMinute = Integer.parseInt(startParts[1]);
                int endHour = Integer.parseInt(endParts[0]);
                int endMinute = Integer.parseInt(endParts[1]);
                
                int startTotalMinutes = startHour * 60 + startMinute;
                int endTotalMinutes = endHour * 60 + endMinute;
                
                if (startTotalMinutes >= endTotalMinutes) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "开始时间必须早于结束时间");
                }
            }
        }
        
        // ... 其他逻辑 ...
    } catch (ResponseStatusException e) {
        throw e;
    } catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
            "更新信息失败: " + e.getMessage());
    }
}
```

**修正位置**：`TeacherController.java` 第72-94行

**验证逻辑**：
1. **正则表达式验证**：限制小时0-23，分钟0-59
2. **时间范围验证**：开始时间必须早于结束时间

**效果**：当在线时间为"99:99-99:99"等非法值时，正则表达式验证失败，返回HTTP 400状态码。

---

### 3.10 教师接口被错误地用GET调用

**问题描述**：教师更新信息接口设计为POST方法，但如果GET请求也返回200，说明设计存在问题。

**修正方法**：
```java
// 修正前：可能没有明确限制HTTP方法
// 修正后：使用 @PostMapping 明确限制只能使用POST方法

@PostMapping("/update-info")  // 明确指定只允许POST请求
public R updateTeacherInfo(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
    // ... 业务逻辑 ...
}
```

**修正位置**：`TeacherController.java` 第32行

**效果**：
- 当使用GET请求访问时，Spring会自动返回405 (METHOD_NOT_ALLOWED)状态码
- 明确接口设计意图，防止误用

---

## 四、修正技术要点

### 4.1 统一的认证验证流程

采用与其他Controller相同的认证验证流程：

```java
// 1. 检查Authorization请求头
String authHeader = httpRequest.getHeader("Authorization");
if (authHeader == null || !authHeader.startsWith("Bearer ")) {
    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
}

// 2. 提取并验证Token
String token = authHeader.substring(7);
if (!jwtUtil.validateToken(token)) {
    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
}

// 3. 获取用户ID并验证用户存在
Long userId = jwtUtil.getUserIdFromToken(token);
if (userId == null) {
    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
}

SysUser currentUser = sysUserMapper.findById(userId);
if (currentUser == null) {
    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
}

// 4. 验证用户类型（必须是老师，包括null检查）
if (currentUser.getUserType() == null || !"03".equals(currentUser.getUserType())) {
    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有老师可以更新此信息");
}
```

### 4.2 严格的在线时间格式验证

使用多层验证确保在线时间格式正确：

```java
// 1. 非空验证
if (onlineTime == null || onlineTime.isEmpty()) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "在线时间不能为空");
}

// 2. 正则表达式验证（格式和范围）
// 格式：HH:mm-HH:mm，其中 HH 为 0-23，mm 为 0-59
if (!onlineTime.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]-([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
        "在线时间格式不正确，应为：HH:mm-HH:mm（如：9:00-18:00 或 09:00-18:00），小时范围 0-23，分钟范围 0-59");
}

// 3. 时间范围合理性验证（开始时间必须早于结束时间）
String[] parts = onlineTime.split("-");
if (parts.length == 2) {
    String[] startParts = parts[0].split(":");
    String[] endParts = parts[1].split(":");
    if (startParts.length == 2 && endParts.length == 2) {
        int startHour = Integer.parseInt(startParts[0]);
        int startMinute = Integer.parseInt(startParts[1]);
        int endHour = Integer.parseInt(endParts[0]);
        int endMinute = Integer.parseInt(endParts[1]);
        
        int startTotalMinutes = startHour * 60 + startMinute;
        int endTotalMinutes = endHour * 60 + endMinute;
        
        if (startTotalMinutes >= endTotalMinutes) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "开始时间必须早于结束时间");
        }
    }
}
```

### 4.3 正则表达式详解

**正则表达式**：`^([0-1]?[0-9]|2[0-3]):[0-5][0-9]-([0-1]?[0-9]|2[0-3]):[0-5][0-9]$`

**组成部分**：
- `^`：字符串开始
- `([0-1]?[0-9]|2[0-3])`：匹配小时
  - `[0-1]?[0-9]`：0-19（可选的前导0）
  - `|`：或
  - `2[0-3]`：20-23
- `:`：冒号分隔符
- `[0-5][0-9]`：匹配分钟（00-59）
- `-`：连字符分隔符
- `([0-1]?[0-9]|2[0-3])`：匹配结束时间的小时
- `:`：冒号分隔符
- `[0-5][0-9]`：匹配结束时间的分钟
- `$`：字符串结束

**验证范围**：
- 小时：0-23
- 分钟：0-59
- 格式：HH:mm-HH:mm

### 4.4 异常处理模式

采用统一的异常处理模式，确保`ResponseStatusException`能够正确传播：

```java
try {
    // 业务逻辑
    // ...
    return R.ok("信息更新成功");
} catch (ResponseStatusException e) {
    throw e;  // 重新抛出，保持状态码
} catch (Exception e) {
    logger.error("更新老师信息失败: {}", e.getMessage(), e);
    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
        "更新信息失败: " + e.getMessage());
}
```

### 4.5 HTTP状态码选择原则

- **401 (UNAUTHORIZED)**：未认证、Token无效、用户未登录
- **403 (FORBIDDEN)**：已认证但无权限（非老师用户访问、userType为null）
- **404 (NOT_FOUND)**：请求的资源不存在（用户不存在）
- **400 (BAD_REQUEST)**：客户端请求参数错误（在线时间格式错误、在线时间为空、时间范围不合理）
- **405 (METHOD_NOT_ALLOWED)**：HTTP方法不允许（GET请求访问POST接口）
- **500 (INTERNAL_SERVER_ERROR)**：服务器内部错误、数据库操作失败

## 五、测试验证

所有修正已通过单元测试验证，测试用例位于`TeacherControllerTest.java`：

1. ✅ 未携带Authorization访问`/teacher/update-info` → 返回401
2. ✅ JWT无效 → 返回401
3. ✅ Token对应老师在数据库不存在 → 返回404
4. ✅ 非老师角色访问`/teacher/update-info` → 返回403
5. ✅ Token有效但userType为空 → 返回403
6. ✅ 在线时间格式错误 → 返回400
7. ✅ 在线时间包含非法字符 → 返回400
8. ✅ 在线时间为空 → 返回400
9. ✅ 在线时间为99:99-99:99等非法值 → 返回400
10. ✅ GET请求访问POST接口 → 返回405

**测试结果**：10个测试用例全部通过，修正成功。

## 六、修正效果

### 6.1 符合RESTful规范

修正后的API符合RESTful设计规范，HTTP状态码准确反映请求结果：
- 认证错误返回401
- 授权错误返回403
- 资源不存在返回404
- 参数错误返回400
- 方法不允许返回405
- 服务器错误返回500

### 6.2 提升安全性

通过严格的正则表达式验证，防止：
- SQL注入攻击（如"9:00-18:00; DROP TABLE"）
- XSS攻击（如包含脚本标签的输入）
- 非法字符注入
- 超出范围的值（如99:99）

### 6.3 改善用户体验

准确的HTTP状态码帮助前端：
- 401错误：提示用户重新登录
- 403错误：提示用户无权限访问
- 400错误：提示用户修正输入（如在线时间格式）
- 405错误：提示使用正确的HTTP方法

### 6.4 数据完整性保障

通过多层验证确保：
- 在线时间格式正确
- 时间范围合理（开始时间早于结束时间）
- 小时和分钟在有效范围内
- 必填字段不能为空

## 七、安全增强说明

### 7.1 正则表达式安全

使用严格的正则表达式：
- 只允许数字、冒号和连字符
- 限制小时和分钟的有效范围
- 防止非法字符注入
- 确保输入数据的格式和范围符合预期

### 7.2 输入验证策略

采用多层验证策略：
1. **非空验证**：确保必填字段不为空
2. **格式验证**：使用正则表达式验证格式
3. **范围验证**：验证时间值的合理性
4. **业务逻辑验证**：验证开始时间早于结束时间

### 7.3 防御性编程

- 检查userType是否为null
- 验证时间范围合理性
- 记录错误日志，便于问题排查
- 统一的异常处理机制

## 八、总结

本次修正统一了TeacherController的错误处理机制，使用`ResponseStatusException`替代原有的`R.error()`返回方式，确保所有错误情况都返回正确的HTTP状态码。修正涉及更新老师信息接口的10个错误场景，全部通过单元测试验证，符合RESTful API设计规范。

修正后的代码具有以下特点：
1. **统一的认证验证流程**：与其他Controller保持一致的认证验证逻辑
2. **严格的参数验证**：使用多层验证确保在线时间格式正确
3. **安全增强**：通过严格的正则表达式防止安全攻击
4. **清晰的错误分类**：根据错误类型返回相应的HTTP状态码
5. **良好的异常处理**：确保`ResponseStatusException`能够正确传播
6. **完善的日志记录**：记录关键操作和异常信息，便于问题排查

---

**修正日期**：2024年12月  
**修正人员**：开发团队  
**测试状态**：✅ 全部通过







