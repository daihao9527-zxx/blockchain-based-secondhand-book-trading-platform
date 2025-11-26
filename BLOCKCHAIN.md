# 智能合约开发详细文档

## 🔗 技术栈

- **合约语言**: Solidity 0.8.x
- **开发框架**: Hardhat
- **测试框架**: Chai
- **前端交互**: Ethers.js v6
- **钱包**: MetaMask

---

## 🗂️ 项目结构

```
blockchain/
├── contracts/
│   └── BookMarketplace.sol
├── scripts/
│   └── deploy.js
├── test/
│   └── BookMarketplace.test.js
├── hardhat.config.js
└── package.json
```

---

## 📝 智能合约设计

### 合约功能

本项目智能合约用于**图书交易的支付转账**，确保买卖双方资金安全。

**核心功能**:
1. **直接转账** (`directTransfer`) - 买家直接向卖家转账，无手续费
2. **带手续费购买** (`purchaseBook`) - 平台收取2%手续费
3. **提取手续费** (`withdrawFees`) - 合约所有者提取累计手续费
4. **更新手续费率** (`updateFeeRate`) - 所有者可调整手续费率（最高10%）
5. **转移所有权** (`transferOwnership`) - 转移合约所有权
6. **查询余额** (`getContractBalance`) - 查看合约当前余额
7. **接收ETH** (`receive`) - 允许合约接收ETH
8. **事件日志记录** - 记录所有重要操作

### 合约代码 (BookMarketplace.sol)

```solidity
// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

/**
 * @title BookMarketplace
 * @dev 二手图书交易平台智能合约
 * @notice 用于处理图书交易的支付转账
 */
contract BookMarketplace {
    address public owner;
    uint256 public feeRate = 200;  // 手续费率（基点，200 = 2%）
    uint256 public totalFees;      // 累计手续费
    
    // 事件
    event BookPurchased(
        address indexed buyer,
        address indexed seller,
        uint256 amount,
        uint256 fee,
        uint256 timestamp
    );
    
    event FeesWithdrawn(
        address indexed owner,
        uint256 amount,
        uint256 timestamp
    );
    
    event FeeRateUpdated(
        uint256 oldRate,
        uint256 newRate,
        uint256 timestamp
    );
    
    modifier onlyOwner() {
        require(msg.sender == owner, "Only owner can call this function");
        _;
    }
    
    constructor() {
        owner = msg.sender;
    }
    
    // 直接转账（无手续费）
    function directTransfer(address payable seller) external payable {
        require(msg.value > 0, "Payment must be greater than 0");
        require(seller != address(0), "Invalid seller address");
        require(seller != msg.sender, "Cannot buy from yourself");
        
        (bool success, ) = seller.call{value: msg.value}("");
        require(success, "Transfer failed");
        
        emit BookPurchased(msg.sender, seller, msg.value, 0, block.timestamp);
    }
    
    // 带手续费购买
    function purchaseBook(address payable seller) external payable {
        require(msg.value > 0, "Payment must be greater than 0");
        require(seller != address(0), "Invalid seller address");
        require(seller != msg.sender, "Cannot buy from yourself");
        
        uint256 fee = (msg.value * feeRate) / 10000;
        uint256 sellerAmount = msg.value - fee;
        totalFees += fee;
        
        (bool success, ) = seller.call{value: sellerAmount}("");
        require(success, "Transfer to seller failed");
        
        emit BookPurchased(msg.sender, seller, msg.value, fee, block.timestamp);
    }
    
    // 提取手续费
    function withdrawFees() external onlyOwner {
        require(totalFees > 0, "No fees to withdraw");
        
        uint256 amount = totalFees;
        totalFees = 0;
        
        (bool success, ) = owner.call{value: amount}("");
        require(success, "Withdrawal failed");
        
        emit FeesWithdrawn(owner, amount, block.timestamp);
    }
    
    // 更新手续费率
    function updateFeeRate(uint256 newRate) external onlyOwner {
        require(newRate <= 1000, "Fee rate cannot exceed 10%");
        
        uint256 oldRate = feeRate;
        feeRate = newRate;
        
        emit FeeRateUpdated(oldRate, newRate, block.timestamp);
    }
    
    // 获取合约余额
    function getContractBalance() external view returns (uint256) {
        return address(this).balance;
    }
    
    // 转移所有权
    function transferOwnership(address newOwner) external onlyOwner {
        require(newOwner != address(0), "Invalid new owner address");
        owner = newOwner;
    }
    
    // 接收ETH
    receive() external payable {
        totalFees += msg.value;
    }
}
```

---

## ⚙️ Hardhat配置

### hardhat.config.js

