#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Whisper本地服务
提供免费的音频转文字和歌词识别功能
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import whisper
import os
import tempfile
import json
import sys
import requests
import traceback
import subprocess
import shutil

app = Flask(__name__)
CORS(app)  # 允许跨域请求

# 全局模型变量
model = None

def check_ffmpeg():
    """检查ffmpeg是否已安装"""
    ffmpeg_path = shutil.which("ffmpeg")
    if ffmpeg_path:
        print(f"✓ 找到ffmpeg: {ffmpeg_path}")
        # 验证ffmpeg是否可用
        try:
            result = subprocess.run(
                ["ffmpeg", "-version"],
                capture_output=True,
                timeout=5,
                text=True
            )
            if result.returncode == 0:
                version_line = result.stdout.split('\n')[0]
                print(f"  {version_line}")
                return True
        except Exception as e:
            print(f"✗ ffmpeg验证失败: {e}")
            return False
    else:
        print("✗ 未找到ffmpeg")
        return False
    return False

def load_model():
    """加载Whisper模型"""
    global model
    if model is None:
        # 先检查ffmpeg
        if not check_ffmpeg():
            print("\n" + "=" * 60)
            print("✗ 错误：未找到ffmpeg，Whisper需要ffmpeg来处理音频文件")
            print("=" * 60)
            print("\n请按照以下步骤安装ffmpeg：")
            print("\n方法1：使用chocolatey（推荐）")
            print("  1. 以管理员身份打开PowerShell")
            print("  2. 运行: choco install ffmpeg")
            print("\n方法2：手动安装")
            print("  1. 访问: https://ffmpeg.org/download.html")
            print("  2. 下载Windows版本")
            print("  3. 解压到任意目录（如: C:\\ffmpeg）")
            print("  4. 将 ffmpeg\\bin 目录添加到系统PATH环境变量")
            print("  5. 重启命令提示符窗口")
            print("\n方法3：使用conda")
            print("  conda install -c conda-forge ffmpeg")
            print("\n安装完成后，请重新运行此脚本。")
            print("=" * 60)
            sys.exit(1)
        
        print("正在加载Whisper模型（首次运行会下载模型，请耐心等待）...")
        try:
            # 使用base模型，平衡速度和准确率
            # 可选：tiny, base, small, medium, large
            model = whisper.load_model("base")
            print("✓ Whisper模型加载完成！")
        except Exception as e:
            print(f"✗ 模型加载失败: {e}")
            print("请确保已安装: pip install openai-whisper")
            sys.exit(1)
    return model

@app.route('/transcribe', methods=['POST'])
def transcribe():
    """识别音频并返回带时间轴的歌词"""
    try:
        if 'audio' not in request.files:
            return jsonify({'error': '没有上传音频文件'}), 400
        
        audio_file = request.files['audio']
        if audio_file.filename == '':
            return jsonify({'error': '文件名为空'}), 400
        
        # 保存到临时文件
        with tempfile.NamedTemporaryFile(delete=False, suffix='.mp3') as tmp_file:
            audio_file.save(tmp_file.name)
            tmp_path = tmp_file.name
        
        try:
            # 加载模型
            whisper_model = load_model()
            
            # 使用Whisper识别
            print(f"开始识别音频: {audio_file.filename}")
            result = whisper_model.transcribe(
                tmp_path,
                language="en",  # 可以改为 "zh" 识别中文，或 None 自动检测
                word_timestamps=True,  # 获取单词级别的时间戳
                verbose=False,
                fp16=False  # 如果CPU运行，设为False
            )
            
            # 转换为歌词格式（按句子分割）
            lyrics = []
            for segment in result['segments']:
                text = segment['text'].strip()
                if text:  # 忽略空文本
                    lyrics.append({
                        'time': round(segment['start'], 2),  # 保留2位小数
                        'text': text
                    })
            
            print(f"识别完成，共 {len(lyrics)} 行歌词")
            
            return jsonify({
                'success': True,
                'lyrics': lyrics,
                'text': result['text'],
                'language': result.get('language', 'en')
            })
        finally:
            # 删除临时文件
            if os.path.exists(tmp_path):
                os.remove(tmp_path)
                
    except Exception as e:
        print(f"识别错误: {e}")
        import traceback
        traceback.print_exc()
        return jsonify({'error': str(e)}), 500

