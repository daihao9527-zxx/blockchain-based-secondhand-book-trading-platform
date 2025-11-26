@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul
echo ========================================
echo 二手图书交易平台 - 停止所有服务
echo ========================================
echo.

echo 正在停止服务...
echo.

echo [1/4] 停止后端服务 (端口 8080)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    taskkill /F /PID %%a >nul 2>&1
    if !errorlevel! equ 0 (
        echo ✅ 后端服务已停止 (PID: %%a)
        set backend_stopped=1
    )
)
if not defined backend_stopped (
    echo ⚠️  后端服务未运行
)

echo [2/4] 停止区块链节点 (端口 8545)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8545 ^| findstr LISTENING') do (
    taskkill /F /PID %%a >nul 2>&1
    if !errorlevel! equ 0 (
        echo ✅ 区块链节点已停止 (PID: %%a)
        set blockchain_stopped=1
    )
)
if not defined blockchain_stopped (
    echo ⚠️  区块链节点未运行
)

echo [3/4] 停止前端服务 (端口 5173)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :5173 ^| findstr LISTENING') do (
    taskkill /F /PID %%a >nul 2>&1
    if !errorlevel! equ 0 (
        echo ✅ 前端服务已停止 (PID: %%a)
        set frontend_stopped=1
    )
)
if not defined frontend_stopped (
    echo ⚠️  前端服务未运行
)

echo [4/4] 停止部署合约窗口...
taskkill /FI "WINDOWTITLE eq 部署合约*" /T /F >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ 部署合约窗口已关闭
) else (
    echo ⚠️  部署合约窗口未运行
)

echo.
echo ========================================
echo ✅ 所有服务已停止
echo ========================================
echo.
pause
