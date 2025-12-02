@echo off
chcp 65001 >nul
echo ========================================
echo 使用国内镜像源安装Whisper（推荐）
echo ========================================
echo.

REM 检查Python是否安装
python --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Python，请先安装Python
    pause
    exit /b 1
)

echo [步骤1] 升级pip...
python -m pip install --upgrade pip -i https://pypi.tuna.tsinghua.edu.cn/simple

echo.
echo [步骤2] 安装Flask和Flask-CORS...
pip install flask flask-cors -i https://pypi.tuna.tsinghua.edu.cn/simple

echo.
echo [步骤3] 安装Whisper（使用清华镜像源，速度更快）...
echo 这可能需要5-10分钟，请耐心等待...
pip install openai-whisper -i https://pypi.tuna.tsinghua.edu.cn/simple

if errorlevel 1 (
    echo.
    echo [错误] 安装失败
    echo 可以尝试其他镜像源：
    echo pip install openai-whisper -i https://pypi.douban.com/simple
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

