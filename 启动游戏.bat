@echo off
chcp 65001 >nul
title Roguelike PVP - 启动 Minecraft
cd /d "%~dp0"

echo ========================================
echo   Roguelike PVP 开发客户端
echo   双击本文件启动 Minecraft 1.20.1 + 模组
echo ========================================
echo.
echo 提示：首次启动可能要等 1~3 分钟，窗口没立刻弹出是正常的。
echo       启动过程中请不要关闭本黑窗口。
echo.

where java >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到 Java。请先安装 JDK 17 并配置 PATH。
    echo.
    pause
    exit /b 1
)

echo 正在执行 gradlew runClient ...
echo.

call "%~dp0gradlew.bat" runClient
set EXIT_CODE=%ERRORLEVEL%

echo.
if %EXIT_CODE% neq 0 (
    echo [错误] 启动失败，错误码: %EXIT_CODE%
    echo 请把上面红色/报错内容截图或复制下来排查。
) else (
    echo 游戏已正常退出。
)
echo.
pause
