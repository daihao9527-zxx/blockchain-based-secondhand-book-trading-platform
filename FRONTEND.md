# 前端开发详细文档

## 📱 技术栈

- **核心框架**: Vue 3 (Composition API)
- **构建工具**: Vite 4.x
- **路由管理**: Vue Router 4
- **状态管理**: Pinia
- **HTTP客户端**: Axios
- **区块链交互**: Ethers.js v6
- **UI框架**: Element Plus（推荐）
- **CSS预处理器**: SCSS

---

## 🗂️ 项目结构

```
frontend/
├── src/
│   ├── views/           # 5个页面组件
│   │   ├── Login.vue
│   │   ├── Register.vue
│   │   ├── BookList.vue
│   │   ├── SellBook.vue
│   │   └── Profile.vue
│   ├── router/          # 路由配置
│   ├── store/           # 状态管理
│   ├── utils/           # 工具函数
│   │   ├── request.js   # Axios封装
│   │   └── web3.js      # Ethers.js封装
│   └── config/          # 配置文件
│       └── contract.json # 合约地址和ABI
└── package.json
```

---

## 📄 页面设计

### 1. 登录页面 (/login)
- 用户名/密码输入
- 登录按钮（带loading状态）
- 跳转注册链接
- 错误提示

### 2. 注册页面 (/register)
- 用户名、邮箱、密码输入
- 表单验证（用户名3-20字符，密码至少6位）
- 注册按钮
- 返回登录链接

### 3. 买书页面 (/books)
- 图书列表展示（表格形式）
- 显示：书名、价格（ETH）、库存、卖家、描述
- 搜索功能
- **多数量购买**：购买按钮弹出对话框，可输入数量
- 分页

**初始数据**：系统预置20种书，每种30本，分为两类：

#### 计算机类图书（10种）
1. 深入理解计算机系统 - 0.01 ETH
2. 算法导论 - 0.015 ETH
3. 操作系统概念 - 0.012 ETH
4. 计算机网络 - 0.01 ETH
5. 数据库系统概念 - 0.011 ETH
6. 离散数学及其应用 - 0.009 ETH
7. 计算机组成与设计 - 0.013 ETH
8. 计算机程序的构造和解释 - 0.014 ETH
9. 密码学 - 0.01 ETH
10. 代码大全 - 0.012 ETH

#### 大学学习类图书（10种）
11. 高等数学（上册） - 0.008 ETH
12. 线性代数 - 0.007 ETH
13. 概率论与数理统计 - 0.009 ETH
14. 大学物理（力学篇） - 0.01 ETH
15. 大学英语综合教程1 - 0.006 ETH
16. 马克思主义基本原理 - 0.005 ETH
17. 中国近现代史纲要 - 0.005 ETH
18. 毛泽东思想和中国特色社会主义理论 - 0.006 ETH
19. 大学生心理健康教育 - 0.004 ETH
20. 大学体育与健康 - 0.005 ETH

> 💡 **注意**：所有图书由admin账户发布，seller为admin

### 4. 卖书页面 (/sell)
- 发布图书表单（书名、价格、库存、描述）
- 我的在售图书列表
- 下架功能

### 5. 我的页面 (/profile)
- 显示用户名
- 显示EOA账号地址
- 显示账户余额（ETH）
- 连接/断开MetaMask按钮
- **已有图书**（新增）
  - admin用户：显示作为卖家上架的所有在售图书及库存
  - 普通用户：显示购买的图书及累计数量
  - 按图书分组统计
- 我的购买订单列表
- 我的在售图书列表（可下架）
- 我的销售订单列表
- **admin专用**：数据重置按钮（删除所有订单和非admin用户，恢复20本初始图书库存）

---

## 🔧 核心功能实现

### 1. Axios封装 (utils/request.js)

```javascript
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('token')
          router.push('/login')
          break
        case 403:
          ElMessage.error('没有权限')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
        default:
          ElMessage.error(error.response.data.message || '请求失败')
      }
    }
    return Promise.reject(error)
  }
)

export default request
```

### 2. Web3工具封装 (utils/web3.js)

```javascript
import { ethers } from 'ethers'
import { ElMessage } from 'element-plus'
import contractInfo from '@/config/contract.json'

// 检查MetaMask是否安装
export function checkMetaMask() {
  if (!window.ethereum) {
    ElMessage.error('请安装MetaMask钱包')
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
    ElMessage.error('连接钱包失败: ' + error.message)
    return null
  }
}

// 获取当前账户地址
export async function getCurrentAccount() {
  const provider = await connectWallet()
  if (!provider) return null
  
  const signer = await provider.getSigner()
  return await signer.getAddress()
}

// 获取账户余额
export async function getBalance(address) {
  const provider = await connectWallet()
  if (!provider) return '0'
  
  const balance = await provider.getBalance(address)
  return ethers.formatEther(balance)
}

// 获取合约实例
export async function getContract() {
  const provider = await connectWallet()
  if (!provider) return null
  
  const signer = await provider.getSigner()
  return new ethers.Contract(
    contractInfo.address,
    contractInfo.abi,
    signer
  )
}

// 购买图书（调用智能合约）
export async function purchaseBook(sellerAddress, price) {
  try {
    const contract = await getContract()
    if (!contract) throw new Error('无法获取合约实例')
    
    // 调用合约的directTransfer函数
    const tx = await contract.directTransfer(sellerAddress, {
      value: ethers.parseEther(price.toString())
    })
    
    // 等待交易确认
    const receipt = await tx.wait()
    
    return {
      success: true,
      txHash: receipt.hash
    }
  } catch (error) {
    console.error('购买失败:', error)
    throw error
  }
}
```

