@echo off
chcp 65001 >nul
echo ========================================
echo   业务财务管理系统 - 开发模式启动
echo ========================================
echo.

echo [1/2] 启动后端...
cd /d "%~dp0backend"
start "后端服务" cmd /k "mvn spring-boot:run"

echo [2/2] 启动前端开发服务器...
cd /d "%~dp0frontend"
start "前端开发" cmd /k "npm run dev"

echo.
echo 后端地址: http://localhost:8080
echo 前端地址: http://localhost:3000
echo.
pause
