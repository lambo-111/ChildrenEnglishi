# Redis存储策略说明

## 概述

Redis在本系统中承担多种角色：缓存、会话存储、分布式锁、限流等。系统采用分层缓存策略，根据数据类型和访问特性，配置不同的过期时间和存储策略。

## 存储策略分类

### 1. 永久存储（Permanent Storage）

**过期时间**: 无（Duration.ZERO）

**适用场景**: 系统配置、字典数据、文件元数据、用户偏好等需要永久存储的数据

**说明**: 这些数据存储在Redis中作为数据库使用，而不是临时缓存。数据不会自动过期，需要手动管理。

**缓存名称**:
- `dictionary`: 字典数据
- `system-config`: 系统配置
- `business-rule`: 业务规则
- `file-metadata`: 文件元数据
- `file-mapping`: 文件名映射
- `user-preference`: 用户偏好设置
- `user-settings`: 用户设置

**使用示例**:
```java
@Cacheable(value = "dictionary", key = "#type")
public Dictionary getDictionary(String type) {
    // 从数据库查询字典数据
}
```

### 2. 静态资源缓存（Static Resource Cache）

**过期时间**: 30天

**适用场景**: 图片、音频、视频等静态文件的元数据和访问路径

**说明**: 实际文件内容存储在文件系统或对象存储中，Redis只存储元数据（如文件路径、大小、类型等）。

**缓存名称**:
- `static`: 静态资源
- `file`: 文件访问路径和元数据
- `image`: 图片元数据
- `audio`: 音频元数据
- `video`: 视频元数据

**使用示例**:
```java
@Cacheable(value = "file", key = "#fileId")
public FileMetadata getFileMetadata(String fileId) {
    // 查询文件元数据
}
```

### 3. 动态资源缓存（Dynamic Resource Cache）

**过期时间**: 12小时（默认）

**适用场景**: 用户信息、课程信息、实时数据等

**说明**: 这是默认缓存策略，适用于大多数业务数据。数据会定期刷新，保证相对实时性。

**使用示例**:
```java
@Cacheable(value = "user", key = "#userId")
public User getUser(Long userId) {
    // 查询用户信息
}
```

### 4. 热点数据缓存（Hot Data Cache）

**过期时间**: 7天

**适用场景**: 热门课程、推荐内容等访问频率高但更新不频繁的数据

**缓存名称**:
- `hot`: 热点数据
- `recommendation`: 推荐内容
- `popular`: 热门内容

**使用示例**:
```java
@Cacheable(value = "recommendation", key = "#userId")
public List<Course> getRecommendations(Long userId) {
    // 查询推荐课程
}
```

### 5. 会话数据缓存（Session Cache）

**过期时间**: 2小时

**适用场景**: 用户会话、在线状态等临时数据

**缓存名称**:
- `session`: 会话数据
- `online`: 在线状态
- `user-session`: 用户会话

**使用示例**:
```java
@Cacheable(value = "session", key = "#sessionId")
public SessionInfo getSession(String sessionId) {
    // 查询会话信息
}
```

## 序列化配置

### Key序列化

使用 `StringRedisSerializer`，所有key都是字符串类型。

### Value序列化

使用 `GenericJackson2JsonRedisSerializer`，支持复杂对象的JSON序列化。

### 空值处理

配置为 `disableCachingNullValues()`，不缓存null值，避免缓存穿透。

## Redis数据结构使用

### 1. String（字符串）

**用途**: 简单的键值对存储

**示例**:
```java
// 设置缓存
redisService.set("user:123", userInfo, 12, TimeUnit.HOURS);

// 获取缓存
UserInfo user = (UserInfo) redisService.get("user:123");

// 设置过期时间
redisService.expire("user:123", 24, TimeUnit.HOURS);
```

### 2. Hash（哈希表）

**用途**: 存储对象的多个字段

**示例**:
```java
// 存储哈希表
redisService.hSet("user:profile:123", "name", "张三");
redisService.hSet("user:profile:123", "age", "25");

// 获取哈希表值
String name = (String) redisService.hGet("user:profile:123", "name");
```

### 3. Set（集合）

**用途**: 存储不重复的元素集合

**示例**:
```java
// 添加到集合
redisService.sAdd("online:users", userId1, userId2);

// 判断是否在线
Boolean isOnline = redisService.sIsMember("online:users", userId);

// 获取在线用户数
Long count = redisService.sSize("online:users");
```

### 4. ZSet（有序集合）

**用途**: 存储带分数的有序集合，用于排行榜、限流等

**示例**:
```java
// 添加到有序集合（排行榜）
redisService.zAdd("course:ranking", courseId, score);

// 获取排名
Long rank = redisService.zReverseRank("course:ranking", courseId);

// 获取Top 10
Set<Object> top10 = redisService.zReverseRange("course:ranking", 0, 9);
```

### 5. List（列表）

**用途**: 存储有序列表，用于消息队列、历史记录等

**示例**:
```java
// 从右侧推入（队列）
redisService.lRightPush("message:queue", message);

// 从左侧弹出（消费）
Message msg = (Message) redisService.lLeftPop("message:queue");

// 获取列表长度
Long length = redisService.lSize("message:queue");
```

## 分布式锁

### 基本使用

