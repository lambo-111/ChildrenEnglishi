# 修复Whisper服务500错误

## 问题描述

Whisper服务已启动，健康检查通过，但`/transcribe-url`端点返回500错误。

## 已修复的问题

### 1. 错误处理不完善
- **问题**：原代码使用`urllib.request.urlretrieve`，错误信息不够详细
- **修复**：改用`requests`库，添加详细的错误日志和异常处理

### 2. 缺少详细日志
- **问题**：无法追踪识别过程中的具体错误
- **修复**：添加了详细的日志输出，包括：
  - 下载音频文件的进度
  - 识别过程的开始和结束
  - 错误发生的具体位置和原因

### 3. 响应格式不一致
- **问题**：错误响应格式与成功响应不一致
- **修复**：统一使用`{'success': True/False, 'lyrics': [...], 'error': '...'}`格式

## 修复内容

### whisper-service.py

1. **导入requests库**
   ```python
   import requests
   import traceback
   ```

2. **改进下载逻辑**
   - 使用`requests.get()`代替`urllib.request.urlretrieve()`
   - 添加超时设置（30秒）
   - 添加流式下载支持
   - 添加详细的错误处理

3. **改进识别逻辑**
   - 添加模型检查
   - 添加详细的日志输出
   - 改进异常处理

4. **改进错误响应**
   - 统一错误响应格式
   - 返回详细的错误信息

## 使用方法

### 1. 更新依赖

确保已安装`requests`库：
```bash
pip install requests>=2.25.0
```

或使用requirements.txt：
```bash
pip install -r requirements.txt
```

### 2. 重启Whisper服务

停止当前服务（Ctrl+C），然后重新启动：
```bash
python whisper-service.py
```

或双击运行：`启动Whisper服务.bat`

### 3. 测试服务

访问健康检查：
```
http://localhost:5000/health
```

应该返回：
```json
{"status":"ok","model":"whisper-base","loaded":true}
```

### 4. 查看日志

现在Whisper服务会输出详细的日志，包括：
- 收到识别请求
- 下载音频文件进度
- 识别过程
- 错误信息（如果有）

## 常见错误及解决方法

### 错误1：下载音频文件失败

**日志示例**：
```
✗ 下载音频文件失败: Connection refused
```

**解决方法**：
1. 检查音频URL是否可以访问（在浏览器中打开测试）
2. 检查后端服务是否运行（http://localhost:8080）
3. 检查音频文件是否存在

### 错误2：识别音频失败

**日志示例**：
```
✗ 识别音频失败: [Errno 2] No such file or directory
```

**解决方法**：
1. 检查临时文件是否创建成功
2. 检查音频文件格式是否支持（mp3, wav, m4a等）
3. 检查音频文件是否损坏

### 错误3：Whisper模型未加载

**日志示例**：
```
✗ Whisper模型未加载
```

**解决方法**：
1. 等待模型加载完成（首次启动需要时间）
2. 检查模型文件是否下载成功
3. 重新启动服务

## 验证修复

1. **查看Whisper服务日志**，应该看到：
   ```
   收到识别请求，音频URL: http://localhost:8080/file/download/xxx.mp3
   开始下载音频文件: http://localhost:8080/file/download/xxx.mp3
   音频文件下载成功，大小: xxxx bytes
   开始识别音频: /tmp/xxx.mp3
   识别完成，共 x 个片段
   ✓ 识别成功，共 x 行歌词
   ```

2. **查看后端日志**，应该看到：
   ```
   本地Whisper识别成功，共 x 行歌词
   ```

3. **前端应该显示**：
   - 识别成功，歌词正常显示
   - 或识别失败，显示具体错误信息

## 如果仍然失败

1. **查看Whisper服务控制台**，查找详细的错误信息
2. **查看后端日志**，查找调用Whisper服务的错误
3. **测试音频URL**，在浏览器中打开音频URL，确认可以访问
4. **检查音频文件**，确认文件格式和大小是否支持


