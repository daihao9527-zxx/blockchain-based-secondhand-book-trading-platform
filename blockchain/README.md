# 二手图书交易平台 - 智能合约

## 项目说明

这是二手图书交易平台的智能合约部分，使用Solidity 0.8.20编写，通过Hardhat进行开发、测试和部署。

## 技术栈

- **Solidity** 0.8.20
- **Hardhat** 2.19.0
- **Ethers.js** v6
- **Chai** (测试框架)
- **@nomicfoundation/hardhat-toolbox** (开发工具集)

## 合约功能

### BookMarketplace.sol

主要功能：
1. **直接转账** (`directTransfer`) - 买家直接向卖家转账，无手续费
2. **带手续费购买** (`purchaseBook`) - 平台收取2%手续费
3. **提取手续费** (`withdrawFees`) - 合约所有者提取累计手续费
4. **更新手续费率** (`updateFeeRate`) - 所有者可调整手续费率（最高10%）
5. **转移所有权** (`transferOwnership`) - 转移合约所有权

### 安全特性

- ✅ **防重入攻击**: 使用checks-effects-interactions模式
- ✅ **整数溢出保护**: Solidity 0.8.x自动检查
- ✅ **权限控制**: `onlyOwner`修饰器保护敏感操作
- ✅ **输入验证**: 检查地址有效性、金额大于0等
- ✅ **事件日志记录**: 所有重要操作都触发事件
- ✅ **手续费率限制**: 最高不超过10%

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 编译合约

```bash
npx hardhat compile
```

### 3. 运行测试

```bash
npx hardhat test
```

### 4. 测试覆盖率

```bash
npx hardhat coverage
```

## 部署

### 本地测试网

```bash
# 终端1: 启动本地节点
npx hardhat node

# 终端2: 部署合约
npx hardhat run scripts/deploy.js --network localhost
```

### Sepolia测试网

1. 配置 `.env` 文件：

```bash
cp .env.example .env
# 编辑.env文件，填入你的配置
```

2. 部署合约：

```bash
npx hardhat run scripts/deploy.js --network sepolia
```

3. 验证合约（可选）：

```bash
npx hardhat verify --network sepolia <合约地址>
```

## 配置MetaMask

### 本地网络

- **网络名称**: Localhost 8545
- **RPC URL**: http://127.0.0.1:8545
- **链ID**: 31337
- **货币符号**: ETH

### 导入测试账户

Hardhat本地节点会提供20个测试账户，每个账户有10000 ETH。复制私钥导入到MetaMask即可使用。

## 测试用例

测试覆盖以下场景：

### 部署测试
- ✅ 正确设置所有者
- ✅ 默认手续费率为2%
- ✅ 初始累计手续费为0

### 直接转账测试
- ✅ 成功转账给卖家
- ✅ 触发事件
- ✅ 拒绝金额为0
- ✅ 拒绝无效地址
- ✅ 拒绝自己给自己转账

### 带手续费购买测试
- ✅ 正确计算手续费
- ✅ 累加手续费
- ✅ 触发事件

### 手续费管理测试
- ✅ 所有者提取手续费
- ✅ 非所有者无法提取
- ✅ 更新手续费率
- ✅ 手续费率限制

### 其他功能测试
- ✅ 查询合约余额
- ✅ 转移所有权
- ✅ 接收ETH

## 项目结构

```
blockchain/
├── contracts/
│   └── BookMarketplace.sol      # 主合约（151行）
├── scripts/
│   └── deploy.js                # 部署脚本（自动保存配置）
├── test/
│   └── BookMarketplace.test.js  # 测试用例（完整覆盖）
├── deployments/                 # 部署记录（自动生成）
│   └── localhost-deployment.json
├── cache/                       # 编译缓存
├── artifacts/                   # 编译输出
├── hardhat.config.js            # Hardhat配置（含optimizer）
├── package.json                 # 依赖配置
├── .env.example                 # 环境变量示例
├── .gitignore                   # Git忽略文件
└── README.md                    # 本文件
```

## 合约接口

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

## 前端集成

部署后，合约信息会**自动保存**到 `../frontend/src/config/contract.json`，包含：

```json
{
  "address": "0x5FbDB2315678afecb367f032d93F642f64180aa3",
  "network": "localhost",
  "chainId": 31337,
  "deployedAt": "2024-01-01T00:00:00.000Z",
  "owner": "0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266",
  "feeRate": "200",
  "abi": [...]
}
```

同时在 `deployments/` 文件夹下保存部署记录：

```json
{
  "network": "localhost",
  "contractAddress": "0x5FbDB2315678afecb367f032d93F642f64180aa3",
  "deployer": "0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266",
  "deployedAt": "2024-01-01T00:00:00.000Z",
  "blockNumber": 1
}
```

前端可以直接导入使用：

