@echo off
chcp 65001 >nul
echo ========================================
echo PowerDesigner MySQL 连接配置助手
echo ========================================
echo.

REM 检查管理员权限
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo [错误] 此脚本需要管理员权限运行
    echo 请右键点击此文件，选择"以管理员身份运行"
    pause
    exit /b 1
)

echo [信息] 正在打开 ODBC 数据源管理器（32位）...
echo.
echo 请按照以下步骤配置：
echo.
echo 1. 点击"系统 DSN"选项卡
echo 2. 点击"添加"按钮
echo 3. 选择 "MySQL ODBC 8.0 Unicode Driver"
echo 4. 填写以下信息：
echo    - Data Source Name: child_english_pd
echo    - TCP/IP Server: localhost
echo    - Port: 3307
echo    - User: root
echo    - Password: [你的MySQL密码]
echo    - Database: child_english
echo 5. 点击"Test"测试连接
echo 6. 点击"OK"保存
echo.
echo ========================================
echo.

REM 打开32位ODBC数据源管理器
start "" "C:\Windows\SysWOW64\odbcad32.exe"

echo [提示] ODBC 数据源管理器已打开
echo [提示] 配置完成后，按任意键继续...
pause >nul

echo.
echo ========================================
echo 配置完成后的下一步操作：
echo ========================================
echo.
echo 1. 打开 PowerDesigner
echo 2. 创建新的 Physical Data Model（MySQL 8.0）
echo 3. Database → Configure Connections...
echo 4. Add Data Source → ODBC machine data source
echo 5. 选择刚才创建的 "child_english_pd"
echo 6. 输入用户名和密码
echo 7. Test Connection 测试连接
echo 8. Database → Update Model from Database...
echo 9. 选择表并导入
echo.
echo ========================================
echo.
echo 详细说明请查看：docs\PowerDesigner安装和配置指南.md
echo.
pause