### 3. 路由配置 (router/index.js)

```javascript
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/books'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/books',
    name: 'BookList',
    component: () => import('@/views/BookList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/sell',
    name: 'SellBook',
    component: () => import('@/views/SellBook.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && token) {
    next('/books')
  } else {
    next()
  }
})

export default router
```

### 4. 购买图书完整流程（支持多数量）

```javascript
// 在BookList.vue中
async function handleBuy(book) {
  try {
    // 1. 弹出对话框，输入购买数量
    const { value: quantity } = await ElMessageBox.prompt(
      `请输入购买《${book.title}》的数量（当前库存：${book.stock}）`,
      '购买图书',
      {
        confirmButtonText: '确认购买',
        cancelButtonText: '取消',
        inputPattern: /^[1-9]\d*$/,
        inputErrorMessage: '请输入有效的正整数',
        inputValue: '1'
      }
    )
    
    const qty = parseInt(quantity)
    
    // 2. 检查库存
    if (qty > book.stock) {
      ElMessage.error(`库存不足，当前库存：${book.stock}`)
      return
    }
    
    loading.value = true
    
    // 3. 计算总价
    const totalPrice = (parseFloat(book.price) * qty).toFixed(6)
    
    // 4. 调用智能合约转账
    const result = await purchaseBook(book.sellerAddress, totalPrice)
    
    // 5. 调用后端API创建订单
    await createOrder({
      bookId: book.id,
      quantity: qty,  // 传递购买数量
      txHash: result.txHash
    })
    
    // 6. 提示成功并刷新列表
    ElMessage.success(`购买成功！共${qty}本，总价${totalPrice} ETH`)
    fetchBooks()
    
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('购买失败: ' + (error.message || '未知错误'))
    }
  } finally {
    loading.value = false
  }
}
```

### 5. 已有图书功能实现

```javascript
// 在Profile.vue中
import { computed } from 'vue'
import { useUserStore } from '@/store'
import { orderApi } from '@/api'

const userStore = useUserStore()
const ownedBooks = ref([])
const loadingOwnedBooks = ref(false)

// 判断是否为admin用户
const isAdmin = computed(() => {
  return userStore.userInfo?.username === 'admin'
})

// 获取已有图书
async function fetchOwnedBooks() {
  loadingOwnedBooks.value = true
  try {
    const res = await orderApi.getOwnedBooks()
    ownedBooks.value = res.data
  } catch (error) {
    console.error('获取已有图书失败:', error)
  } finally {
    loadingOwnedBooks.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchOwnedBooks()
})
```

**界面展示**：
- admin用户：显示“📚 已有图书（库存管理）”
  - 列表显示所有在售图书
  - 数量列显示“库存数量”
  - 显示库存数（会随着购买减少）
  
- 普通用户：显示“📚 已有图书”
  - 列表显示购买的图书
  - 数量列显示“拥有数量”
  - 显示累计购买数量（多次购买同一本书会累加）
  - 显示卖家地址

---

## 🎨 UI设计要点

### 1. 整体风格
- 现代简洁的设计风格
- 使用渐变色背景（登录/注册页）
- 卡片式布局
- 响应式设计

### 2. 颜色方案
- 主色调：#667eea（紫蓝色）
- 辅助色：#764ba2（紫色）
- 成功色：#67C23A
- 警告色：#E6A23C
- 危险色：#F56C6C

### 3. 组件使用
- 表单：Element Plus Form
- 表格：Element Plus Table
- 按钮：带loading状态
- 消息提示：ElMessage
- 确认框：ElMessageBox

---

## 📦 依赖安装

```json
{
  "dependencies": {
    "vue": "^3.3.0",
    "vue-router": "^4.2.0",
    "pinia": "^2.1.0",
    "axios": "^1.4.0",
    "ethers": "^6.7.0",
    "element-plus": "^2.3.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^4.2.0",
    "vite": "^4.4.0",
    "sass": "^1.63.0"
  }
}
```

---

## 🚀 启动项目

```bash
# 安装依赖
npm install

# 开发模式
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

---

## ✅ 功能清单

### 基础功能
- [x] 5个页面全部完成
- [x] 路由配置和守卫
- [x] Axios请求拦截器
- [x] MetaMask连接功能
- [x] 智能合约调用
- [x] 错误处理和提示
- [x] 响应式布局
- [x] 表单验证
- [x] Loading状态
- [x] 页面显示用户名

### 高级功能
- [x] 多数量购买
- [x] 已有图书统计
- [x] 智能区分admin/普通用户
- [x] 账户切换钱包重连
- [x] admin数据重置功能
- [x] 我的在售图书管理（下架）

---

## 🔑 重要特性

### 1. 多数量购买
- ✅ 购买时弹出输入框，默认1本
- ✅ 自动检查库存是否足够
- ✅ 计算总价（价格 × 数量）
- ✅ 支持一次购买多本同一图书

### 2. 已有图书功能
- ✅ **admin用户**：显示作为卖家上架的所有在售图书（库存管理）
- ✅ **普通用户**：显示购买的图书及累计数量
- ✅ 智能区分用户类型
- ✅ 按图书分组统计

### 3. admin管理功能
- ✅ 数据重置：仅admin可用
- ✅ 保留admin账户和20本初始图书
- ✅ 删除所有订单和非admin用户
- ✅ 恢复初始图书库存为30

### 4. 账户切换
- ✅ 登录时自动清除之前的钱包信息
- ✅ 需要重新连接MetaMask
- ✅ 确保每个账户使用独立的钱包