```javascript
import contractInfo from '@/config/contract.json'
import { ethers } from 'ethers'

// 获取合约实例
const provider = new ethers.BrowserProvider(window.ethereum)
const signer = await provider.getSigner()
const contract = new ethers.Contract(
  contractInfo.address,
  contractInfo.abi,
  signer
)

// 调用合约
const tx = await contract.directTransfer(sellerAddress, {
  value: ethers.parseEther("0.01")
})
await tx.wait()
```

## Gas费用估算

基于Sepolia测试网（实际费用会波动）：

| 操作 | 预估Gas | 备注 |
|------|---------|------|
| 部署合约 | ~500,000 | 一次性 |
| directTransfer | ~30,000 | 每次购买 |
| purchaseBook | ~35,000 | 每次购买 |
| withdrawFees | ~30,000 | 提取手续费 |

## 常用命令

```bash
# 安装依赖
npm install

# 编译合约
npm run compile
# 或 npx hardhat compile

# 运行测试
npm run test
# 或 npx hardhat test

# 测试覆盖率
npm run coverage
# 或 npx hardhat coverage

# 启动本地节点
npm run node
# 或 npx hardhat node

# 部署到本地网络
npm run deploy:local
# 或 npx hardhat run scripts/deploy.js --network localhost

# 部署到Sepolia测试网
npm run deploy:sepolia
# 或 npx hardhat run scripts/deploy.js --network sepolia

# 清除缓存
npx hardhat clean

# 验证合约（Sepolia）
npx hardhat verify --network sepolia <合约地址>
```

## 注意事项

1. **私钥安全**: 
   - 不要将 `.env` 文件提交到Git
   - 不要在公开场合分享私钥
   - 生产环境使用硬件钱包

2. **测试币获取**:
   - Sepolia测试币: https://sepoliafaucet.com/
   - 或使用其他水龙头

3. **Gas费用**:
   - 本地测试网免费
   - 测试网需要测试币
   - 主网需要真实ETH

4. **合约验证**:
   - 验证后可在Etherscan查看源码
   - 增加合约透明度和可信度

5. **升级策略**:
   - 当前合约不可升级
   - 如需升级，考虑使用代理模式

## 故障排查

### 问题1: 编译失败

```bash
# 清除缓存重新编译
npx hardhat clean
npx hardhat compile
```

### 问题2: 测试失败

```bash
# 检查节点是否运行
# 确保没有其他进程占用8545端口
```

### 问题3: 部署失败

```bash
# 检查账户余额
# 检查网络配置
# 查看错误日志
```

## 开发建议

1. **修改合约后务必运行测试**：`npm run test`
2. **部署前检查Gas费用**：使用gas reporter插件
3. **保存好部署地址和交易哈希**：已自动保存到deployments文件夹
4. **在测试网充分测试后再部署主网**：推荐Sepolia测试网
5. **考虑使用多签钱包管理合约**：提高安全性
6. **使用Hardhat console调试**：`npx hardhat console --network localhost`
7. **合约优化**：已启用optimizer，runs=200
8. **版本控制**：使用Git管理代码，不提交.env和node_modules

## package.json脚本说明

```json
{
  "scripts": {
    "compile": "hardhat compile",      // 编译合约
    "test": "hardhat test",            // 运行测试
    "coverage": "hardhat coverage",    // 测试覆盖率
    "node": "hardhat node",            // 启动本地节点
    "deploy:local": "hardhat run scripts/deploy.js --network localhost",
    "deploy:sepolia": "hardhat run scripts/deploy.js --network sepolia"
  }
}
```

## 相关资源

- [Hardhat文档](https://hardhat.org/docs)
- [Solidity文档](https://docs.soliditylang.org/)
- [Ethers.js文档](https://docs.ethers.org/)
- [OpenZeppelin](https://docs.openzeppelin.com/)
- [Sepolia水龙头](https://sepoliafaucet.com/)

## 合约特点总结

### ✅ 已实现功能
1. ✅ **双模式支付**：支持无手续费直接转账和带手续费购买
2. ✅ **手续费管理**：平台可收取2%手续费（可调整，最高10%）
3. ✅ **权限控制**：所有者专属操作（提取手续费、更新费率、转移所有权）
4. ✅ **安全防护**：防重入攻击、输入验证、整数溢出保护
5. ✅ **事件记录**：完整的链上日志，便于追踪和审计
6. ✅ **自动化部署**：脚本自动保存配置到前端和本地
7. ✅ **完整测试**：覆盖所有核心功能和边界情况
8. ✅ **代码优化**：启用Solidity optimizer优化Gas消耗

### 🎯 使用场景
- **二手图书交易平台**：本项目的核心应用
- **P2P交易市场**：任何需要买卖双方直接交易的场景
- **小额支付**：低Gas费用，适合小额高频交易
- **去中心化商城**：可作为支付合约集成到各类电商平台

### 📊 合约数据
- **合约大小**：约3KB（优化后）
- **部署成本**：~500,000 Gas
- **交易成本**：~30,000 Gas/次
- **Solidity版本**：0.8.20
- **代码行数**：151行

## License

MIT