@app.route('/transcribe-url', methods=['POST'])
def transcribe_url():
    """从URL识别音频"""
    tmp_path = None
    try:
        data = request.get_json()
        if not data:
            return jsonify({'success': False, 'error': '请求体为空'}), 400
            
        audio_url = data.get('url')
        
        if not audio_url:
            return jsonify({'success': False, 'error': '缺少音频URL'}), 400
        
        print(f"收到识别请求，音频URL: {audio_url}")
        
        # 下载音频文件（使用requests库，支持更好的错误处理）
        try:
            print(f"开始下载音频文件: {audio_url}")
            response = requests.get(audio_url, stream=True, timeout=30)
            response.raise_for_status()  # 如果状态码不是200，抛出异常
            
            # 创建临时文件
            with tempfile.NamedTemporaryFile(delete=False, suffix='.mp3') as tmp_file:
                tmp_path = tmp_file.name
                # 写入文件
                for chunk in response.iter_content(chunk_size=8192):
                    if chunk:
                        tmp_file.write(chunk)
            
            file_size = os.path.getsize(tmp_path)
            print(f"音频文件下载成功，大小: {file_size} bytes")
            
        except requests.exceptions.RequestException as e:
            error_msg = f"下载音频文件失败: {str(e)}"
            print(f"✗ {error_msg}")
            return jsonify({'success': False, 'error': error_msg}), 500
        except Exception as e:
            error_msg = f"下载音频文件时发生错误: {str(e)}"
            print(f"✗ {error_msg}")
            traceback.print_exc()
            return jsonify({'success': False, 'error': error_msg}), 500
        
        # 识别音频
        try:
            whisper_model = load_model()
            if whisper_model is None:
                return jsonify({'success': False, 'error': 'Whisper模型未加载'}), 500
            
            print(f"开始识别音频: {tmp_path}")
            result = whisper_model.transcribe(
                tmp_path,
                language="en",  # 可以改为 None 自动检测语言
                word_timestamps=True,
                verbose=False,
                fp16=False
            )
            
            print(f"识别完成，共 {len(result.get('segments', []))} 个片段")
            
            # 转换为歌词格式
            lyrics = []
            for segment in result.get('segments', []):
                text = segment.get('text', '').strip()
                if text:
                    lyrics.append({
                        'time': round(segment.get('start', 0), 2),
                        'text': text
                    })
            
            print(f"✓ 识别成功，共 {len(lyrics)} 行歌词")
            
            return jsonify({
                'success': True,
                'lyrics': lyrics,
                'text': result.get('text', '')
            })
            
        except Exception as e:
            error_msg = f"识别音频失败: {str(e)}"
            print(f"✗ {error_msg}")
            traceback.print_exc()
            return jsonify({'success': False, 'error': error_msg}), 500
            
    except Exception as e:
        error_msg = f"处理请求时发生错误: {str(e)}"
        print(f"✗ {error_msg}")
        traceback.print_exc()
        return jsonify({'success': False, 'error': error_msg}), 500
        
    finally:
        # 清理临时文件
        if tmp_path and os.path.exists(tmp_path):
            try:
                os.remove(tmp_path)
                print(f"已删除临时文件: {tmp_path}")
            except Exception as e:
                print(f"删除临时文件失败: {e}")

@app.route('/health', methods=['GET'])
def health():
    """健康检查"""
    return jsonify({
        'status': 'ok',
        'model': 'whisper-base',
        'loaded': model is not None
    })

if __name__ == '__main__':
    print("=" * 50)
    print("Whisper本地服务")
    print("=" * 50)
    print("服务地址: http://localhost:5000")
    print("健康检查: http://localhost:5000/health")
    print("=" * 50)
    
    preload = os.environ.get('PRELOAD_MODEL', 'false').strip().lower() in ('1', 'true', 'yes', 'y')
    if preload:
        load_model()
    
    print("\n服务已启动，等待请求...")
    app.run(host='0.0.0.0', port=5000, debug=False)

