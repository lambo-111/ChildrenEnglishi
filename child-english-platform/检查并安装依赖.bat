@echo off
chcp 65001 >nul
echo ========================================
echo 磨耳朵听力功能 - 依赖检查和安装工具
echo ========================================
echo.

set MISSING_DEPS=0

REM ========================================
REM 1. 检查Python
REM ========================================
echo [1/4] 检查Python...
python --version >nul 2>&1
if errorlevel 1 (
    echo [错误] Python未安装
    echo 请访问 https://www.python.org/downloads/ 下载并安装Python
    echo 安装时请务必勾选 "Add Python to PATH"
    set MISSING_DEPS=1
    goto :end
) else (
    python --version
    echo ✓ Python已安装
)

echo.

REM ========================================
REM 2. 检查ffmpeg
REM ========================================
echo [2/4] 检查ffmpeg...
ffmpeg -version >nul 2>&1
if errorlevel 1 (
    echo [警告] ffmpeg未安装
    echo.
    echo 正在尝试使用winget安装ffmpeg...
    winget install ffmpeg --accept-source-agreements --accept-package-agreements >nul 2>&1
    if errorlevel 1 (
        echo winget安装失败，请手动安装ffmpeg：
        echo.
        echo 方法1：使用winget（推荐）
        echo   winget install ffmpeg
        echo.
        echo 方法2：使用Chocolatey
        echo   1. 以管理员身份打开PowerShell
        echo   2. 运行: choco install ffmpeg
        echo.
        echo 方法3：手动安装
        echo   1. 访问: https://www.gyan.dev/ffmpeg/builds/
        echo   2. 下载 "ffmpeg-release-essentials.zip"
        echo   3. 解压到 C:\ffmpeg
        echo   4. 将 C:\ffmpeg\bin 添加到系统PATH环境变量
        echo   5. 重启命令提示符窗口
        echo.
        set MISSING_DEPS=1
    ) else (
        echo ✓ ffmpeg安装成功
        echo 请关闭并重新打开命令提示符窗口以使ffmpeg生效
    )
) else (
    ffmpeg -version | findstr /C:"ffmpeg version"
    echo ✓ ffmpeg已安装
)

echo.

REM ========================================
REM 3. 升级pip
REM ========================================
echo [3/4] 升级pip到最新版本...
python -m pip install --upgrade pip --quiet
if errorlevel 1 (
    echo [警告] pip升级失败，继续安装依赖包...
) else (
    echo ✓ pip已升级
)

echo.

REM ========================================
REM 4. 检查并安装Python包
REM ========================================
echo [4/4] 检查Python依赖包...
echo.

REM 检查flask
python -c "import flask" >nul 2>&1
if errorlevel 1 (
    echo [安装] flask...
    pip install flask flask-cors
    if errorlevel 1 (
        echo [错误] flask安装失败，尝试使用国内镜像源...
        pip install flask flask-cors -i https://pypi.tuna.tsinghua.edu.cn/simple
    )
) else (
    echo ✓ flask已安装
)

REM 检查requests
python -c "import requests" >nul 2>&1
if errorlevel 1 (
    echo [安装] requests...
    pip install requests
    if errorlevel 1 (
        pip install requests -i https://pypi.tuna.tsinghua.edu.cn/simple
    )
) else (
    echo ✓ requests已安装
)

REM 检查whisper（这个包比较大，安装时间较长）
python -c "import whisper" >nul 2>&1
if errorlevel 1 (
    echo [安装] openai-whisper（这可能需要5-10分钟，请耐心等待）...
    echo 正在下载和安装Whisper模型，请稍候...
    pip install openai-whisper
    if errorlevel 1 (
        echo [错误] Whisper安装失败，尝试使用国内镜像源...
        pip install openai-whisper -i https://pypi.tuna.tsinghua.edu.cn/simple
        if errorlevel 1 (
            echo [错误] Whisper安装失败
            echo 请手动运行: pip install openai-whisper
            set MISSING_DEPS=1
        )
    )
) else (
    echo ✓ openai-whisper已安装
)

REM 检查torch（Whisper的依赖，通常会自动安装）
python -c "import torch" >nul 2>&1
if errorlevel 1 (
    echo [安装] torch（这可能需要较长时间）...
    pip install torch torchaudio
    if errorlevel 1 (
        pip install torch torchaudio -i https://pypi.tuna.tsinghua.edu.cn/simple
    )
) else (
    echo ✓ torch已安装
)

echo.

REM ========================================
REM 最终检查
REM ========================================
echo ========================================
echo 最终验证...
echo ========================================

set ALL_OK=1

python --version >nul 2>&1
if errorlevel 1 (
    echo [错误] Python未安装
    set ALL_OK=0
)

ffmpeg -version >nul 2>&1
if errorlevel 1 (
    echo [警告] ffmpeg未安装或未在PATH中
    set ALL_OK=0
)

python -c "import flask; import flask_cors; import whisper; import requests" >nul 2>&1
if errorlevel 1 (
    echo [错误] Python依赖包未完全安装
    set ALL_OK=0
)

echo.

if %ALL_OK%==1 (
    echo ========================================
    echo ✓ 所有依赖已成功安装！
    echo ========================================
    echo.
    echo 现在可以运行"启动Whisper服务.bat"来启动服务
) else (
    echo ========================================
    echo [警告] 部分依赖未安装完成
    echo ========================================
    echo.
    echo 请检查上述错误信息，并手动安装缺失的依赖
    echo 安装完成后，请重新运行此脚本进行验证
)

echo.
pause

:end

