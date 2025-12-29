@echo off
setlocal EnableExtensions

if /i "%~1"=="--in-cmd" goto _in_cmd
start "" cmd /k ""%~f0" --in-cmd"
exit /b 0

:_in_cmd
shift

set "SCRIPT_DIR=%~dp0"
set "RUN_LOG=%TEMP%\child-english-docker-start-%RANDOM%.log"
set "LOG=%SCRIPT_DIR%docker-start.log"
set "RERUN_IN_TEMP=0"

call :try_log "%RUN_LOG%"
if errorlevel 1 goto _try_scriptdir_log
call :try_append "%RUN_LOG%"
if errorlevel 1 goto _try_scriptdir_log
goto _log_ready

:_try_scriptdir_log
set "RUN_LOG=%SCRIPT_DIR%docker-start-%RANDOM%.log"
call :try_log "%RUN_LOG%"
if errorlevel 1 goto _try_temp_log
call :try_append "%RUN_LOG%"
if errorlevel 1 goto _try_temp_log
goto _log_ready

:_try_temp_log
set "RUN_LOG=%TEMP%\child-english-docker-start-%RANDOM%.log"
call :try_log "%RUN_LOG%"
if errorlevel 1 goto _no_log
call :try_append "%RUN_LOG%"
if errorlevel 1 goto _no_log
goto _log_ready

:_no_log
echo [ERROR] Cannot create log file in current folder or TEMP.
echo [ERROR] Running without logging.
echo.
call :main
set "ERR=%ERRORLEVEL%"
echo.
echo [ERROR] Exit code: %ERR%
pause
exit /b %ERR%

:_log_ready
call :main 1>> "%RUN_LOG%" 2>> "%RUN_LOG%"
set "ERR=%ERRORLEVEL%"

findstr /c:"Child English Platform - One-Click Deploy" "%RUN_LOG%" >nul 2>nul
if not errorlevel 1 goto _after_main_ok
if "%RERUN_IN_TEMP%"=="1" goto _no_log
set "RERUN_IN_TEMP=1"
set "RUN_LOG=%TEMP%\child-english-docker-start-%RANDOM%.log"
call :try_log "%RUN_LOG%"
if errorlevel 1 goto _no_log
call :try_append "%RUN_LOG%"
if errorlevel 1 goto _no_log
goto _log_ready

:_after_main_ok

echo [INFO] Run log file: %RUN_LOG%
echo [INFO] If you cannot find docker-start.log, check this Run log file path.
echo.

copy /y "%RUN_LOG%" "%LOG%" >nul 2>nul

type "%RUN_LOG%"
echo.
if "%ERR%"=="0" goto _end_ok
echo [ERROR] One-click deploy failed. Please send docker-start.log (or child-english-docker-start-*.log) for troubleshooting.
:_end_ok
pause
exit /b %ERR%

:try_log
echo [INFO] Log file: %~1> "%~1" 2>nul
exit /b %ERRORLEVEL%

:try_append
echo [INFO] Log file: %~1>> "%~1" 2>nul
exit /b %ERRORLEVEL%

:main
echo ============================================
echo  Child English Platform - One-Click Deploy
echo ============================================
echo.

:: Check Docker
docker info >nul 2>nul
if not errorlevel 1 goto _docker_ok
echo [ERROR] Docker is not running. Please start Docker Desktop first.
echo.
echo Download: https://www.docker.com/products/docker-desktop/
echo After installation please reboot and start Docker Desktop.
echo.
exit /b 1
:_docker_ok

echo [INFO] Docker is running.
echo.

:: Check required files
if exist "docker-compose.yml" goto _has_compose
echo [ERROR] docker-compose.yml not found.
echo Please run this script in the project root directory.
exit /b 1
:_has_compose

if exist "docker\mysql-init\01-init.sql" goto _has_mysql_init
echo [ERROR] Database init files not found.
echo Please check docker\mysql-init\ folder.
exit /b 1
:_has_mysql_init

