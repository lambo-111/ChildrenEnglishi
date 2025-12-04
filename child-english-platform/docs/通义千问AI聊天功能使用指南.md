# 通义千问AI聊天功能使用指南

本指南介绍如何在老师和家长联系功能中使用AI智能回复建议功能。

## 功能说明

在老师和家长联系功能中，添加了AI智能回复建议功能：
- 用户输入消息后，可以点击"✨ AI建议"按钮
- AI会根据消息内容和聊天历史生成回复建议
- 用户可以选择使用建议、编辑后使用，或忽略建议

## 配置步骤

### 1. 注册通义千问账号并获取API Key

1. 访问：https://dashscope.aliyun.com/
2. 注册/登录阿里云账号
3. 进入 **模型服务** → **API-KEY管理**
4. 创建新的API Key（格式：`sk-xxx...`）

### 2. 配置环境变量

**Windows (PowerShell):**
```powershell
$env:QWEN_API_KEY="sk-your-api-key-here"
```

**Windows (CMD):**
```cmd
set QWEN_API_KEY=sk-your-api-key-here
```

**Linux/Mac:**
```bash
export QWEN_API_KEY="sk-your-api-key-here"
```

### 3. 配置application.yml（可选）

如果需要修改默认配置，可以在 `src/main/resources/application.yml` 中修改：

```yaml
ai:
  chat:
    provider: qwen  # qwen/deepseek
    qwen:
      api-key: ${QWEN_API_KEY:}  # 从环境变量获取
      model: qwen-turbo  # qwen-turbo（快速）或 qwen-plus（更准确）
      max-tokens: 2000
      temperature: 0.7
```

### 4. 重启应用

配置完成后，重启Spring Boot应用。

## 使用方法

### 老师端（ContactParent.vue）

1. 打开"联系家长"页面
2. 选择要联系的家长
3. 输入消息内容
4. 点击"✨ AI建议"按钮
5. 查看AI生成的回复建议
6. 选择是否使用建议

### 家长端（ContactTeacher.vue）

1. 打开"联系老师"页面
2. 选择要联系的老师
3. 输入消息内容
4. 点击"✨ AI建议"按钮
5. 查看AI生成的回复建议
6. 选择是否使用建议

## API接口说明

### 获取AI回复建议

**接口地址：** `POST /api/chat/suggest`

**请求参数：**
```json
{
  "message": "老师，小明最近学习怎么样？",  // 必填：用户消息
  "history": "我: 您好\n老师: 您好，有什么问题吗？",  // 可选：聊天历史
  "role": "teacher"  // 可选：角色，teacher或parent，默认teacher
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "生成成功",
  "data": "您好！小明最近学习很认真，特别是在单词游戏方面进步很大。"
}
```

## 免费额度说明

通义千问API提供：
- **每月100万tokens免费额度**
- 约等于 **50万汉字** 的对话
- 对于老师和家长联系功能完全够用

## 故障排查

### 问题1：AI建议按钮点击无反应

**可能原因：**
- API Key未配置
- 网络连接问题
- 后端服务未启动

**解决方法：**
1. 检查环境变量 `QWEN_API_KEY` 是否设置
2. 检查后端服务是否正常运行
3. 查看浏览器控制台错误信息
4. 查看后端日志

### 问题2：提示"生成回复失败"

**可能原因：**
- API Key无效或过期
- 免费额度已用完
- 网络连接问题

**解决方法：**
1. 检查API Key是否正确
2. 登录 https://dashscope.aliyun.com/ 查看额度使用情况
3. 检查网络连接
4. 查看后端日志获取详细错误信息

### 问题3：AI回复质量不佳

**解决方法：**
1. 尝试使用 `qwen-plus` 模型（更准确但稍慢）
2. 提供更多聊天历史上下文
3. 调整提示词（修改 `ChatService.java` 中的 `buildSystemPrompt` 方法）

## 高级配置

### 切换模型

在 `application.yml` 中修改：

```yaml
ai:
  chat:
    qwen:
      model: qwen-plus  # 更准确但稍慢
```

### 调整回复长度

修改 `max-tokens` 参数：

```yaml
ai:
  chat:
    qwen:
      max-tokens: 1000  # 减少回复长度
```

### 调整创造性

修改 `temperature` 参数（0-1之间）：

```yaml
ai:
  chat:
    qwen:
      temperature: 0.5  # 降低创造性，回复更保守
```

## 使用DeepSeek API（备选）

如果通义千问额度不够，可以切换到DeepSeek：

1. 注册：https://platform.deepseek.com/
2. 获取API Key
3. 设置环境变量：`DEEPSEEK_API_KEY`
4. 修改配置：

```yaml
ai:
  chat:
    provider: deepseek
```

DeepSeek提供每月1000万tokens的免费额度。

## 注意事项

1. **API密钥安全**：不要将API密钥提交到代码仓库
2. **使用限制**：注意免费额度限制，设置监控
3. **错误处理**：AI失败时不影响正常聊天功能
4. **用户体验**：AI建议是可选的，用户可以选择不使用
5. **内容审核**：对AI生成的内容进行适当审核（可选）

## 测试

### 测试API接口

```bash
# 测试AI回复建议
curl -X POST http://localhost:8080/api/chat/suggest \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "message": "老师，小明最近学习怎么样？",
    "role": "teacher"
  }'
```

### 测试健康检查

```bash
curl http://localhost:8080/api/chat/health
```

## 更多信息

- 通义千问文档：https://help.aliyun.com/zh/dashscope/
- API参考：https://help.aliyun.com/zh/dashscope/developer-reference/api-details-9
- 免费额度说明：https://dashscope.aliyun.com/pricing

