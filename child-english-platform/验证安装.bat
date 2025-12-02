@echo off
chcp 65001 >nul
echo ========================================
echo 验证Whisper安装
echo ========================================
echo.

echo [1/3] 检查Python...
python --version
if errorlevel 1 (
    echo [错误] Python未安装
    pause
    exit /b 1
)

echo.
echo [2/3] 检查Flask...
python -c "import flask; print('Flask版本:', flask.__version__)" 2>nul
if errorlevel 1 (
    echo [错误] Flask未安装
    pause
    exit /b 1
)

echo.
echo [3/3] 检查Whisper...
python -c "import whisper; print('Whisper已安装！')" 2>nul
if errorlevel 1 (
    echo [错误] Whisper未安装
    pause
    exit /b 1
)

echo.
echo ========================================
echo ✓ 所有依赖已成功安装！
echo ========================================
echo.
echo 现在可以运行"启动Whisper服务.bat"来启动服务
echo.
pause

