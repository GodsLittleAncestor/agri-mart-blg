@echo off
:: ============================================
::   RongXiaoTong One-Click Start (self-elevate)
::   1. Auto request admin (one UAC prompt)
::   2. Start MySQL service
::   3. Start backend Spring Boot (9090)
::   4. Start frontend Vite (5173)
:: ============================================

:: ---- Elevate to administrator if not elevated ----
net session >nul 2>&1
if %errorlevel% neq 0 (
  echo Requesting administrator privileges, please click YES on the popup...
  powershell -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
  exit /b
)

title RongXiaoTong Launcher

echo ============================================
echo   RongXiaoTong One-Click Start
echo ============================================
echo.

echo [1/3] Starting MySQL service...
net start MySQL80 >nul 2>&1
if %errorlevel%==0 (
  echo       MySQL: started
) else (
  echo       MySQL: already running
)

echo.
echo [2/3] Starting backend Spring Boot (port 9090)...
start "Backend-9090" cmd /k "chcp 65001 >nul && cd /d %~dp0server && mvn spring-boot:run"

echo [3/3] Starting frontend Vite (port 5173)...
start "Frontend-5173" cmd /k "cd /d %~dp0web && npm run dev"

echo.
echo ============================================
echo   All services launching!
echo   Wait 15-20 seconds, then open browser:
echo   Frontend  http://localhost:5173
echo   Backend   http://localhost:9090
echo.
echo   You can close THIS window.
echo   Keep the two black service windows open.
echo ============================================
echo.
timeout /t 10 >nul
