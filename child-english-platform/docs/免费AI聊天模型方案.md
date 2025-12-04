# 免费AI聊天模型方案 - 老师和家长联系功能

本指南提供了多种免费的AI对话模型方案，用于实现类似微信聊天的智能回复功能。

## 方案对比

| 方案 | 优点 | 缺点 | 适用场景 | 推荐度 |
|------|------|------|----------|--------|
| **ChatGLM-6B（本地）** | 完全免费、中文好、可本地部署 | 需要GPU/强CPU、部署复杂 | 数据敏感、大量使用 | ⭐⭐⭐⭐ |
| **Qwen（通义千问）API** | 免费额度、中文优秀、易集成 | 有使用限制、需要网络 | 快速集成、小规模使用 | ⭐⭐⭐⭐⭐ |
| **DeepSeek API** | 免费额度大、响应快 | 有使用限制 | 快速集成 | ⭐⭐⭐⭐ |
| **Ollama + Llama** | 完全免费、部署简单 | 中文支持一般 | 简单场景 | ⭐⭐⭐ |
| **本地Qwen模型** | 完全免费、中文优秀 | 需要资源 | 数据敏感 | ⭐⭐⭐⭐ |

---

## 🏆 方案一：通义千问API（最推荐）

### 优点
- ✅ **免费额度充足**：每月100万tokens（约50万汉字）
- ✅ **中文对话能力强**：专为中文优化
- ✅ **集成简单**：只需API调用，无需部署
- ✅ **响应速度快**：毫秒级响应
- ✅ **适合教育场景**：理解教育相关对话

### 免费额度
- 每月 **100万tokens** 免费
- 约等于 **50万汉字** 的对话
- 对于老师和家长联系功能完全够用

### 快速开始

#### 1. 注册账号并获取API Key

1. 访问：https://dashscope.aliyun.com/
2. 注册/登录阿里云账号
3. 进入 **模型服务** → **API-KEY管理**
4. 创建新的API Key

#### 2. 添加依赖

在 `pom.xml` 中添加：

```xml
<!-- HTTP客户端 -->
<dependency>
    <groupId>com.squareup.okhttp3</groupId>
    <artifactId>okhttp</artifactId>
    <version>4.12.0</version>
</dependency>
```

#### 3. 配置API Key

在 `application.yml` 中添加：

```yaml
# AI聊天模型配置
ai:
  chat:
    provider: qwen  # qwen/deepseek/chatglm
    qwen:
      api-key: ${QWEN_API_KEY:}  # 从环境变量获取
      api-url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
      model: qwen-turbo  # qwen-turbo（快速）或 qwen-plus（更准确）
      max-tokens: 2000
      temperature: 0.7
```

#### 4. 设置环境变量

**Windows (PowerShell):**
```powershell
$env:QWEN_API_KEY="sk-your-api-key-here"
```

**Linux/Mac:**
```bash
export QWEN_API_KEY="sk-your-api-key-here"
```

#### 5. 创建聊天服务

创建 `ChatService.java`：

