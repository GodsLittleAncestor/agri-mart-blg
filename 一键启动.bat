@echo off
title RongXiaoTong Launcher

echo ============================================
echo   RongXiaoTong (agri-mart) One-Click Start
echo ============================================
echo.

echo [1/3] Starting MySQL service...
net start MySQL80 >nul 2>&1
if %errorlevel%==0 (
  echo       MySQL: started
) else (
  echo       MySQL: already running (or run this bat as Administrator)
)

echo.
echo [2/3] Starting backend (port 9090)...
start "Backend-9090" cmd /k "cd /d C:\Users\LHxHL\Desktop\agri-mart-blg\server && mvn spring-boot:run"

echo [3/3] Starting frontend (port 5173)...
start "Frontend-5173" cmd /k "cd /d C:\Users\LHxHL\Desktop\agri-mart-blg\web && npm run dev"

echo.
echo ============================================
echo   Wait 15~20 seconds for both windows to settle,
echo   then open browser:  http://localhost:5173
echo.
echo   Backend API:  http://localhost:9090
echo   You can close THIS window, services keep running.
echo ============================================
echo.
pause
