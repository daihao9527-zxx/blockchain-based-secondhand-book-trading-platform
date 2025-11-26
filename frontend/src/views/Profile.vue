<template>
  <div class="profile-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-left">
        <el-icon :size="32" color="#667eea" class="logo-icon">
          <Avatar />
        </el-icon>
        <h2 class="page-title">👤 个人中心</h2>
      </div>
      <div class="header-right">
        <el-button @click="$router.push('/books')" class="nav-btn">
          <el-icon><ShoppingCart /></el-icon>
          买书
        </el-button>
        <el-button @click="$router.push('/sell')" class="nav-btn">
          <el-icon><Sell /></el-icon>
          卖书
        </el-button>
      </div>
    </div>
    
    <!-- 用户信息卡片 -->
    <el-card class="user-card">
      <template #header>
        <span class="card-title">个人信息</span>
      </template>
      
      <div class="user-info">
        <div class="info-item">
          <span class="label">用户名：</span>
          <span class="value">{{ userStore.userInfo?.username || '-' }}</span>
        </div>
        
        <div class="info-item">
          <span class="label">邮箱：</span>
          <span class="value">{{ userStore.userInfo?.email || '-' }}</span>
        </div>
        
        <div class="info-item">
          <span class="label">EOA地址：</span>
          <span class="value address">{{ walletAddress || '未连接' }}</span>
          <el-button
            v-if="!walletAddress"
            type="primary"
            size="small"
            :loading="connecting"
            @click="handleConnect"
          >
            连接钱包
          </el-button>
          <el-button
            v-else
            size="small"
            @click="copyAddress"
          >
            复制地址
          </el-button>
        </div>
        
        <div class="info-item">
          <span class="label">账户余额：</span>
          <span class="value balance">{{ balance }} ETH</span>
          <el-button
            v-if="walletAddress"
            size="small"
            @click="refreshBalance"
            :loading="refreshing"
          >
            刷新
          </el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 已有图书 -->
    <el-card class="orders-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">📚 已有图书 {{ isAdmin ? '（库存管理）' : '' }}</span>
          <el-button size="small" @click="fetchOwnedBooks">刷新</el-button>
        </div>
      </template>
      
      <el-alert
        v-if="isAdmin"
        title="admin账户显示您作为卖家上架的所有在售图书及其库存数量"
        type="info"
        :closable="false"
        style="margin-bottom: 15px"
      />
      <el-alert
        v-else
        title="显示您通过购买获得的所有图书及拥有数量"
        type="info"
        :closable="false"
        style="margin-bottom: 15px"
      />
      
      <el-table
        :data="ownedBooks"
        v-loading="loadingOwnedBooks"
        style="width: 100%"
        :empty-text="ownedBooks.length === 0 ? (isAdmin ? '暂无上架图书' : '暂无图书，去买书页面购买吧！') : ''"
      >
        <el-table-column prop="title" label="书名" min-width="200" />
        <el-table-column prop="description" label="简介" min-width="300" show-overflow-tooltip />
        <el-table-column prop="price" label="价格 (ETH)" width="150" align="center">
          <template #default="{ row }">
            <span class="price">{{ row.price }} ETH</span>
          </template>
        </el-table-column>
        <el-table-column :label="isAdmin ? '库存数量' : '拥有数量'" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="success" size="large">
              <strong>{{ row.totalQuantity }} 本</strong>
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="!isAdmin" prop="sellerAddress" label="卖家地址" width="150" show-overflow-tooltip />
      </el-table>
    </el-card>
    
    <!-- 我的购买订单 -->
    <el-card class="orders-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">我的购买订单</span>
          <el-button size="small" @click="fetchPurchases">刷新</el-button>
        </div>
      </template>
      
      <el-table
        :data="purchases"
        v-loading="loadingPurchases"
        style="width: 100%"
      >
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="bookTitle" label="书名" min-width="200" />
        <el-table-column prop="price" label="价格 (ETH)" width="120">
          <template #default="{ row }">
            <span class="price">{{ row.price }} ETH</span>
          </template>
        </el-table-column>
        <el-table-column prop="sellerName" label="卖家" width="120" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'completed' ? 'success' : 'warning'">
              {{ row.status === 'completed' ? '已完成' : '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="txHash" label="交易哈希" width="150" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="购买时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 我的在售图书 -->
    <el-card class="orders-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">我的在售图书</span>
          <el-button size="small" @click="fetchMyBooks">刷新</el-button>
        </div>
      </template>
      
      <el-table
        :data="myBooks"
        v-loading="loadingBooks"
        style="width: 100%"
      >
        <el-table-column prop="title" label="书名" min-width="200" />
        <el-table-column prop="price" label="价格 (ETH)" width="120">
          <template #default="{ row }">
            <span class="price">{{ row.price }} ETH</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.stock > 10 ? 'success' : row.stock > 0 ? 'warning' : 'danger'">
              {{ row.stock }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === 'active' ? '在售' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'active'"
              type="danger"
              size="small"
              @click="handleRemoveBook(row)"
            >
              下架
            </el-button>
            <el-tag v-else type="info">已下架</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 我的销售订单 -->
    <el-card class="orders-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">我的销售订单</span>
          <el-button size="small" @click="fetchSales">刷新</el-button>
        </div>
      </template>
      
      <el-table
        :data="sales"
        v-loading="loadingSales"
        style="width: 100%"
      >
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="bookTitle" label="书名" min-width="200" />
        <el-table-column prop="price" label="价格 (ETH)" width="120">
          <template #default="{ row }">
            <span class="price">{{ row.price }} ETH</span>
          </template>
        </el-table-column>
        <el-table-column prop="buyerName" label="买家" width="120" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'completed' ? 'success' : 'warning'">
              {{ row.status === 'completed' ? '已完成' : '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="txHash" label="交易哈希" width="150" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="销售时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- Admin专用：重置数据按钮 -->
    <el-card v-if="isAdmin" class="admin-card">
      <template #header>
        <span class="card-title">管理员操作</span>
      </template>
      <div class="admin-actions">
        <el-alert
          title="危险操作"
          type="warning"
          description="重置数据将删除所有订单、非admin用户和新建图书，并恢复20种初始图书库存"
          show-icon
          :closable="false"
        />
        <el-button
          type="danger"
          :loading="resetting"
          @click="handleResetData"
          style="margin-top: 20px"
        >
          重置所有数据
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi, bookApi } from '@/api'
import { getCurrentAccount, getBalance, onAccountsChanged, onChainChanged, removeListeners } from '@/utils/web3'
import { useUserStore } from '@/store'
import request from '@/utils/request'

const userStore = useUserStore()

const connecting = ref(false)
const refreshing = ref(false)
const loadingPurchases = ref(false)
const loadingSales = ref(false)

const walletAddress = ref('')
const balance = ref('0')
const purchases = ref([])
const sales = ref([])
const myBooks = ref([])
const loadingBooks = ref(false)
const resetting = ref(false)
const ownedBooks = ref([])
const loadingOwnedBooks = ref(false)

// 判断是否是admin
const isAdmin = computed(() => {
  return userStore.userInfo?.username === 'admin'
})

// 连接钱包
const handleConnect = async () => {
  connecting.value = true
  
  try {
    const address = await getCurrentAccount()
    if (address) {
      walletAddress.value = address
      userStore.setWalletAddress(address)
      
      // 更新后端钱包地址
      await userApi.updateWallet(address)
      
      // 获取余额
      await refreshBalance()
      
      ElMessage.success('钱包连接成功')
    }
  } catch (error) {
    console.error('连接钱包失败:', error)
  } finally {
    connecting.value = false
  }
}

// 刷新余额
const refreshBalance = async () => {
  if (!walletAddress.value) return
  
  refreshing.value = true
  
  try {
    const bal = await getBalance(walletAddress.value)
    balance.value = parseFloat(bal).toFixed(4)
    userStore.setBalance(balance.value)
  } catch (error) {
    console.error('获取余额失败:', error)
  } finally {
    refreshing.value = false
  }
}

// 复制地址
const copyAddress = () => {
  if (navigator.clipboard) {
    navigator.clipboard.writeText(walletAddress.value)
    ElMessage.success('地址已复制')
  } else {
    ElMessage.warning('浏览器不支持复制功能')
  }
}

// 获取购买订单
const fetchPurchases = async () => {
  loadingPurchases.value = true
  
  try {
    const res = await orderApi.getMyPurchases()
    purchases.value = res.data
  } catch (error) {
    console.error('获取购买订单失败:', error)
  } finally {
    loadingPurchases.value = false
  }
}

// 获取销售订单
const fetchSales = async () => {
  loadingSales.value = true
  
  try {
    const res = await orderApi.getMySales()
    sales.value = res.data
  } catch (error) {
    console.error('获取销售订单失败:', error)
  } finally {
    loadingSales.value = false
  }
}

// 获取我的图书
const fetchMyBooks = async () => {
  loadingBooks.value = true
  
  try {
    const res = await bookApi.getMyBooks()
    myBooks.value = res.data
  } catch (error) {
    console.error('获取我的图书失败:', error)
  } finally {
    loadingBooks.value = false
  }
}

// 获取已有图书
const fetchOwnedBooks = async () => {
  loadingOwnedBooks.value = true
  
  try {
    const res = await orderApi.getOwnedBooks()
    ownedBooks.value = res.data
  } catch (error) {
    console.error('获取已有图书失败:', error)
    ElMessage.error('获取已有图书失败: ' + (error.response?.data?.message || error.message || '未知错误'))
  } finally {
    loadingOwnedBooks.value = false
  }
}

// 下架图书
const handleRemoveBook = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确认下架《${book.title}》？`,
      '确认下架',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await bookApi.deleteBook(book.id)
    ElMessage.success('下架成功')
    fetchMyBooks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('下架失败: ' + (error.response?.data?.message || error.message || '未知错误'))
    }
  }
}

// 重置数据（仅admin）
const handleResetData = async () => {
  try {
    await ElMessageBox.confirm(
      '确认重置所有数据？此操作将：\n' +
      '1. 删除所有订单记录\n' +
      '2. 删除所有非admin用户\n' +
      '3. 删除新用户上架的图书\n' +
      '4. 重置20种初始图书库存为30\n' +
      '5. 重新上架被下架的初始图书',
      '危险操作',
      {
        confirmButtonText: '确认重置',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    
    resetting.value = true
    
    try {
      const response = await request.post('/api/admin/reset-data')
      ElMessage.success(response.data || '数据重置成功')
      
      // 刷新所有数据
      setTimeout(() => {
        fetchPurchases()
        fetchSales()
        fetchMyBooks()
        ElMessage.info('请清除浏览器localStorage后刷新页面')
      }, 1000)
    } catch (error) {
      ElMessage.error('重置失败: ' + (error.response?.data?.message || error.message || '未知错误'))
    }
  } catch (error) {
    // 用户取消
  } finally {
    resetting.value = false
  }
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 监听账户变化
const handleAccountsChanged = (accounts) => {
  if (accounts.length === 0) {
    walletAddress.value = ''
    balance.value = '0'
    ElMessage.warning('钱包已断开连接')
  } else {
    walletAddress.value = accounts[0]
    refreshBalance()
    ElMessage.info('账户已切换')
  }
}

// 监听网络变化
const handleChainChanged = () => {
  window.location.reload()
}

onMounted(async () => {
  // 尝试自动连接钱包
  const address = await getCurrentAccount()
  if (address) {
    walletAddress.value = address
    await refreshBalance()
  }
  
  // 获取订单和图书
  fetchOwnedBooks()
  fetchPurchases()
  fetchSales()
  fetchMyBooks()
  
  // 监听钱包事件
  onAccountsChanged(handleAccountsChanged)
  onChainChanged(handleChainChanged)
})

onUnmounted(() => {
  removeListeners()
})
</script>

<style scoped lang="scss">
.profile-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eaf6 100%);
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px 30px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4px;
    background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  }
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  
  .logo-icon {
    animation: pulse 2s ease-in-out infinite;
  }
}

.page-title {
  font-size: 26px;
  font-weight: bold;
  color: #333;
  margin: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-right {
  display: flex;
  gap: 12px;
  
  .nav-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
    }
  }
}

.user-card {
  margin-bottom: 24px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 6px 24px rgba(102, 126, 234, 0.15);
  }
}

.user-info {
  .info-item {
    display: flex;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .label {
      width: 120px;
      color: #666;
      font-weight: 500;
    }
    
    .value {
      flex: 1;
      color: #333;
      
      &.address {
        font-family: monospace;
        font-size: 14px;
        color: #667eea;
      }
      
      &.balance {
        font-size: 20px;
        font-weight: 600;
        color: #67C23A;
      }
    }
    
    .el-button {
      margin-left: 12px;
    }
  }
}

.orders-card {
  margin-bottom: 24px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .price {
    color: #667eea;
    font-weight: 700;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  :deep(.el-table__row) {
    transition: all 0.2s ease;
    
    &:hover {
      background: linear-gradient(135deg, #667eea08, #764ba208) !important;
      transform: scale(1.005);
    }
  }
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
  
  &::before {
    content: '';
    width: 4px;
    height: 18px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 2px;
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}
</style>
