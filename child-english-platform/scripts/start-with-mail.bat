@echo off
REM 设置邮件环境变量
set MAIL_USERNAME=3014276808@qq.com
set MAIL_PASSWORD=jagmdcyemdgvdefd
set MAIL_FROM=3014276808@qq.com

REM 显示配置信息
echo ========================================
echo 邮件配置已设置
echo MAIL_USERNAME=%MAIL_USERNAME%
echo MAIL_FROM=%MAIL_FROM%
echo ========================================
echo.

REM 切换到项目目录
cd /d "%~dp0\.."

REM 启动应用
echo 正在启动应用...
mvn spring-boot:run

pause

