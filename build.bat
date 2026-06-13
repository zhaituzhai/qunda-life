@echo off
chcp 65001 >nul
echo ========================================
echo   业务财务管理系统 - 一键打包
echo ========================================
echo.

echo [1/3] 安装前端依赖...
cd /d "%~dp0frontend"
call npm install
if %errorlevel% neq 0 (
    echo 前端依赖安装失败！
    pause
    exit /b 1
)

echo.
echo [2/3] 构建前端项目...
call npm run build
if %errorlevel% neq 0 (
    echo 前端构建失败！
    pause
    exit /b 1
)

echo.
echo [3/3] 构建后端JAR...
cd /d "%~dp0backend"
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo 后端构建失败！
    pause
    exit /b 1
)

echo.
echo ========================================
echo   打包完成！
echo   JAR文件位于: backend\target\rubber-factory.jar
echo   双击 start.bat 即可启动系统
echo ========================================
pause
