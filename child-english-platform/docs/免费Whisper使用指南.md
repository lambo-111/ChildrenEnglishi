# 免费Whisper使用指南

## 快速开始（3步）

### 步骤1：安装Python和依赖

**Windows:**
1. 下载Python：https://www.python.org/downloads/
2. 安装时勾选 "Add Python to PATH"
3. 双击运行 `启动Whisper服务.bat`

**Linux/Mac:**
```bash
# 安装Python（如果还没有）
sudo apt install python3 python3-pip  # Ubuntu/Debian
# 或
brew install python3  # Mac

# 安装依赖
pip3 install -r requirements.txt

# 启动服务
python3 whisper-service.py
```

### 步骤2：启动Whisper服务

**Windows:**
```bash
双击运行: 启动Whisper服务.bat
```

**Linux/Mac:**
```bash
chmod +x 启动Whisper服务.sh
./启动Whisper服务.sh
```

服务启动后会显示：
```
==================================================
Whisper本地服务
==================================================
服务地址: http://localhost:5000
健康检查: http://localhost:5000/health
==================================================

正在加载Whisper模型（首次运行会下载模型，请耐心等待）...
✓ Whisper模型加载完成！

服务已启动，等待请求...
```

### 步骤3：配置应用

在 `application.yml` 中已经默认配置为使用本地Whisper：

```yaml
ai:
  provider: local  # 使用本地Whisper
  local:
    whisper-url: http://localhost:5000
```

重启Spring Boot应用即可！

## 常见问题

### Q1: 首次运行很慢？
**A:** 首次运行需要下载Whisper模型（约74MB），请耐心等待。下载完成后会缓存，后续启动会很快。

### Q2: 提示"未检测到Python"？
**A:** 
- Windows: 确保安装Python时勾选了"Add Python to PATH"
- Linux/Mac: 使用 `python3` 命令而不是 `python`

### Q3: 提示"ModuleNotFoundError: No module named 'whisper'"？
**A:** 运行以下命令安装依赖：
```bash
pip install -r requirements.txt
# 或
pip3 install -r requirements.txt
```

### Q4: 提示"ffmpeg not found"？
**A:** 需要安装FFmpeg：

**Windows:**
- 下载：https://ffmpeg.org/download.html
- 解压并添加到系统PATH

**Linux:**
```bash
sudo apt install ffmpeg
```

**Mac:**
```bash
brew install ffmpeg
```

### Q5: 识别速度慢？
**A:** 
- 使用更小的模型（如 `tiny`）会更快但准确率较低
- 如果有NVIDIA GPU，可以安装CUDA版本加速

### Q6: 如何修改模型大小？
**A:** 编辑 `whisper-service.py`，修改这一行：
```python
model = whisper.load_model("base")  # 改为 tiny/small/medium/large
```

### Q7: 如何识别中文？
**A:** 编辑 `whisper-service.py`，修改这一行：
```python
language="zh",  # 改为 "zh" 识别中文，或 None 自动检测
```

## 性能优化

### 使用GPU加速（可选）

如果有NVIDIA GPU：

```bash
# 卸载CPU版本
pip uninstall torch

# 安装CUDA版本（根据你的CUDA版本）
pip install torch torchvision torchaudio --index-url https://download.pytorch.org/whl/cu118
```

### 模型选择建议

| 模型 | 大小 | 速度 | 准确率 | 推荐场景 |
|------|------|------|--------|----------|
| tiny | 39MB | 最快 | 较低 | 快速测试 |
| base | 74MB | 快 | 中等 | **推荐** |
| small | 244MB | 中等 | 较高 | 准确率要求高 |
| medium | 769MB | 慢 | 高 | 高质量要求 |
| large | 1550MB | 很慢 | 最高 | 专业用途 |

## 测试服务

```bash
# 健康检查
curl http://localhost:5000/health

# 应该返回：
# {"status":"ok","model":"whisper-base","loaded":true}
```

## 费用对比

| 方案 | 费用 | 限制 |
|------|------|------|
| 本地Whisper | **完全免费** | 无限制 |
| OpenAI API | $0.006/分钟 | 需要API密钥 |
| 百度API | 按量计费 | 需要企业认证 |
| Google API | 免费60分钟/月 | 超出后收费 |

## 优势

✅ **完全免费** - 无任何费用  
✅ **无使用限制** - 想用多少用多少  
✅ **数据隐私** - 数据不上传到第三方  
✅ **离线可用** - 不需要网络连接（除了下载模型）  
✅ **高准确率** - Whisper是业界领先的语音识别模型  

## 下一步

1. 启动Whisper服务
2. 重启Spring Boot应用
3. 上传音频测试歌词识别功能

享受免费的AI歌词识别吧！🎉