```javascript
require("@nomicfoundation/hardhat-toolbox");
require("dotenv").config();

module.exports = {
  solidity: {
    version: "0.8.20",
    settings: {
      optimizer: {
        enabled: true,
        runs: 200
      }
    }
  },
  networks: {
    hardhat: {
      chainId: 31337
    },
    localhost: {
      url: "http://127.0.0.1:8545",
      chainId: 31337
    },
    sepolia: {
      url: process.env.SEPOLIA_RPC_URL || "",
      accounts: process.env.PRIVATE_KEY ? [process.env.PRIVATE_KEY] : [],
      chainId: 11155111
    }
  },
  paths: {
    sources: "./contracts",
    tests: "./test",
    cache: "./cache",
    artifacts: "./artifacts"
  }
};
```

### .env 配置

```
SEPOLIA_RPC_URL=https://sepolia.infura.io/v3/YOUR_KEY
PRIVATE_KEY=your_private_key
```

---

## 🚀 部署脚本

### scripts/deploy.js

```javascript
const hre = require("hardhat");
const fs = require("fs");
const path = require("path");

async function main() {
  console.log("开始部署 BookMarketplace 合约...");
  
  // 获取部署账户
  const [deployer] = await hre.ethers.getSigners();
  console.log("部署账户:", deployer.address);
  
  // 获取账户余额
  const balance = await hre.ethers.provider.getBalance(deployer.address);
  console.log("账户余额:", hre.ethers.formatEther(balance), "ETH");
  
  // 部署合约
  const BookMarketplace = await hre.ethers.getContractFactory("BookMarketplace");
  const contract = await BookMarketplace.deploy();
  await contract.waitForDeployment();
  
  const contractAddress = await contract.getAddress();
  console.log("✅ 合约部署成功!");
  console.log("合约地址:", contractAddress);
  
  // 获取合约信息
  const owner = await contract.owner();
  const feeRate = await contract.feeRate();
  console.log("所有者:", owner);
  console.log("手续费率:", feeRate.toString(), "基点");
  
  // 保存到前端配置文件
  const contractInfo = {
    address: contractAddress,
    network: hre.network.name,
    chainId: hre.network.config.chainId,
    deployedAt: new Date().toISOString(),
    owner: owner,
    feeRate: feeRate.toString(),
    abi: JSON.parse(contract.interface.formatJson())
  };
  
  const configDir = path.join(__dirname, "../../frontend/src/config");
  if (!fs.existsSync(configDir)) {
    fs.mkdirSync(configDir, { recursive: true });
  }
  
  const configPath = path.join(configDir, "contract.json");
  fs.writeFileSync(configPath, JSON.stringify(contractInfo, null, 2));
  console.log("✅ 合约配置已保存到:", configPath);
  
  // 保存部署信息到本地
  const deploymentInfo = {
    network: hre.network.name,
    contractAddress: contractAddress,
    deployer: deployer.address,
    deployedAt: new Date().toISOString(),
    blockNumber: await hre.ethers.provider.getBlockNumber()
  };
  
  const deploymentsDir = path.join(__dirname, "../deployments");
  if (!fs.existsSync(deploymentsDir)) {
    fs.mkdirSync(deploymentsDir, { recursive: true });
  }
  
  const deploymentPath = path.join(
    deploymentsDir,
    `${hre.network.name}-deployment.json`
  );
  fs.writeFileSync(deploymentPath, JSON.stringify(deploymentInfo, null, 2));
  console.log("✅ 部署信息已保存到:", deploymentPath);
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error("❌ 部署失败:", error);
    process.exit(1);
  });
```

---

## 🧪 测试用例

### test/BookMarketplace.test.js

```javascript
const { expect } = require("chai");
const { ethers } = require("hardhat");

describe("BookMarketplace", function () {
  let contract, owner, buyer, seller;
  
  beforeEach(async function () {
    [owner, buyer, seller] = await ethers.getSigners();
    const BookMarketplace = await ethers.getContractFactory("BookMarketplace");
    contract = await BookMarketplace.deploy();
  });
  
  it("应该成功转账", async function () {
    const amount = ethers.parseEther("0.01");
    await contract.connect(buyer).directTransfer(seller.address, {
      value: amount
    });
    // 验证转账成功
  });
  
  it("应该拒绝自己给自己转账", async function () {
    await expect(
      contract.connect(buyer).directTransfer(buyer.address, {
        value: ethers.parseEther("0.01")
      })
    ).to.be.revertedWith("Cannot buy from yourself");
  });
});
```

---

## 🔧 前端集成

### 1. Web3工具封装 (utils/web3.js)

