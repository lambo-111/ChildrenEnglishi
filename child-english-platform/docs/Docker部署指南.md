# 少儿英语学习平台 - Docker 部署指南

## 一、环境要求

- **Docker**: 20.10+ 
- **Docker Compose**: 2.0+
- **内存**: 建议 8GB 以上
- **磁盘**: 建议 20GB 以上可用空间

## 二、安全配置（生产环境必须）

### 2.1 创建环境变量文件

```bash
# 复制示例文件
cp .env.example .env

# 编辑配置
vim .env
```

### 2.2 关键安全配置

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `DATA_ENCRYPTION_KEY` | 后端数据加密密钥（AES-CBC） | 内置默认值 |
| `VITE_DATA_ENCRYPTION_KEY` | 前端数据加密密钥 | 空 |
| `JASYPT_ENCRYPTOR_PASSWORD` | 配置文件加密密钥 | defaultEncryptKey |
| `APP_SECURITY_JWT_SECRET` | JWT签名密钥 | dev-jwt-secret |

### 2.3 安全特性说明

| 特性 | 实现 |
|------|------|
| **数据加密** | AES-256-CBC + 随机IV，密钥从环境变量注入 |
| **Shiro认证** | `/admin/**` 等敏感接口使用 `restAuthc` 认证 |
| **CSRF防护** | 所有写操作验证 CSRF Token |
| **限流** | IP + Token + 路径组合限流，上传接口更严格 |
| **前端权限** | 基于权限码（非角色）的按钮级控制 |

## 三、一键部署

### Windows 系统

```batch
# 双击运行或在命令行执行
docker-start-teacher.bat
```

### Linux/Mac 系统

```bash
chmod +x docker-start.sh
./docker-start.sh
```

## 三、服务架构

```
┌─────────────────────────────────────────────────────────────┐
│                        Nginx (前端)                          │
│                     端口: 8088 (HTTP)                        │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  静态资源服务 + 反向代理 + 负载均衡                      │   │
│  │  - 动静分离：静态文件直接返回，API请求代理到后端         │   │
│  │  - 负载均衡：ip_hash策略，支持多后端实例扩展            │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    Spring Boot 后端                          │
│                      端口: 8080                              │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  业务逻辑处理 + 数据访问 + 文件管理                      │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
          │                    │                    │
          ▼                    ▼                    ▼
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│   MySQL 8   │      │  Redis 7    │      │   Whisper   │
│  端口: 3308 │      │ 端口: 6379  │      │ 端口: 5000  │
│  主数据库   │      │ Session缓存 │      │ 语音识别    │
└─────────────┘      └─────────────┘      └─────────────┘
```

## 四、服务端口说明

| 服务 | 内部端口 | 外部端口 | 说明 |
|------|----------|----------|------|
| frontend (Nginx) | 80 | 8088 | 前端界面入口 |
| backend (Spring Boot) | 8080 | 8080 | 后端API服务 |
| mysql | 3306 | 3308 | MySQL数据库 |
| redis | 6379 | 6379 | Redis缓存 |
| whisper | 5000 | 5000 | 语音识别服务 |

## 五、Nginx 配置说明

### 5.1 负载均衡策略

```nginx
upstream backend_servers {
    ip_hash;  # 基于客户端IP的会话保持
    server backend:8080 weight=1 max_fails=3 fail_timeout=30s;
    keepalive 32;
}
```

- **ip_hash**: 确保同一客户端的请求始终路由到同一后端
- **weight**: 权重，用于调整请求分配比例
- **max_fails**: 最大失败次数，超过后标记为不可用
- **fail_timeout**: 失败超时时间

### 5.2 动静分离

| 资源类型 | 缓存策略 | 说明 |
|----------|----------|------|
| HTML | 不缓存 | 确保获取最新版本 |
| JS/CSS | 1年 | 带hash的文件可长期缓存 |
| 图片/字体 | 30天 | 静态资源中期缓存 |

### 5.3 代理策略

所有API请求通过Nginx反向代理到后端：
- `/api/*` - 通用API接口
- `/admin/*` - 管理员接口
- `/learning/*` - 学习模块接口
- `/parent/*` - 家长模块接口
- `/teacher/*` - 教师模块接口
- `/file/*` - 文件上传下载（支持大文件）
- `/ws/*` - WebSocket连接

## 六、数据库初始化

Docker首次启动时会自动执行：
1. `docker/mysql-init/01-init.sql` - 创建统计数据库
2. `src/main/resources/schema.sql` - 创建主数据库和初始数据

### 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 教师 | teacher_li | 123456 |
| 家长 | parent_zhang | 123456 |
| 学生 | child_xiaoming | 123456 |

## 七、常用命令

```bash
# 启动所有服务
docker-compose up -d

# 重新构建并启动
docker-compose up -d --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f              # 所有服务
docker-compose logs -f backend      # 仅后端
docker-compose logs -f frontend     # 仅前端

# 停止所有服务
docker-compose down

# 停止并删除数据卷（慎用！会删除数据库数据）
docker-compose down -v

# 进入容器
docker-compose exec backend bash
docker-compose exec mysql mysql -uroot -proot

# 重启单个服务
docker-compose restart backend
```

## 八、扩展配置

### 8.1 启用MinIO对象存储

```bash
docker-compose --profile minio up -d
```

### 8.2 多后端实例（水平扩展）

修改 `docker-compose.yml`，添加多个后端实例：

```yaml
backend2:
  build:
    context: .
    dockerfile: Dockerfile
  environment:
    # ... 同backend配置
  depends_on:
    mysql:
      condition: service_healthy
    redis:
      condition: service_healthy
```

修改 `nginx.conf` 的upstream：

```nginx
upstream backend_servers {
    ip_hash;
    server backend:8080 weight=1;
    server backend2:8080 weight=1;
    keepalive 32;
}
```

## 九、故障排查

### 9.1 服务启动失败

```bash
# 查看详细日志
docker-compose logs backend

# 检查容器状态
docker-compose ps
```

### 9.2 数据库连接失败

1. 确认MySQL容器已启动且健康
2. 检查网络连接：`docker-compose exec backend ping mysql`
3. 验证数据库：`docker-compose exec mysql mysql -uroot -proot -e "SHOW DATABASES;"`

### 9.3 前端无法访问后端

1. 检查Nginx配置是否正确
2. 查看Nginx日志：`docker-compose logs frontend`
3. 确认后端服务健康：`curl http://localhost:8080/health`

## 十、数据备份

### 备份MySQL数据

```bash
docker-compose exec mysql mysqldump -uroot -proot child_english > backup.sql
```

### 恢复MySQL数据

```bash
docker-compose exec -T mysql mysql -uroot -proot child_english < backup.sql
```

### 备份上传文件

```bash
# 上传的文件存储在 ./uploads 目录
cp -r ./uploads ./uploads_backup
```

## 十一、生产环境建议

1. **修改默认密码**: 修改MySQL、Redis的默认密码
2. **启用HTTPS**: 配置SSL证书
3. **限制端口暴露**: 仅暴露必要端口(如8088)
4. **配置日志轮转**: 避免日志文件过大
5. **监控告警**: 配置服务健康监控
6. **定期备份**: 配置自动备份策略
