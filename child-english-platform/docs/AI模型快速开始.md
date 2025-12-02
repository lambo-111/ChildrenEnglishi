# AI模型快速开始指南

## 使用OpenAI Whisper API（推荐）

### 步骤1：获取API密钥

1. 访问 https://platform.openai.com/
2. 注册/登录账号
3. 进入 **API Keys** 页面：https://platform.openai.com/api-keys
4. 点击 **"Create new secret key"** 创建新的API密钥
5. 复制API密钥（格式：`sk-xxx...`）

### 步骤2：配置环境变量

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="sk-your-api-key-here"
```

**Windows (CMD):**
```cmd
set OPENAI_API_KEY=sk-your-api-key-here
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="sk-your-api-key-here"
```

### 步骤3：配置AI提供商

在 `application.yml` 中已经添加了配置，默认使用 `openai`：

```yaml
ai:
  provider: openai  # 或设置为 baidu/tencent/local
  openai:
    api-key: ${OPENAI_API_KEY:}  # 从环境变量获取
    model: whisper-1
    timeout: 300000  # 5分钟
```

### 步骤4：重启应用

重启Spring Boot应用，系统会自动使用OpenAI Whisper API进行歌词识别。

## 测试

1. 上传一个音频文件到音频库
2. 系统会自动识别歌词（异步进行）
3. 或者点击"识别歌词"按钮手动触发
4. 在播放界面查看识别结果

## 费用说明

OpenAI Whisper API 按使用量计费：
- **Whisper模型**：$0.006 / 分钟
- 例如：识别一个3分钟的音频，费用约为 $0.018（约0.13元）

## 注意事项

1. **API密钥安全**：不要将API密钥提交到代码仓库
2. **费用控制**：建议在OpenAI平台设置使用限额
3. **网络要求**：需要能够访问 `api.openai.com`
4. **文件大小**：最大支持25MB的音频文件

## 如果遇到问题

### 问题1：404错误
- **原因**：API路径不正确或后端服务未启动
- **解决**：检查后端服务是否正常运行，确认API路径为 `/audio-library/audios/{id}/recognize-lyrics`

### 问题2：API密钥无效
- **原因**：环境变量未设置或API密钥错误
- **解决**：检查环境变量是否正确设置，确认API密钥格式为 `sk-xxx`

### 问题3：网络连接失败
- **原因**：无法访问OpenAI API（可能需要代理）
- **解决**：配置代理或使用国内AI服务（百度、腾讯云）

## 使用其他AI服务

### 百度语音识别

1. 访问 https://cloud.baidu.com/
2. 创建语音识别应用
3. 获取 AppID、API Key、Secret Key
4. 设置环境变量：
   ```bash
   export BAIDU_APP_ID="your-app-id"
   export BAIDU_API_KEY="your-api-key"
   export BAIDU_SECRET_KEY="your-secret-key"
   ```
5. 修改 `application.yml`：
   ```yaml
   ai:
     provider: baidu
   ```

### 本地Whisper部署

如果需要使用本地Whisper（免费但需要GPU）：

1. 安装Python和Whisper：
   ```bash
   pip install openai-whisper
   ```

2. 创建Python服务（参考 `docs/AI模型集成指南.md`）

3. 修改 `application.yml`：
   ```yaml
   ai:
     provider: local
   ```

## 更多信息

详细集成指南请参考：`docs/AI模型集成指南.md`