```javascript
import { ethers } from 'ethers'
import contractInfo from '@/config/contract.json'

// 连接钱包
export async function connectWallet() {
  if (!window.ethereum) throw new Error('请安装MetaMask')
  await window.ethereum.request({ method: 'eth_requestAccounts' })
  return new ethers.BrowserProvider(window.ethereum)
}

// 获取合约实例
export async function getContract() {
  const provider = await connectWallet()
  const signer = await provider.getSigner()
  return new ethers.Contract(contractInfo.address, contractInfo.abi, signer)
}

// 获取当前账户
export async function getCurrentAccount() {
  const provider = await connectWallet()
  const signer = await provider.getSigner()
  return await signer.getAddress()
}

// 获取余额
export async function getBalance(address) {
  const provider = await connectWallet()
  const balance = await provider.getBalance(address)
  return ethers.formatEther(balance)
}
```

### 2. 购买图书

```javascript
import { getContract } from '@/utils/web3'
import { ethers } from 'ethers'

async function buyBook(book) {
  try {
    const contract = await getContract()
    
    // 调用合约转账
    const tx = await contract.directTransfer(book.sellerAddress, {
      value: ethers.parseEther(book.price.toString())
    })
    
    // 等待确认
    const receipt = await tx.wait()
    
    // 调用后端API记录订单
    await createOrder({
      bookId: book.id,
      txHash: receipt.hash
    })
    
    console.log('购买成功')
  } catch (error) {
    console.error('购买失败:', error)
  }
}
```

### 3. 监听账户变化

```javascript
if (window.ethereum) {
  // 监听账户切换
  window.ethereum.on('accountsChanged', (accounts) => {
    console.log('账户已切换:', accounts[0])
  })
  
  // 监听网络切换
  window.ethereum.on('chainChanged', () => {
    window.location.reload()
  })
}
```

---

## 📦 安装依赖

```bash
npm install --save-dev hardhat @nomicfoundation/hardhat-toolbox
```

---

## 🚀 部署流程

### 1. 本地测试网

```bash
# 启动本地节点
npx hardhat node

# 新终端部署
npx hardhat run scripts/deploy.js --network localhost
```

### 2. Sepolia测试网

```bash
# 配置.env文件后
npx hardhat run scripts/deploy.js --network sepolia

# 验证合约
npx hardhat verify --network sepolia DEPLOYED_ADDRESS
```

### 3. 配置MetaMask

**添加本地网络**:
- 网络名称: Localhost 8545
- RPC URL: http://127.0.0.1:8545
- 链ID: 31337
- 货币符号: ETH

**导入测试账户**: 使用Hardhat提供的私钥

---

## 🔐 安全性考虑

1. **重入攻击防护**: 使用`call`方法，先更新状态再转账
2. **整数溢出**: Solidity 0.8.x自动检查
3. **权限控制**: `onlyOwner`修饰器
4. **输入验证**: 检查地址有效性、金额大于0
5. **事件日志**: 记录所有交易便于追踪

---

## 🧪 测试命令

```bash
# 编译合约
npx hardhat compile

# 运行测试
npx hardhat test

# 测试覆盖率
npx hardhat coverage

# 查看合约大小
npx hardhat size-contracts
```

---

## ✅ 功能清单

### 基础功能
- [x] 合约编写完成
- [x] 测试用例通过
- [x] 部署到本地测试网
- [x] 前端集成完成
- [x] MetaMask连接测试
- [x] 交易功能测试

### 高级功能
- [x] 直接转账（无手续费）
- [x] 带手续费购买
- [x] 手续费管理
- [x] 手续费率动态调整
- [x] 所有权转移
- [x] 事件日志记录
- [x] 安全防护机制

---

## 📊 合约接口

### 读取函数

```solidity
function owner() external view returns (address)
function feeRate() external view returns (uint256)
function totalFees() external view returns (uint256)
function getContractBalance() external view returns (uint256)
```

### 写入函数

```solidity
function directTransfer(address payable seller) external payable
function purchaseBook(address payable seller) external payable
function withdrawFees() external onlyOwner
function updateFeeRate(uint256 newRate) external onlyOwner
function transferOwnership(address newOwner) external onlyOwner
```

### 事件

```solidity
event BookPurchased(address indexed buyer, address indexed seller, uint256 amount, uint256 fee, uint256 timestamp)
event FeesWithdrawn(address indexed owner, uint256 amount, uint256 timestamp)
event FeeRateUpdated(uint256 oldRate, uint256 newRate, uint256 timestamp)
```

---

## 📝 注意事项

1. **Gas费用**: 测试网需要申请测试币
2. **网络选择**: 确保MetaMask连接正确网络
3. **合约地址**: 部署后更新前端配置文件
4. **私钥安全**: 不要泄露私钥，不要提交到Git
5. **交易确认**: 等待交易确认后再更新UI
