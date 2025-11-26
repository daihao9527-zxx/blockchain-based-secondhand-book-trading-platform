// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

/**
 * @title BookMarketplace
 * @dev 二手图书交易平台智能合约
 * @notice 用于处理图书交易的支付转账
 */
contract BookMarketplace {
    // 合约所有者
    address public owner;
    
    // 手续费率（基点，200 = 2%）
    uint256 public feeRate = 200;
    
    // 累计手续费
    uint256 public totalFees;
    
    // 交易事件
    event BookPurchased(
        address indexed buyer,
        address indexed seller,
        uint256 amount,
        uint256 fee,
        uint256 timestamp
    );
    
    // 手续费提取事件
    event FeesWithdrawn(
        address indexed owner,
        uint256 amount,
        uint256 timestamp
    );
    
    // 手续费率更新事件
    event FeeRateUpdated(
        uint256 oldRate,
        uint256 newRate,
        uint256 timestamp
    );
    
    // 仅所有者修饰器
    modifier onlyOwner() {
        require(msg.sender == owner, "Only owner can call this function");
        _;
    }
    
    /**
     * @dev 构造函数，设置合约所有者
     */
    constructor() {
        owner = msg.sender;
    }
    
    /**
     * @dev 直接转账给卖家（无手续费）
     * @param seller 卖家地址
     */
    function directTransfer(address payable seller) external payable {
        require(msg.value > 0, "Payment must be greater than 0");
        require(seller != address(0), "Invalid seller address");
        require(seller != msg.sender, "Cannot buy from yourself");
        
        // 转账给卖家
        (bool success, ) = seller.call{value: msg.value}("");
        require(success, "Transfer failed");
        
        // 触发事件
        emit BookPurchased(msg.sender, seller, msg.value, 0, block.timestamp);
    }
    
    /**
     * @dev 带手续费的购买（平台收取2%手续费）
     * @param seller 卖家地址
     */
    function purchaseBook(address payable seller) external payable {
        require(msg.value > 0, "Payment must be greater than 0");
        require(seller != address(0), "Invalid seller address");
        require(seller != msg.sender, "Cannot buy from yourself");
        
        // 计算手续费和卖家应得金额
        uint256 fee = (msg.value * feeRate) / 10000;
        uint256 sellerAmount = msg.value - fee;
        
        // 累加手续费
        totalFees += fee;
        
        // 转账给卖家
        (bool success, ) = seller.call{value: sellerAmount}("");
        require(success, "Transfer to seller failed");
        
        // 触发事件
        emit BookPurchased(msg.sender, seller, msg.value, fee, block.timestamp);
    }
    
    /**
     * @dev 提取累计的手续费（仅所有者）
     */
    function withdrawFees() external onlyOwner {
        require(totalFees > 0, "No fees to withdraw");
        
        uint256 amount = totalFees;
        totalFees = 0;
        
        // 转账给所有者
        (bool success, ) = owner.call{value: amount}("");
        require(success, "Withdrawal failed");
        
        // 触发事件
        emit FeesWithdrawn(owner, amount, block.timestamp);
    }
    
    /**
     * @dev 更新手续费率（仅所有者）
     * @param newRate 新的手续费率（基点）
     */
    function updateFeeRate(uint256 newRate) external onlyOwner {
        require(newRate <= 1000, "Fee rate cannot exceed 10%");
        
        uint256 oldRate = feeRate;
        feeRate = newRate;
        
        // 触发事件
        emit FeeRateUpdated(oldRate, newRate, block.timestamp);
    }
    
    /**
     * @dev 获取合约余额
     * @return 合约当前余额
     */
    function getContractBalance() external view returns (uint256) {
        return address(this).balance;
    }
    
    /**
     * @dev 转移合约所有权（仅所有者）
     * @param newOwner 新所有者地址
     */
    function transferOwnership(address newOwner) external onlyOwner {
        require(newOwner != address(0), "Invalid new owner address");
        owner = newOwner;
    }
    
    /**
     * @dev 接收ETH的回退函数
     */
    receive() external payable {
        totalFees += msg.value;
    }
}
