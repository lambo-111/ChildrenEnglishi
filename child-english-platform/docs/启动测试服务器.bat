@echo off
chcp 65001 > nul
echo ==========================================
echo 启动安全功能测试服务器
echo ==========================================
echo.
echo 文件位置: %~dp0test-security.html
echo 访问地址: http://localhost:8000/test-security.html
echo.
echo 按 Ctrl+C 停止服务器
echo ==========================================
echo.

cd /d "%~dp0"
python -m http.server 8000

