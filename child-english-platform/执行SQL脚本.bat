@echo off
chcp 65001 >nul
echo ========================================
echo 执行SQL脚本 - 添加歌词字段
echo ========================================
echo.

echo 这个脚本将向audio_library表添加lyrics和lyrics_status字段
echo.
echo 请确保：
echo 1. MySQL服务正在运行
echo 2. 数据库连接信息正确
echo.
pause

echo.
echo 正在执行SQL脚本...
echo.

REM 从application.yml读取数据库信息（默认值）
set DB_HOST=localhost
set DB_PORT=3307
set DB_NAME=child_english
set DB_USER=root
set DB_PASS=

echo 数据库信息：
echo   主机: %DB_HOST%
echo   端口: %DB_PORT%
echo   数据库: %DB_NAME%
echo   用户: %DB_USER%
echo.

REM 使用mysql命令行工具执行SQL
mysql -h%DB_HOST% -P%DB_PORT% -u%DB_USER% -p%DB_PASS% %DB_NAME% < src\main\resources\add_lyrics_columns.sql

if errorlevel 1 (
    echo.
    echo [错误] SQL执行失败
    echo.
    echo 请手动执行SQL脚本：
    echo 1. 打开MySQL客户端（如Navicat、MySQL Workbench）
    echo 2. 连接到数据库
    echo 3. 执行文件：src\main\resources\add_lyrics_columns.sql
    echo.
    echo 或者使用命令行：
    echo mysql -h%DB_HOST% -P%DB_PORT% -u%DB_USER% -p %DB_NAME% ^< src\main\resources\add_lyrics_columns.sql
    echo.
) else (
    echo.
    echo ========================================
    echo ✓ SQL脚本执行成功！
    echo ========================================
    echo.
    echo 现在可以重新尝试上传音频了
    echo.
)

pause