```java
package com.childenglish.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class ChatService {
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${ai.chat.qwen.api-key:}")
    private String apiKey;
    
    @Value("${ai.chat.qwen.api-url:}")
    private String apiUrl;
    
    @Value("${ai.chat.qwen.model:qwen-turbo}")
    private String model;
    
    /**
     * 生成智能回复建议
     * @param userMessage 用户消息
     * @param chatHistory 聊天历史（可选）
     * @param role 角色（teacher/parent）
     * @return AI生成的回复建议
     */
    public String generateReply(String userMessage, String chatHistory, String role) {
        if (apiKey == null || apiKey.isEmpty()) {
            logger.warn("Qwen API Key未配置，无法生成AI回复");
            return null;
        }
        
        try {
            // 构建提示词
            String systemPrompt = buildSystemPrompt(role);
            String prompt = buildPrompt(systemPrompt, userMessage, chatHistory);
            
            // 构建请求
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            
            Map<String, Object> input = new HashMap<>();
            input.put("messages", new Object[]{
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", prompt)
            });
            requestBody.put("input", input);
            
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("max_tokens", 2000);
            parameters.put("temperature", 0.7);
            requestBody.put("parameters", parameters);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            
            Request request = new Request.Builder()
                .url(apiUrl)
                .post(RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8")))
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    logger.error("Qwen API调用失败: {}", response.body().string());
                    return null;
                }
                
                String responseBody = response.body().string();
                Map<String, Object> result = objectMapper.readValue(responseBody, Map.class);
                
                // 解析响应
                Map<String, Object> output = (Map<String, Object>) result.get("output");
                if (output != null) {
                    Map<String, Object> choices = (Map<String, Object>) ((java.util.List<?>) output.get("choices")).get(0);
                    Map<String, Object> message = (Map<String, Object>) choices.get("message");
                    return (String) message.get("content");
                }
                
                return null;
            }
            
        } catch (Exception e) {
            logger.error("生成AI回复失败", e);
            return null;
        }
    }
    
    private String buildSystemPrompt(String role) {
        if ("teacher".equals(role)) {
            return "你是一位专业的英语老师，负责与家长沟通孩子的学习情况。回复要专业、友好、简洁，重点突出孩子的学习进步和需要改进的地方。";
        } else {
            return "你是一位关心孩子学习的家长，与老师沟通时要礼貌、尊重，重点询问孩子的学习情况和需要配合的事项。";
        }
    }
    
    private String buildPrompt(String systemPrompt, String userMessage, String chatHistory) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下对话，生成一条合适的回复建议（50字以内，要自然、友好）：\n\n");
        
        if (chatHistory != null && !chatHistory.isEmpty()) {
            prompt.append("对话历史：\n").append(chatHistory).append("\n\n");
        }
        
        prompt.append("最新消息：").append(userMessage).append("\n\n");
        prompt.append("请生成回复：");
        
        return prompt.toString();
    }
}
```

#### 6. 创建Controller

创建 `ChatController.java`：

```java
package com.childenglish.controller;

import com.childenglish.service.ChatService;
import com.childenglish.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    
    @Autowired
    private ChatService chatService;
    
    /**
     * 生成智能回复建议
     */
    @PostMapping("/suggest")
    public R<String> suggestReply(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");
        String chatHistory = request.get("history");
        String role = request.get("role"); // teacher 或 parent
        
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return R.error("消息内容不能为空");
        }
        
        String suggestion = chatService.generateReply(
            userMessage, 
            chatHistory, 
            role != null ? role : "teacher"
        );
        
        if (suggestion == null) {
            return R.error("生成回复失败，请稍后重试");
        }
        
        return R.ok("生成成功").data(suggestion);
    }
}
```

---

## 方案二：DeepSeek API（备选）

### 优点
- ✅ **免费额度大**：每月1000万tokens
- ✅ **响应速度快**
- ✅ **中文支持好**

### 快速集成

1. 注册：https://platform.deepseek.com/
2. 获取API Key
3. 修改配置：

```yaml
ai:
  chat:
    provider: deepseek
    deepseek:
      api-key: ${DEEPSEEK_API_KEY:}
      api-url: https://api.deepseek.com/v1/chat/completions
      model: deepseek-chat
```

---

## 方案三：ChatGLM-6B本地部署

### 优点
- ✅ **完全免费**：无API费用
- ✅ **数据隐私**：本地部署，数据不上传
- ✅ **中文优秀**：专为中文优化

### 缺点
- ⚠️ 需要GPU（推荐）或强CPU
- ⚠️ 部署相对复杂
- ⚠️ 响应速度较慢（2-5秒）

### 部署步骤

#### 1. 安装依赖

```bash
pip install transformers torch
```

#### 2. 创建Python服务

创建 `chatglm-service.py`：

```python
from flask import Flask, request, jsonify
from transformers import AutoTokenizer, AutoModel
import torch

app = Flask(__name__)

# 加载ChatGLM-6B模型（INT4量化版）
print("正在加载ChatGLM-6B模型...")
tokenizer = AutoTokenizer.from_pretrained("THUDM/chatglm-6b-int4", trust_remote_code=True)
model = AutoModel.from_pretrained("THUDM/chatglm-6b-int4", trust_remote_code=True).half().cuda()
model = model.eval()
print("模型加载完成！")

@app.route('/chat', methods=['POST'])
def chat():
    try:
        data = request.json
        user_message = data.get('message', '')
        history = data.get('history', [])
        role = data.get('role', 'teacher')
        
        # 构建提示词
        system_prompt = "你是一位专业的英语老师，负责与家长沟通孩子的学习情况。" if role == 'teacher' else "你是一位关心孩子学习的家长。"
        prompt = f"{system_prompt}\n\n用户消息：{user_message}\n\n请生成一条合适的回复（50字以内）："
        
        # 生成回复
        response, history = model.chat(tokenizer, prompt, history=history)
        
        return jsonify({
            'success': True,
            'reply': response,
            'history': history
        })
    except Exception as e:
        return jsonify({'error': str(e)}), 500

@app.route('/health', methods=['GET'])
def health():
    return jsonify({'status': 'ok', 'model': 'chatglm-6b-int4'})

if __name__ == '__main__':
    print("ChatGLM服务启动在 http://localhost:5001")
    app.run(host='0.0.0.0', port=5001, debug=False)
```

