# 免费AI模型方案

## 方案一：本地Whisper（推荐，完全免费）

### 优点
- ✅ 完全免费，无API费用
- ✅ 数据隐私好，不上传到第三方
- ✅ 准确率高，支持多语言
- ✅ 支持带时间轴的识别

### 缺点
- ⚠️ 需要安装Python和Whisper
- ⚠️ 首次运行需要下载模型（约1-3GB）
- ⚠️ 需要一定的计算资源（CPU或GPU）

### 安装步骤

#### 1. 安装Python（如果还没有）

**Windows:**
- 下载：https://www.python.org/downloads/
- 安装时勾选 "Add Python to PATH"

**Linux/Mac:**
```bash
# 通常已预装，检查版本
python3 --version
```

#### 2. 安装Whisper

```bash
pip install openai-whisper
```

#### 3. 安装FFmpeg（音频处理）

**Windows:**
- 下载：https://ffmpeg.org/download.html
- 解压并添加到系统PATH

**Linux:**
```bash
sudo apt update
sudo apt install ffmpeg
```

**Mac:**
```bash
brew install ffmpeg
```

#### 4. 创建Python服务

创建文件：`whisper-service.py`

```python
from flask import Flask, request, jsonify
import whisper
import os
import tempfile
import json

app = Flask(__name__)

# 加载模型（首次运行会自动下载）
# 可选模型：tiny, base, small, medium, large
# base模型平衡了速度和准确率
print("正在加载Whisper模型...")
model = whisper.load_model("base")
print("模型加载完成！")

@app.route('/transcribe', methods=['POST'])
def transcribe():
    try:
        if 'audio' not in request.files:
            return jsonify({'error': '没有上传音频文件'}), 400
        
        audio_file = request.files['audio']
        
        # 保存到临时文件
        with tempfile.NamedTemporaryFile(delete=False, suffix='.mp3') as tmp_file:
            audio_file.save(tmp_file.name)
            tmp_path = tmp_file.name
        
        try:
            # 使用Whisper识别
            result = model.transcribe(
                tmp_path,
                language="en",  # 可以改为 "zh" 识别中文
                word_timestamps=True,  # 获取单词级别的时间戳
                verbose=False
            )
            
            # 转换为歌词格式
            lyrics = []
            for segment in result['segments']:
                lyrics.append({
                    'time': segment['start'],
                    'text': segment['text'].strip()
                })
            
            return jsonify({
                'success': True,
                'lyrics': lyrics,
                'text': result['text']
            })
        finally:
            # 删除临时文件
            if os.path.exists(tmp_path):
                os.remove(tmp_path)
                
    except Exception as e:
        return jsonify({'error': str(e)}), 500

@app.route('/health', methods=['GET'])
def health():
    return jsonify({'status': 'ok', 'model': 'whisper-base'})

if __name__ == '__main__':
    print("Whisper服务启动在 http://localhost:5000")
    app.run(host='0.0.0.0', port=5000, debug=False)
```

#### 5. 安装Flask

```bash
pip install flask
```

#### 6. 启动Python服务

```bash
python whisper-service.py
```

服务会在 `http://localhost:5000` 启动

## 方案二：使用Hugging Face免费API

### 使用Hugging Face Inference API（免费额度）

1. 注册账号：https://huggingface.co/
2. 获取API Token：https://huggingface.co/settings/tokens
3. 使用免费的语音识别模型

## 方案三：使用Google Speech-to-Text免费额度

Google提供每月60分钟的免费额度

## 推荐配置

对于个人项目或小规模使用，**推荐使用本地Whisper**：
- 完全免费
- 无使用限制
- 数据隐私好
- 准确率高

## 性能优化

### 使用GPU加速（可选）

如果有NVIDIA GPU，可以安装CUDA版本的PyTorch：

```bash
# 卸载CPU版本
pip uninstall torch

# 安装CUDA版本（根据你的CUDA版本选择）
pip install torch torchvision torchaudio --index-url https://download.pytorch.org/whl/cu118
```

### 选择模型大小

- **tiny**: 最快，准确率较低（39MB）
- **base**: 平衡（74MB，推荐）
- **small**: 更准确（244MB）
- **medium**: 高准确率（769MB）
- **large**: 最高准确率（1550MB）

## 测试

```bash
# 测试服务是否正常
curl http://localhost:5000/health

# 测试识别（需要音频文件）
curl -X POST -F "audio=@test.mp3" http://localhost:5000/transcribe
```

