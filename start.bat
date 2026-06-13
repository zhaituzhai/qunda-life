@echo off
chcp 65001 >nul
echo ========================================
echo   业务财务管理系统 - 启动中...
echo ========================================
echo.

set JAR_FILE=%~dp0backend\target\rubber-factory.jar

if not exist "%JAR_FILE%" (
    echo 未找到 rubber-factory.jar，请先运行 build.bat 进行打包！
    pause
    exit /b 1
)

echo 正在启动系统，请稍候...
echo 启动完成后将自动打开浏览器...
echo.

start "" /b java -jar "%JAR_FILE%"

:WAIT
timeout /t 2 /nobreak >nul
curl -s -o nul -w "%%{http_code}" http://localhost:8080 2>nul | findstr "200" >nul
if %errorlevel% neq 0 (
    goto WAIT
)

start http://localhost:8080

echo.
echo 系统已启动！浏览器已打开。
echo 请勿关闭此窗口，关闭窗口将停止系统运行。
echo 如需关闭系统，请在网页右上角点击"安全退出系统"按钮。
echo.
pause
