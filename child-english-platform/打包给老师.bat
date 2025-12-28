@echo off
setlocal

:: Run pack script via PowerShell (stable for Chinese paths)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0package-teacher.ps1"

if errorlevel 1 (
    echo.
    echo [ERROR] Packaging failed.
)

echo.
pause
endlocal
