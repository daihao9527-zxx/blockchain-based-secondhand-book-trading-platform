const hre = require("hardhat");
const fs = require("fs");
const path = require("path");

async function main() {
  console.log("========================================");
  console.log("开始部署 BookMarketplace 合约...");
  console.log("========================================");
  
  // 获取部署账户
  const [deployer] = await hre.ethers.getSigners();
  console.log("部署账户:", deployer.address);
  
  // 获取账户余额
  const balance = await hre.ethers.provider.getBalance(deployer.address);
  console.log("账户余额:", hre.ethers.formatEther(balance), "ETH");
  
  // 部署合约
  console.log("\n正在部署合约...");
  const BookMarketplace = await hre.ethers.getContractFactory("BookMarketplace");
  const contract = await BookMarketplace.deploy();
  
  await contract.waitForDeployment();
  
  const contractAddress = await contract.getAddress();
  console.log("✅ 合约部署成功!");
  console.log("合约地址:", contractAddress);
  
  // 获取合约信息
  const owner = await contract.owner();
  const feeRate = await contract.feeRate();
  
  console.log("\n合约信息:");
  console.log("- 所有者:", owner);
  console.log("- 手续费率:", feeRate.toString(), "基点 (", Number(feeRate) / 100, "%)");
  
  // 保存合约信息到前端配置文件
  console.log("\n正在保存合约配置...");
  
  const contractInfo = {
    address: contractAddress,
    network: hre.network.name,
    chainId: hre.network.config.chainId,
    deployedAt: new Date().toISOString(),
    owner: owner,
    feeRate: feeRate.toString(),
    abi: JSON.parse(contract.interface.formatJson())
  };
  
  // 确保目录存在
  const configDir = path.join(__dirname, "../../frontend/src/config");
  if (!fs.existsSync(configDir)) {
    fs.mkdirSync(configDir, { recursive: true });
  }
  
  // 写入配置文件
  const configPath = path.join(configDir, "contract.json");
  fs.writeFileSync(
    configPath,
    JSON.stringify(contractInfo, null, 2)
  );
  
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
  fs.writeFileSync(
    deploymentPath,
    JSON.stringify(deploymentInfo, null, 2)
  );
  
  console.log("✅ 部署信息已保存到:", deploymentPath);
  
  console.log("\n========================================");
  console.log("部署完成!");
  console.log("========================================");
  
  // 如果是测试网，提示验证合约
  if (hre.network.name === "sepolia") {
    console.log("\n验证合约命令:");
    console.log(`npx hardhat verify --network sepolia ${contractAddress}`);
  }
  
  // 如果是本地网络，提示配置MetaMask
  if (hre.network.name === "localhost" || hre.network.name === "hardhat") {
    console.log("\nMetaMask配置:");
    console.log("- 网络名称: Localhost 8545");
    console.log("- RPC URL: http://127.0.0.1:8545");
    console.log("- 链ID: 31337");
    console.log("- 货币符号: ETH");
  }
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error("\n❌ 部署失败:");
    console.error(error);
    process.exit(1);
  });
