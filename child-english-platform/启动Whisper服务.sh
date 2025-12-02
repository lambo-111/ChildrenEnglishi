#!/bin/bash

echo "========================================"
echo "Whisper本地服务启动脚本"
echo "========================================"
echo ""

# 检查Python是否安装
if ! command -v python3 &> /dev/null; then
    echo "[错误] 未检测到Python3，请先安装Python"
    echo "安装命令: sudo apt install python3 python3-pip"
    exit 1
fi

echo "[1/3] 检查Python环境..."
python3 --version

echo ""
echo "[2/3] 检查依赖包..."
if ! python3 -c "import whisper" 2>/dev/null; then
    echo "正在安装依赖包（首次运行需要一些时间）..."
    pip3 install -r requirements.txt
    if [ $? -ne 0 ]; then
        echo "[错误] 依赖包安装失败"
        exit 1
    fi
else
    echo "依赖包已安装"
fi

echo ""
echo "[3/3] 启动Whisper服务..."
echo "服务地址: http://localhost:5000"
echo "按 Ctrl+C 停止服务"
echo ""
python3 whisper-service.py

