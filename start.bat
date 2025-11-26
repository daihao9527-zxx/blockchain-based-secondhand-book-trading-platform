@echo off
chcp 65001 >nul
echo ========================================
echo 二手图书交易平台 - 启动脚本
echo ========================================
echo.

echo [1/5] 检查环境...
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo ❌ 未检测到Java，请先安装JDK 11+
    pause
    exit /b 1
)

where node >nul 2>nul
if %errorlevel% neq 0 (
    echo ❌ 未检测到Node.js，请先安装Node.js 16+
    pause
    exit /b 1
)

where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo ❌ 未检测到Maven，请先安装Maven 3.6+
    pause
    exit /b 1
)

echo ✅ 环境检查通过
echo.

echo [2/5] 启动后端服务...
cd /d "%~dp0backend"
start "后端服务 - Spring Boot" cmd /k "echo 正在启动后端服务... && mvn spring-boot:run"
timeout /t 15 /nobreak >nul
cd /d "%~dp0"
echo ✅ 后端服务已启动 (http://localhost:8080)
echo.

echo [3/5] 启动区块链节点...
cd /d "%~dp0blockchain"
if not exist node_modules (
    echo 正在安装区块链依赖...
    call npm install
)
start "区块链节点 - Hardhat" cmd /k "echo 正在启动Hardhat节点... && npx hardhat node"
timeout /t 8 /nobreak >nul
cd /d "%~dp0"
echo ✅ 区块链节点已启动 (http://127.0.0.1:8545)
echo.

echo [4/5] 部署智能合约...
timeout /t 3 /nobreak >nul
start "部署合约" cmd /k "cd /d "%~dp0blockchain" && echo 正在部署智能合约... && npx hardhat run scripts/deploy.js --network localhost && echo. && echo ✅ 合约部署完成！请记录合约地址 && echo. && timeout /t 30"
timeout /t 12 /nobreak >nul
cd /d "%~dp0"
echo ✅ 智能合约部署中...
echo.

echo [5/5] 启动前端服务...
cd /d "%~dp0frontend"
if not exist node_modules (
    echo 正在安装前端依赖...
    call npm install
)
start "前端服务 - Vite" cmd /k "echo 正在启动前端服务... && npm run dev"
cd /d "%~dp0"
timeout /t 5 /nobreak >nul
echo ✅ 前端服务已启动 (http://localhost:5173)
echo.

echo ========================================
echo ✅ 所有服务启动完成！
echo ========================================
echo.
echo 📝 服务地址:
echo    后端API: http://localhost:8080
echo    前端页面: http://localhost:5173
echo    区块链节点: http://127.0.0.1:8545
echo.
echo 📖 下一步操作:
echo    1. 等待所有服务完全启动（约30秒）
echo    2. 在浏览器打开 http://localhost:5173
echo    3. 配置MetaMask钱包:
echo       - 网络名称: Localhost 8545
echo       - RPC URL: http://127.0.0.1:8545
echo       - 链ID: 31337
echo       - 货币符号: ETH
echo    4. 导入测试账户（查看"部署合约"窗口中的私钥）
echo    5. 注册账户并开始测试
echo.
echo 📚 查看完整测试指南: TESTING.md
echo.
echo ⚠️  注意: 请保持所有命令行窗口打开
echo.
pause
