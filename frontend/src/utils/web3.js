import { ethers } from 'ethers'
import { ElMessage } from 'element-plus'

// 动态导入合约配置（如果文件不存在会返回默认值）
let contractInfo = null
try {
  contractInfo = await import('@/config/contract.json')
} catch (error) {
  console.warn('合约配置文件不存在，请先部署智能合约')
}

// 检查MetaMask是否安装
export function checkMetaMask() {
  if (!window.ethereum) {
    ElMessage.error('请安装MetaMask钱包插件')
    window.open('https://metamask.io/download/', '_blank')
    return false
  }
  return true
}

// 连接钱包
export async function connectWallet() {
  if (!checkMetaMask()) return null
  
  try {
    await window.ethereum.request({ method: 'eth_requestAccounts' })
    const provider = new ethers.BrowserProvider(window.ethereum)
    return provider
  } catch (error) {
    console.error('连接钱包失败:', error)
    if (error.code === 4001) {
      ElMessage.warning('您拒绝了连接请求')
    } else {
      ElMessage.error('连接钱包失败: ' + error.message)
    }
    return null
  }
}

// 获取当前账户地址
export async function getCurrentAccount() {
  const provider = await connectWallet()
  if (!provider) return null
  
  try {
    const signer = await provider.getSigner()
    return await signer.getAddress()
  } catch (error) {
    console.error('获取账户失败:', error)
    return null
  }
}

// 获取账户余额
export async function getBalance(address) {
  const provider = await connectWallet()
  if (!provider) return '0'
  
  try {
    const balance = await provider.getBalance(address)
    return ethers.formatEther(balance)
  } catch (error) {
    console.error('获取余额失败:', error)
    return '0'
  }
}

// 获取合约实例
export async function getContract() {
  if (!contractInfo) {
    ElMessage.error('合约配置不存在，请先部署智能合约')
    return null
  }
  
  const provider = await connectWallet()
  if (!provider) return null
  
  try {
    const signer = await provider.getSigner()
    return new ethers.Contract(
      contractInfo.address,
      contractInfo.abi,
      signer
    )
  } catch (error) {
    console.error('获取合约实例失败:', error)
    ElMessage.error('获取合约实例失败')
    return null
  }
}

// 购买图书（调用智能合约）
export async function purchaseBook(sellerAddress, price) {
  try {
    const contract = await getContract()
    if (!contract) throw new Error('无法获取合约实例')
    
    ElMessage.info('正在发起交易，请在MetaMask中确认...')
    
    // 调用合约的directTransfer函数
    const tx = await contract.directTransfer(sellerAddress, {
      value: ethers.parseEther(price.toString())
    })
    
    ElMessage.info('交易已提交，等待确认...')
    
    // 等待交易确认
    const receipt = await tx.wait()
    
    return {
      success: true,
      txHash: receipt.hash
    }
  } catch (error) {
    console.error('购买失败:', error)
    
    if (error.code === 4001) {
      throw new Error('您取消了交易')
    } else if (error.code === 'INSUFFICIENT_FUNDS') {
      throw new Error('账户余额不足')
    } else {
      throw new Error(error.message || '交易失败')
    }
  }
}

// 监听账户变化
export function onAccountsChanged(callback) {
  if (window.ethereum) {
    window.ethereum.on('accountsChanged', callback)
  }
}

// 监听网络变化
export function onChainChanged(callback) {
  if (window.ethereum) {
    window.ethereum.on('chainChanged', callback)
  }
}

// 移除监听
export function removeListeners() {
  if (window.ethereum) {
    window.ethereum.removeAllListeners('accountsChanged')
    window.ethereum.removeAllListeners('chainChanged')
  }
}
