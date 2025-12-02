@echo off
chcp 65001 >nul
echo ========================================
echo Whisper快速安装脚本
echo ========================================
echo.

REM 检查Python是否安装
python --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Python，请先安装Python
    echo 下载地址: https://www.python.org/downloads/
    pause
    exit /b 1
)

echo [步骤1/4] 检查Python环境...
python --version

echo.
echo [步骤2/4] 升级pip...
python -m pip install --upgrade pip --quiet
if errorlevel 1 (
    echo [警告] pip升级失败，继续安装...
)

echo.
echo [步骤3/4] 安装基础依赖...
echo 正在安装Flask和Flask-CORS...
pip install flask flask-cors
if errorlevel 1 (
    echo [错误] Flask安装失败
    pause
    exit /b 1
)

echo.
echo [步骤4/4] 安装Whisper（这可能需要5-10分钟）...
echo 请耐心等待，正在下载和安装Whisper模型...
pip install openai-whisper
if errorlevel 1 (
    echo [错误] Whisper安装失败
    echo.
    echo 如果遇到网络问题，可以尝试：
    echo 1. 使用国内镜像源：pip install -i https://pypi.tuna.tsinghua.edu.cn/simple openai-whisper
    echo 2. 检查网络连接
    pause
    exit /b 1
)

echo.
echo ========================================
echo 安装完成！
echo ========================================
echo.
echo 现在可以运行"启动Whisper服务.bat"来启动服务
echo.
pause

