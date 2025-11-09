# HTTPS配置说明

## 一、SSL/TLS证书获取

### 1.1 使用Let's Encrypt（免费）

```bash
# 安装certbot
sudo apt-get update
sudo apt-get install certbot python3-certbot-nginx

# 获取证书（自动配置Nginx）
sudo certbot --nginx -d yourdomain.com

# 证书会自动续期（certbot会创建定时任务）
```

### 1.2 使用阿里云SSL证书

1. 登录阿里云控制台
2. 进入SSL证书服务
3. 购买或申请免费证书
4. 下载证书文件（Nginx格式）
5. 上传到服务器

## 二、Nginx配置

### 2.1 配置文件位置

将 `nginx-https.conf.example` 复制为 `nginx.conf`：

```bash
cp nginx/nginx-https.conf.example nginx/nginx.conf
```

### 2.2 修改证书路径

编辑 `nginx/nginx.conf`，修改以下行：

```nginx
ssl_certificate      /path/to/your/certificate.crt;
ssl_certificate_key  /path/to/your/private.key;
```

替换为实际的证书文件路径，例如：

```nginx
ssl_certificate      /etc/nginx/ssl/certificate.crt;
ssl_certificate_key  /etc/nginx/ssl/private.key;
```

### 2.3 修改域名

将 `server_name localhost;` 替换为实际域名：

```nginx
server_name  yourdomain.com www.yourdomain.com;
```

## 三、安全配置说明

### 3.1 SSL协议

- 仅启用 TLSv1.2 和 TLSv1.3
- 禁用不安全的 SSLv2、SSLv3、TLSv1.0、TLSv1.1

### 3.2 加密套件

使用强加密套件：
- ECDHE-ECDSA-AES256-GCM-SHA384
- ECDHE-RSA-AES256-GCM-SHA384
- ECDHE-ECDSA-CHACHA20-POLY1305
- ECDHE-RSA-CHACHA20-POLY1305

### 3.3 HSTS

配置了HSTS响应头：
```
Strict-Transport-Security: max-age=31536000; includeSubDomains; preload
```

### 3.4 限流配置

- 每个IP最多10个并发连接
- 每个IP每秒最多10个请求（突发20个）

## 四、测试HTTPS配置

### 4.1 测试SSL配置

```bash
# 测试Nginx配置
nginx -t

# 重新加载配置
nginx -s reload

# 测试SSL连接
openssl s_client -connect localhost:443 -tls1_2
```

### 4.2 在线测试工具

- SSL Labs: https://www.ssllabs.com/ssltest/
- 输入域名进行测试，查看SSL配置评分

## 五、证书续期

### 5.1 Let's Encrypt自动续期

certbot会自动创建定时任务，证书到期前会自动续期。

手动续期：
```bash
sudo certbot renew
```

### 5.2 其他证书

根据证书提供商的要求进行续期。

## 六、注意事项

1. **生产环境**：必须使用HTTPS，将 `application.yml` 中的 `secure: false` 改为 `secure: true`
2. **证书路径**：确保证书文件权限正确（建议600）
3. **防火墙**：确保443端口已开放
4. **域名解析**：确保域名正确解析到服务器IP

## 七、开发环境

开发环境可以不使用HTTPS，但需要：
1. 保持 `secure: false` 配置
2. 使用HTTP访问
3. 生产环境部署前必须配置HTTPS