#### 3. Java调用

在 `ChatService.java` 中添加本地调用方法：

```java
public String generateReplyLocal(String userMessage, String chatHistory, String role) {
    try {
        String url = "http://localhost:5001/chat";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("message", userMessage);
        requestBody.put("history", parseHistory(chatHistory));
        requestBody.put("role", role);
        
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        Request request = new Request.Builder()
            .url(url)
            .post(RequestBody.create(jsonBody, MediaType.get("application/json")))
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            Map<String, Object> result = objectMapper.readValue(response.body().string(), Map.class);
            return (String) result.get("reply");
        }
    } catch (Exception e) {
        logger.error("本地ChatGLM调用失败", e);
        return null;
    }
}
```

---

## 前端集成示例

在 `ContactParent.vue` 和 `ContactTeacher.vue` 中添加AI回复建议功能：

```javascript
// 添加AI回复建议按钮
<button class="ai-suggest-btn" @click="getAISuggestion" :disabled="!newMessage.trim()">
  ✨ AI建议
</button>

// 添加方法
methods: {
  async getAISuggestion() {
    if (!this.newMessage.trim() || !this.selectedParent) return;
    
    try {
      const response = await childEnglishApi.getChatSuggestion({
        message: this.newMessage,
        history: this.formatChatHistory(),
        role: 'teacher' // 或 'parent'
      });
      
      if (response && response.data) {
        // 显示AI建议弹窗或直接填充
        this.showAISuggestion(response.data);
      }
    } catch (error) {
      console.error('获取AI建议失败:', error);
    }
  },
  
  formatChatHistory() {
    // 格式化最近5条消息作为历史
    return this.messages.slice(-5).map(m => 
      `${m.isOwn ? '我' : this.selectedParent.name}: ${m.text}`
    ).join('\n');
  },
  
  showAISuggestion(suggestion) {
    // 显示建议，用户可以选择使用
    if (confirm(`AI建议回复：\n\n${suggestion}\n\n是否使用此建议？`)) {
      this.newMessage = suggestion;
    }
  }
}
```

---

## 推荐方案

### 对于您的项目，我推荐：

1. **首选：通义千问API**
   - 免费额度充足（每月100万tokens）
   - 集成简单，无需部署
   - 中文对话能力强
   - 适合快速上线

2. **备选：DeepSeek API**
   - 如果通义千问额度不够用
   - 免费额度更大（1000万tokens）

3. **长期方案：ChatGLM-6B本地部署**
   - 如果数据隐私要求高
   - 如果使用量非常大
   - 如果有GPU资源

---

## 使用建议

### 功能实现方式

1. **智能回复建议**（推荐）
   - 用户输入消息后，点击"AI建议"按钮
   - AI生成回复建议，用户可以选择使用或编辑
   - 不完全自动化，保持人工控制

2. **自动回复**（谨慎使用）
   - 仅用于常见问题
   - 需要设置关键词触发
   - 重要消息仍需人工处理

3. **消息分析**
   - 分析消息情感
   - 提取关键信息
   - 提供消息摘要

---

## 注意事项

1. **API密钥安全**：不要提交到代码仓库，使用环境变量
2. **使用限制**：注意免费额度限制，设置监控
3. **错误处理**：实现降级策略，AI失败时不影响正常聊天
4. **用户体验**：AI建议应该是可选的，不要强制使用
5. **内容审核**：对AI生成的内容进行适当审核

---

## 测试

```bash
# 测试通义千问API
curl -X POST http://localhost:8080/api/chat/suggest \
  -H "Content-Type: application/json" \
  -d '{
    "message": "老师，小明最近学习怎么样？",
    "role": "teacher"
  }'
```

---

## 更多资源

- 通义千问文档：https://help.aliyun.com/zh/dashscope/
- DeepSeek文档：https://platform.deepseek.com/docs
- ChatGLM GitHub：https://github.com/THUDM/ChatGLM-6B

