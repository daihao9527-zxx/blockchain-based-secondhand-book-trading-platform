import { defineStore } from 'pinia'
import { ref } from 'vue'
import { userApi } from '@/api'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const walletAddress = ref('')
  const balance = ref('0')
  
  // 设置token
  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }
  
  // 设置用户信息
  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }
  
  // 设置钱包地址
  function setWalletAddress(address) {
    walletAddress.value = address
  }
  
  // 设置余额
  function setBalance(newBalance) {
    balance.value = newBalance
  }
  
  // 获取用户信息
  async function fetchUserInfo() {
    try {
      const res = await userApi.getUserInfo()
      setUserInfo(res.data)
      return res.data
    } catch (error) {
      console.error('获取用户信息失败:', error)
      return null
    }
  }
  
  // 登出
  function logout() {
    token.value = ''
    userInfo.value = null
    walletAddress.value = ''
    balance.value = '0'
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  // 初始化用户信息
  function init() {
    const savedUserInfo = localStorage.getItem('userInfo')
    if (savedUserInfo) {
      try {
        userInfo.value = JSON.parse(savedUserInfo)
      } catch (error) {
        console.error('解析用户信息失败:', error)
      }
    }
  }
  
  return {
    userInfo,
    token,
    walletAddress,
    balance,
    setToken,
    setUserInfo,
    setWalletAddress,
    setBalance,
    fetchUserInfo,
    logout,
    init
  }
})