echo [INFO] Checking service status...
docker-compose ps

echo.
echo [QUESTION] Reset everything? This will DELETE all data (y/N)
set /p reset_choice=
if /i not "%reset_choice%"=="y" goto _reset_done
echo [INFO] Resetting...
docker-compose down -v
docker system prune -f
echo [INFO] Reset done.
echo.
:_reset_done

echo [INFO] Building and starting services...
echo [INFO] First run may take 10-15 minutes (downloading images)...
echo.

:: Build and start all services
docker-compose up -d --build

if not errorlevel 1 goto _up_ok
echo.
echo [ERROR] Deployment failed. Please check the error output above.
echo.
echo Common fixes:
echo 1. Ensure ports 8080, 8088, 3308, 6379, 5000 are free.
echo 2. Ensure Docker Desktop is running.
echo 3. Re-run this script.
echo.
exit /b 1
:_up_ok

echo.
echo [INFO] Waiting for services...
echo.

:: Wait for MySQL
echo [INFO] Waiting for MySQL...
:wait_mysql
timeout /t 5 /nobreak >nul
docker-compose exec -T mysql mysqladmin ping -h localhost -uroot -proot >nul 2>nul
if not errorlevel 1 goto _mysql_ready
echo [INFO] MySQL is starting...
goto wait_mysql
:_mysql_ready

echo [INFO] MySQL is ready.

:: Wait for other services to be healthy
set "WAIT_COUNT=0"
:wait_loop
timeout /t 10 /nobreak >nul
set /a WAIT_COUNT=%WAIT_COUNT%+1
set "TMP_PS=%TEMP%\child-english-compose-ps-%RANDOM%.txt"
docker-compose ps 1> "%TMP_PS%" 2>nul
set "TMP_FRONT=%TEMP%\child-english-compose-frontend-%RANDOM%.txt"
findstr /i /c:"frontend" "%TMP_PS%" 1> "%TMP_FRONT%" 2>nul
findstr /i /c:"healthy" "%TMP_FRONT%" >nul
if not errorlevel 1 goto _services_ready
if %WAIT_COUNT% GEQ 18 goto _services_ready_timeout
echo [INFO] Services are starting...
type "%TMP_PS%"
del "%TMP_PS%" >nul 2>nul
del "%TMP_FRONT%" >nul 2>nul
goto wait_loop
:_services_ready
del "%TMP_PS%" >nul 2>nul
del "%TMP_FRONT%" >nul 2>nul
goto _services_ready_done

:_services_ready_timeout
echo [WARN] Frontend healthcheck still not healthy after waiting. Continue anyway.
type "%TMP_PS%"
del "%TMP_PS%" >nul 2>nul
del "%TMP_FRONT%" >nul 2>nul

:_services_ready_done

:: Verify database initialization
echo [INFO] Verifying database...
docker-compose exec -T mysql mysql -uroot -proot -e "USE child_english; SELECT COUNT(*) as user_count FROM sys_user;" >nul 2>nul
if not errorlevel 1 goto _db_ok
echo [WARN] Database may not be fully initialized, but you can still use the system.
:_db_ok

echo.
echo ============================================
echo  Deploy completed!
echo ============================================
echo.
echo  Access URLs:
echo  - Frontend: http://localhost:8088
echo  - Backend:  http://localhost:8080
echo.
echo  Default accounts:
echo  - Admin:   admin / 123456
echo  - Teacher: teacher_li / 123456
echo  - Parent:  parent_zhang / 123456
echo  - Student: child_xiaoming / 123456
echo.
echo  Demo data included.
echo.
echo  Commands:
echo  - Status: docker-compose ps
echo  - Logs:   docker-compose logs -f
echo  - Stop:   docker-compose down
echo.
echo  See: 一键运行说明.md
echo ============================================
echo.
echo [INFO] Opening browser in 5 seconds...
timeout /t 5 /nobreak >nul
start http://localhost:8088

exit /b 0
