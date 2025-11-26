const { expect } = require("chai");
const { ethers } = require("hardhat");

describe("BookMarketplace", function () {
  let contract;
  let owner;
  let buyer;
  let seller;
  let addr1;

  beforeEach(async function () {
    // 获取测试账户
    [owner, buyer, seller, addr1] = await ethers.getSigners();
    
    // 部署合约
    const BookMarketplace = await ethers.getContractFactory("BookMarketplace");
    contract = await BookMarketplace.deploy();
    await contract.waitForDeployment();
  });

  describe("部署", function () {
    it("应该设置正确的所有者", async function () {
      expect(await contract.owner()).to.equal(owner.address);
    });

    it("应该设置默认手续费率为2%", async function () {
      expect(await contract.feeRate()).to.equal(200);
    });

    it("初始累计手续费应该为0", async function () {
      expect(await contract.totalFees()).to.equal(0);
    });
  });

  describe("直接转账 (directTransfer)", function () {
    it("应该成功转账给卖家", async function () {
      const amount = ethers.parseEther("0.01");
      const sellerBalanceBefore = await ethers.provider.getBalance(seller.address);
      
      await contract.connect(buyer).directTransfer(seller.address, {
        value: amount
      });
      
      const sellerBalanceAfter = await ethers.provider.getBalance(seller.address);
      expect(sellerBalanceAfter - sellerBalanceBefore).to.equal(amount);
    });

    it("应该触发BookPurchased事件", async function () {
      const amount = ethers.parseEther("0.01");
      
      await expect(
        contract.connect(buyer).directTransfer(seller.address, {
          value: amount
        })
      )
        .to.emit(contract, "BookPurchased")
        .withArgs(buyer.address, seller.address, amount, 0, await getBlockTimestamp());
    });

    it("应该拒绝金额为0的转账", async function () {
      await expect(
        contract.connect(buyer).directTransfer(seller.address, {
          value: 0
        })
      ).to.be.revertedWith("Payment must be greater than 0");
    });

    it("应该拒绝无效的卖家地址", async function () {
      await expect(
        contract.connect(buyer).directTransfer(ethers.ZeroAddress, {
          value: ethers.parseEther("0.01")
        })
      ).to.be.revertedWith("Invalid seller address");
    });

    it("应该拒绝自己给自己转账", async function () {
      await expect(
        contract.connect(buyer).directTransfer(buyer.address, {
          value: ethers.parseEther("0.01")
        })
      ).to.be.revertedWith("Cannot buy from yourself");
    });
  });

  describe("带手续费购买 (purchaseBook)", function () {
    it("应该正确计算并扣除手续费", async function () {
      const amount = ethers.parseEther("1.0");
      const expectedFee = amount * 200n / 10000n; // 2%
      const expectedSellerAmount = amount - expectedFee;
      
      const sellerBalanceBefore = await ethers.provider.getBalance(seller.address);
      
      await contract.connect(buyer).purchaseBook(seller.address, {
        value: amount
      });
      
      const sellerBalanceAfter = await ethers.provider.getBalance(seller.address);
      expect(sellerBalanceAfter - sellerBalanceBefore).to.equal(expectedSellerAmount);
      expect(await contract.totalFees()).to.equal(expectedFee);
    });

    it("应该触发BookPurchased事件", async function () {
      const amount = ethers.parseEther("0.01");
      const expectedFee = amount * 200n / 10000n;
      
      await expect(
        contract.connect(buyer).purchaseBook(seller.address, {
          value: amount
        })
      )
        .to.emit(contract, "BookPurchased")
        .withArgs(buyer.address, seller.address, amount, expectedFee, await getBlockTimestamp());
    });

    it("应该累加手续费", async function () {
      const amount = ethers.parseEther("0.01");
      const expectedFee = amount * 200n / 10000n;
      
      await contract.connect(buyer).purchaseBook(seller.address, {
        value: amount
      });
      
      await contract.connect(addr1).purchaseBook(seller.address, {
        value: amount
      });
      
      expect(await contract.totalFees()).to.equal(expectedFee * 2n);
    });
  });

  describe("提取手续费 (withdrawFees)", function () {
    beforeEach(async function () {
      // 先进行一笔交易产生手续费
      const amount = ethers.parseEther("1.0");
      await contract.connect(buyer).purchaseBook(seller.address, {
        value: amount
      });
    });

    it("所有者应该能提取手续费", async function () {
      const feesBefore = await contract.totalFees();
      const ownerBalanceBefore = await ethers.provider.getBalance(owner.address);
      
      const tx = await contract.connect(owner).withdrawFees();
      const receipt = await tx.wait();
      const gasUsed = receipt.gasUsed * receipt.gasPrice;
      
      const ownerBalanceAfter = await ethers.provider.getBalance(owner.address);
      
      expect(ownerBalanceAfter - ownerBalanceBefore + gasUsed).to.equal(feesBefore);
      expect(await contract.totalFees()).to.equal(0);
    });

    it("应该触发FeesWithdrawn事件", async function () {
      const fees = await contract.totalFees();
      
      await expect(contract.connect(owner).withdrawFees())
        .to.emit(contract, "FeesWithdrawn")
        .withArgs(owner.address, fees, await getBlockTimestamp());
    });

    it("非所有者不能提取手续费", async function () {
      await expect(
        contract.connect(buyer).withdrawFees()
      ).to.be.revertedWith("Only owner can call this function");
    });

    it("没有手续费时不能提取", async function () {
      await contract.connect(owner).withdrawFees();
      
      await expect(
        contract.connect(owner).withdrawFees()
      ).to.be.revertedWith("No fees to withdraw");
    });
  });

  describe("更新手续费率 (updateFeeRate)", function () {
    it("所有者应该能更新手续费率", async function () {
      const newRate = 300; // 3%
      
      await contract.connect(owner).updateFeeRate(newRate);
      
      expect(await contract.feeRate()).to.equal(newRate);
    });

    it("应该触发FeeRateUpdated事件", async function () {
      const oldRate = await contract.feeRate();
      const newRate = 300;
      
      await expect(contract.connect(owner).updateFeeRate(newRate))
        .to.emit(contract, "FeeRateUpdated")
        .withArgs(oldRate, newRate, await getBlockTimestamp());
    });

    it("非所有者不能更新手续费率", async function () {
      await expect(
        contract.connect(buyer).updateFeeRate(300)
      ).to.be.revertedWith("Only owner can call this function");
    });

    it("手续费率不能超过10%", async function () {
      await expect(
        contract.connect(owner).updateFeeRate(1001)
      ).to.be.revertedWith("Fee rate cannot exceed 10%");
    });
  });

  describe("其他功能", function () {
    it("应该返回正确的合约余额", async function () {
      const amount = ethers.parseEther("1.0");
      await contract.connect(buyer).purchaseBook(seller.address, {
        value: amount
      });
      
      const expectedBalance = amount * 200n / 10000n; // 手续费
      expect(await contract.getContractBalance()).to.equal(expectedBalance);
    });

    it("所有者应该能转移所有权", async function () {
      await contract.connect(owner).transferOwnership(addr1.address);
      
      expect(await contract.owner()).to.equal(addr1.address);
    });

    it("非所有者不能转移所有权", async function () {
      await expect(
        contract.connect(buyer).transferOwnership(addr1.address)
      ).to.be.revertedWith("Only owner can call this function");
    });

    it("不能转移所有权给零地址", async function () {
      await expect(
        contract.connect(owner).transferOwnership(ethers.ZeroAddress)
      ).to.be.revertedWith("Invalid new owner address");
    });

    it("应该能接收ETH", async function () {
      const amount = ethers.parseEther("0.5");
      
      await owner.sendTransaction({
        to: await contract.getAddress(),
        value: amount
      });
      
      expect(await contract.totalFees()).to.equal(amount);
    });
  });

  // 辅助函数：获取当前区块时间戳
  async function getBlockTimestamp() {
    const blockNumber = await ethers.provider.getBlockNumber();
    const block = await ethers.provider.getBlock(blockNumber);
    return block.timestamp + 1; // 下一个区块的时间戳
  }
});