```java
String lockKey = "lock:sync:user:123";
String lockValue = UUID.randomUUID().toString();

// 尝试获取锁（10秒超时）
Boolean locked = redisService.tryLock(lockKey, lockValue, 10, TimeUnit.SECONDS);

if (locked) {
    try {
        // 执行业务逻辑
    } finally {
        // 释放锁
        redisService.releaseLock(lockKey, lockValue);
    }
}
```

### 带重试的锁

```java
// 最多重试5次，每次间隔100毫秒
Boolean locked = redisService.tryLockWithRetry(
    lockKey, lockValue, 10, TimeUnit.SECONDS, 5, 100
);
```

## 限流功能

### 滑动窗口限流

```java
// 限制每分钟最多100个请求
Boolean allowed = redisService.slidingWindowRateLimit(
    "rate:limit:api:login",  // key
    60,                       // 窗口大小（秒）
    100                       // 最大请求数
);

if (!allowed) {
    throw new RateLimitException("请求过于频繁，请稍后再试");
}
```

## Key命名规范

### 命名规则

采用层级结构，使用冒号（`:`）分隔：

```
{类型}:{业务}:{标识}
```

### 示例

- `user:123`: 用户信息
- `session:abc123`: 会话信息
- `file:metadata:uuid-123`: 文件元数据
- `lock:sync:user:123`: 同步锁
- `rate:limit:api:login`: 限流key
- `sync:last_time:sys_user`: 最后同步时间

## 缓存更新策略

### 1. Cache-Aside（旁路缓存）

**流程**:
1. 查询时先查缓存
2. 缓存未命中则查数据库
3. 将结果写入缓存
4. 更新时先更新数据库，再删除缓存

**示例**:
```java
public User getUser(Long userId) {
    // 1. 先查缓存
    User user = (User) redisService.get("user:" + userId);
    if (user != null) {
        return user;
    }
    
    // 2. 查数据库
    user = userMapper.selectById(userId);
    
    // 3. 写入缓存
    if (user != null) {
        redisService.set("user:" + userId, user, 12, TimeUnit.HOURS);
    }
    
    return user;
}

public void updateUser(User user) {
    // 1. 更新数据库
    userMapper.updateById(user);
    
    // 2. 删除缓存
    redisService.delete("user:" + user.getUserId());
}
```

### 2. Write-Through（写透）

更新时同时更新数据库和缓存。

### 3. Write-Back（写回）

先更新缓存，异步更新数据库（本系统未使用）。

## 缓存穿透、击穿、雪崩

### 缓存穿透

**问题**: 查询不存在的数据，每次都查数据库

**解决方案**:
- 缓存空值（设置较短的过期时间）
- 使用布隆过滤器

### 缓存击穿

**问题**: 热点key过期，大量请求同时查数据库

**解决方案**:
- 使用分布式锁，只允许一个请求查数据库
- 设置热点数据永不过期，或异步更新

### 缓存雪崩

**问题**: 大量key同时过期，导致数据库压力激增

**解决方案**:
- 设置随机过期时间（在基础时间上增加随机值）
- 使用多级缓存
- 限流降级

## 监控和维护

### 监控指标

1. **内存使用率**: 监控Redis内存使用，避免OOM
2. **命中率**: 监控缓存命中率，优化缓存策略
3. **Key数量**: 监控key数量，避免key过多
4. **过期key数量**: 监控过期key清理情况

### 维护操作

#### 清理缓存

```java
// 删除单个key
redisService.delete("user:123");

// 批量删除（使用通配符需要自己实现）
Set<String> keys = redisTemplate.keys("user:*");
redisService.delete(keys);
```

#### 查看缓存信息

```java
// 判断key是否存在
Boolean exists = redisService.hasKey("user:123");

// 获取剩余过期时间
Long ttl = redisService.getExpire("user:123", TimeUnit.SECONDS);
```

## 配置说明

### application.yml配置

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: 
    database: 0
    timeout: 3000ms
    lettuce:
      pool:
        max-active: 20
        max-idle: 10
        min-idle: 2
        max-wait: 1000ms
```

### CacheConfig配置

配置文件位置: `src/main/java/com/childenglish/config/CacheConfig.java`

主要配置项:
- 永久存储配置（无过期时间）
- 静态资源缓存（30天）
- 动态资源缓存（12小时，默认）
- 热点数据缓存（7天）
- 会话数据缓存（2小时）

## 最佳实践

1. **合理设置过期时间**: 根据数据更新频率设置合适的过期时间
2. **避免大key**: 单个key的value不要过大（建议小于10KB）
3. **使用批量操作**: 减少网络往返次数
4. **避免缓存穿透**: 对不存在的key也进行缓存（设置较短过期时间）
5. **监控和告警**: 设置内存使用率、命中率等监控告警
6. **定期清理**: 定期清理无用的key，避免内存泄漏
7. **使用连接池**: 合理配置连接池参数，避免连接数过多

## 相关文件

- 配置类: `src/main/java/com/childenglish/config/CacheConfig.java`
- 服务类: `src/main/java/com/childenglish/service/RedisService.java`
- 会话配置: `src/main/java/com/childenglish/config/RedisSessionConfig.java`
- 配置文件: `src/main/resources/application.yml`
