# AI模型集成指南 - 歌词识别

本指南提供了多种AI模型集成方案，用于实现音频歌词识别功能。

## 方案对比

| 方案 | 优点 | 缺点 | 适用场景 |
|------|------|------|----------|
| OpenAI Whisper API | 准确率高、支持多语言、带时间轴 | 需要API密钥、有费用 | 国际项目、高准确率要求 |
| 百度语音识别 | 国内访问快、中文识别好 | 需要企业认证、有费用 | 国内项目、中文为主 |
| 腾讯云语音识别 | 国内访问快、价格适中 | 需要企业认证 | 国内项目 |
| 本地Whisper | 免费、数据隐私好 | 需要GPU、部署复杂 | 数据敏感、大量使用 |

## 方案一：OpenAI Whisper API（推荐）

### 1. 获取API密钥

1. 访问 https://platform.openai.com/
2. 注册/登录账号
3. 进入 API Keys 页面
4. 创建新的API密钥

### 2. 添加依赖

在 `pom.xml` 中添加：

```xml
<!-- OpenAI Java SDK -->
<dependency>
    <groupId>com.theokanning.openai-gpt3-java</groupId>
    <artifactId>service</artifactId>
    <version>0.18.0</version>
</dependency>
```

### 3. 配置API密钥

在 `application.yml` 中添加：

```yaml
# AI模型配置
ai:
  openai:
    api-key: ${OPENAI_API_KEY:}  # 从环境变量获取
    model: whisper-1  # Whisper模型
    timeout: 300000  # 5分钟超时
```

### 4. 设置环境变量

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="sk-your-api-key-here"
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="sk-your-api-key-here"
```

### 5. 实现代码

参考 `LyricsRecognitionService.java` 中的 `recognizeWithOpenAI` 方法。

## 方案二：百度语音识别API

### 1. 获取API密钥

1. 访问 https://cloud.baidu.com/
2. 注册/登录账号
3. 创建语音识别应用
4. 获取 AppID、API Key、Secret Key

### 2. 添加依赖

```xml
<!-- 百度语音识别SDK -->
<dependency>
    <groupId>com.baidu.aip</groupId>
    <artifactId>java-sdk</artifactId>
    <version>4.16.8</version>
</dependency>
```

### 3. 配置

```yaml
ai:
  baidu:
    app-id: ${BAIDU_APP_ID:}
    api-key: ${BAIDU_API_KEY:}
    secret-key: ${BAIDU_SECRET_KEY:}
```

### 4. 实现代码

参考 `LyricsRecognitionService.java` 中的 `recognizeWithBaidu` 方法。

## 方案三：本地Whisper部署

### 1. 安装Whisper

```bash
pip install openai-whisper
```

### 2. 创建Python服务

创建一个简单的Flask服务来调用Whisper：

```python
from flask import Flask, request, jsonify
import whisper
import os

app = Flask(__name__)
model = whisper.load_model("base")

@app.route('/transcribe', methods=['POST'])
def transcribe():
    audio_file = request.files['audio']
    result = model.transcribe(audio_file, word_timestamps=True)
    return jsonify(result)

if __name__ == '__main__':
    app.run(port=5000)
```

### 3. Java调用Python服务

在 `LyricsRecognitionService.java` 中调用Python服务。

## 使用说明

1. 选择适合的方案
2. 按照对应方案的步骤配置
3. 修改 `LyricsRecognitionService.java` 中的 `recognizeLyricsWithTimeline` 方法
4. 重启应用测试

## 注意事项

1. **API密钥安全**：不要将API密钥提交到代码仓库，使用环境变量
2. **费用控制**：设置API调用限制，避免意外高额费用
3. **错误处理**：实现重试机制和降级策略
4. **性能优化**：对于长音频，考虑分段处理

