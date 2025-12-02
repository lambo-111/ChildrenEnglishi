@echo off
chcp 65001 >nul
echo ========================================
echo Whisper本地服务启动脚本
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

echo [1/4] 检查Python环境...
python --version

echo.
echo [2/4] 检查ffmpeg...
ffmpeg -version >nul 2>&1
if errorlevel 1 (
    echo [警告] 未检测到ffmpeg，Whisper需要ffmpeg来处理音频文件
    echo.
    echo 请按照以下步骤安装ffmpeg：
    echo.
    echo 方法1：使用chocolatey（推荐）
    echo   1. 以管理员身份打开PowerShell
    echo   2. 运行: choco install ffmpeg
    echo.
    echo 方法2：手动安装
    echo   1. 访问: https://ffmpeg.org/download.html
    echo   2. 下载Windows版本
    echo   3. 解压到任意目录（如: C:\ffmpeg）
    echo   4. 将 ffmpeg\bin 目录添加到系统PATH环境变量
    echo   5. 重启命令提示符窗口
    echo.
    echo 方法3：使用conda
    echo   conda install -c conda-forge ffmpeg
    echo.
    echo 安装完成后，请重新运行此脚本。
    echo.
    pause
    exit /b 1
) else (
    echo ✓ ffmpeg已安装
    ffmpeg -version | findstr /C:"ffmpeg version"
)

echo.
echo [1.5/4] 升级pip到最新版本...
python -m pip install --upgrade pip --quiet

echo.
echo [3/4] 检查依赖包...
python -c "import whisper" 2>nul
if errorlevel 1 (
    echo 正在安装依赖包（首次运行需要一些时间，请耐心等待）...
    echo 这可能需要几分钟时间...
    pip install flask flask-cors
    if errorlevel 1 (
        echo [错误] Flask安装失败
        pause
        exit /b 1
    )
    echo.
    echo 正在安装Whisper（这可能需要较长时间）...
    pip install openai-whisper
    if errorlevel 1 (
        echo [错误] Whisper安装失败
        pause
        exit /b 1
    )
    echo.
    echo 依赖包安装完成！
) else (
    echo 依赖包已安装
)

echo.
echo [4/4] 启动Whisper服务...
echo 服务地址: http://localhost:5000
echo 按 Ctrl+C 停止服务
echo.
python whisper-service.py

pause

