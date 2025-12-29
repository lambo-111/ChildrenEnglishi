@echo off
chcp 65001 >nul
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
if "%ERR%"=="0" (
  echo [INFO] Exit code: %ERR%
) else (
  echo [ERROR] Exit code: %ERR%
)
pause
exit /b %ERR%

:_log_ready
call :main 1>> "%RUN_LOG%" 2>> "%RUN_LOG%"
set "ERR=%ERRORLEVEL%"

findstr /c:"Script version:" "%RUN_LOG%" >nul 2>nul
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
echo [INFO] Script version: 2025-12-28-1835
echo.

pushd "%~dp0" >nul 2>nul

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

:: Select Docker Compose flavor (v2: docker compose, v1: docker-compose)
set "COMPOSE_FLAVOR="
docker compose version >nul 2>nul
if not errorlevel 1 goto compose_flavor_v2
docker-compose --version >nul 2>nul
if not errorlevel 1 goto compose_flavor_v1
echo [ERROR] Docker Compose is not available.
echo Please install Docker Desktop (includes Docker Compose v2) or docker-compose.
exit /b 1

:compose_flavor_v2
set "COMPOSE_FLAVOR=v2"
echo [INFO] Using: docker compose
goto compose_flavor_done

:compose_flavor_v1
set "COMPOSE_FLAVOR=v1"
echo [INFO] Using: docker-compose
goto compose_flavor_done

:compose_flavor_done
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

set "USE_BUILD=1"
set "USE_EXTERNAL_MYSQL=0"
if not exist "offline-images.tar" goto _offline_done
echo.
echo [QUESTION] Found offline-images.tar. Load offline images now? (recommended for fast start) (y/N)
set /p load_choice=
if /i not "%load_choice%"=="y" goto _offline_done
echo [INFO] Loading offline images (this may take a few minutes)...
docker load -i "offline-images.tar"
if errorlevel 1 goto _offline_failed
set "USE_BUILD=0"
echo [INFO] Offline images loaded.
goto _offline_done
:_offline_failed
echo [ERROR] docker load failed.
exit /b 1
:_offline_done

echo.
echo [QUESTION] Use external MySQL (do NOT start mysql container)? (y/N)
echo          If y: backend will connect to EXTERNAL_MYSQL_* environment variables.
set /p ext_mysql_choice=
if /i not "%ext_mysql_choice%"=="y" goto _ext_mysql_done
if not exist "docker-compose.external-mysql.yml" goto _ext_mysql_missing
set "USE_EXTERNAL_MYSQL=1"
echo [INFO] External MySQL mode enabled.
goto _ext_mysql_done
:_ext_mysql_missing
echo [ERROR] docker-compose.external-mysql.yml not found.
echo [ERROR] Cannot use external MySQL mode.
echo.
set "USE_EXTERNAL_MYSQL=0"
:_ext_mysql_done

echo [INFO] Checking service status...
if "%USE_EXTERNAL_MYSQL%"=="1" goto _ps_external
call :compose ps
goto _ps_done
:_ps_external
call :compose -f docker-compose.external-mysql.yml ps
:_ps_done

echo.
echo [QUESTION] Reset project data? (docker compose down -v) This will DELETE all project data (y/N)
set /p reset_choice=
if /i not "%reset_choice%"=="y" goto _reset_done
echo [INFO] Resetting project data...
if "%USE_EXTERNAL_MYSQL%"=="1" goto _down_external
call :compose down -v
goto _down_done
:_down_external
call :compose -f docker-compose.external-mysql.yml down -v
:_down_done
echo [INFO] Project reset done.
echo.
echo [QUESTION] Also run 'docker system prune -f'? (GLOBAL cleanup, may affect other projects) (y/N)
set /p prune_choice=
if /i not "%prune_choice%"=="y" goto _reset_done
echo [INFO] Running docker system prune...
docker system prune -f
echo [INFO] Global prune done.
echo.
:_reset_done

echo [INFO] Building and starting services...
echo [INFO] First run may take 10-15 minutes (downloading images)...
echo.

:: Build and start all services
if "%USE_BUILD%"=="0" goto _up_no_build
if "%USE_EXTERNAL_MYSQL%"=="1" goto _up_build_external
call :compose up -d --build
goto _up_done
:_up_build_external
call :compose -f docker-compose.external-mysql.yml up -d --build
goto _up_done
:_up_no_build
echo [INFO] Starting services without build (offline mode)...
if "%USE_EXTERNAL_MYSQL%"=="1" goto _up_nobuild_external
call :compose up -d
goto _up_done
:_up_nobuild_external
call :compose -f docker-compose.external-mysql.yml up -d
:_up_done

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
if "%USE_EXTERNAL_MYSQL%"=="1" goto _skip_mysql_wait
echo [INFO] Waiting for MySQL...
:wait_mysql
timeout /t 5 /nobreak >nul
call :compose exec -T mysql mysqladmin ping -h localhost -uroot -proot >nul 2>nul
if not errorlevel 1 goto _mysql_ready
echo [INFO] MySQL is starting...
goto wait_mysql
:_mysql_ready

echo [INFO] MySQL is ready.
:_skip_mysql_wait

:: Wait for other services to be healthy
set "WAIT_COUNT=0"
:wait_loop
timeout /t 10 /nobreak >nul
set /a WAIT_COUNT=%WAIT_COUNT%+1
set "TMP_PS=%TEMP%\child-english-compose-ps-%RANDOM%.txt"
if "%USE_EXTERNAL_MYSQL%"=="1" goto _ps_wait_external
call :compose ps 1> "%TMP_PS%" 2>nul
goto _ps_wait_done
:_ps_wait_external
call :compose -f docker-compose.external-mysql.yml ps 1> "%TMP_PS%" 2>nul
:_ps_wait_done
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
if "%USE_EXTERNAL_MYSQL%"=="1" goto _skip_db_verify
echo [INFO] Verifying database...
call :compose exec -T mysql mysql -uroot -proot -e "USE child_english; SELECT COUNT(*) as user_count FROM sys_user;" >nul 2>nul
if not errorlevel 1 goto _db_ok
echo [WARN] Database may not be fully initialized, but you can still use the system.
:_db_ok
:_skip_db_verify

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
if "%COMPOSE_FLAVOR%"=="v2" goto _cmd_v2
goto _cmd_v1
:_cmd_v2
echo  - Status: docker compose ps
echo  - Logs:   docker compose logs -f
echo  - Stop:   docker compose down
goto _cmd_done
:_cmd_v1
echo  - Status: docker-compose ps
echo  - Logs:   docker-compose logs -f
echo  - Stop:   docker-compose down
:_cmd_done
echo.
echo  See: 一键运行说明.md
echo ============================================
echo.
echo [INFO] Opening browser in 5 seconds...
timeout /t 5 /nobreak >nul
start http://localhost:8088

exit /b 0

:compose
if "%COMPOSE_FLAVOR%"=="v2" goto compose_v2
goto compose_v1

:compose_v2
docker compose %*
exit /b %ERRORLEVEL%

:compose_v1
docker-compose %*
exit /b %ERRORLEVEL%
