@echo off
chcp 65001 >nul
echo 正在停止系统...
curl -s http://localhost:8080/api/shutdown >nul 2>&1
echo 系统已关闭。
timeout /t 3 /nobreak >nul
