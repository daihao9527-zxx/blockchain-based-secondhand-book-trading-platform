<template>
  <div class="book-list-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-left">
        <el-icon :size="32" color="#667eea" class="logo-icon">
          <Reading />
        </el-icon>
        <h2 class="page-title">📚 图书市场</h2>
      </div>
      <div class="header-right">
        <span class="username-tag">
          <el-icon><User /></el-icon>
          {{ userStore.userInfo?.username }}
        </span>
        <el-button type="primary" @click="$router.push('/sell')" class="action-btn">
          <el-icon><Sell /></el-icon>
          卖书
        </el-button>
        <el-button @click="$router.push('/profile')" class="action-btn">
          <el-icon><UserFilled /></el-icon>
          我的
        </el-button>
        <el-button @click="handleLogout" class="logout-btn">
          <el-icon><SwitchButton /></el-icon>
          退出
        </el-button>
      </div>
    </div>
    
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索图书名称"
        size="large"
        clearable
        @clear="fetchBooks"
        @keyup.enter="fetchBooks"
      >
        <template #append>
          <el-button icon="Search" @click="fetchBooks">搜索</el-button>
        </template>
      </el-input>
    </div>
    
    <!-- 图书列表 -->
    <el-card class="book-card">
      <el-table
        :data="bookList"
        v-loading="loading"
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa', color: '#333' }"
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
        <el-table-column prop="sellerName" label="卖家" width="150" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              :disabled="row.stock <= 0"
              @click="handleBuy(row)"
            >
              {{ row.stock > 0 ? '购买' : '已售罄' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchBooks"
          @current-change="fetchBooks"
          background
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookApi, orderApi } from '@/api'
import { purchaseBook } from '@/utils/web3'
import { useUserStore } from '@/store'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const bookList = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 获取图书列表
const fetchBooks = async () => {
  loading.value = true
  
  try {
    const res = await bookApi.getBookList({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value
    })
    
    bookList.value = res.data.list
    total.value = res.data.total
  } catch (error) {
    console.error('获取图书列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 购买图书
const handleBuy = async (book) => {
  try {
    // 第一步：输入购买数量
    const { value: quantity } = await ElMessageBox.prompt(
      `《${book.title}》<br/>单价：${book.price} ETH<br/>库存：${book.stock} 本<br/>卖家：${book.sellerName}<br/><br/>请输入购买数量：`,
      '购买图书',
      {
        confirmButtonText: '确认购买',
        cancelButtonText: '取消',
        inputPattern: /^[1-9]\d*$/,
        inputErrorMessage: '请输入有效的数量（正整数）',
        inputValue: '1',
        dangerouslyUseHTMLString: true
      }
    )
    
    const buyQuantity = parseInt(quantity)
    
    // 验证购买数量
    if (buyQuantity <= 0) {
      ElMessage.error('购买数量必须大于0')
      return
    }
    
    if (buyQuantity > book.stock) {
      ElMessage.error(`库存不足，当前库存：${book.stock} 本`)
      return
    }
    
    // 计算总价
    const totalPrice = (parseFloat(book.price) * buyQuantity).toFixed(6)
    
    // 第二步：确认购买
    await ElMessageBox.confirm(
      `确认购买以下商品？<br/><br/>` +
      `图书：《${book.title}》<br/>` +
      `数量：${buyQuantity} 本<br/>` +
      `单价：${book.price} ETH<br/>` +
      `<strong>总价：${totalPrice} ETH</strong><br/>` +
      `卖家：${book.sellerName}`,
      '确认购买',
      {
        confirmButtonText: '确认支付',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: true
      }
    )
    
    loading.value = true
    
    // 1. 调用智能合约转账（使用总价）
    ElMessage.info('正在连接MetaMask...')
    const result = await purchaseBook(book.sellerAddress, totalPrice)
    
    // 2. 调用后端API创建订单（传递数量）
    await orderApi.createOrder({
      bookId: book.id,
      quantity: buyQuantity,
      txHash: result.txHash
    })
    
    // 3. 提示成功并刷新列表
    ElMessage.success(`购买成功！共购买 ${buyQuantity} 本`)
    fetchBooks()
    
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('购买失败: ' + (error.message || '未知错误'))
    }
  } finally {
    loading.value = false
  }
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确认退出登录？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  }).catch(() => {})
}

onMounted(() => {
  fetchBooks()
})
</script>

<style scoped lang="scss">
.book-list-container {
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
    animation: rotate 4s linear infinite;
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
  align-items: center;
  gap: 12px;
  
  .action-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
    }
  }
  
  .logout-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(245, 108, 108, 0.3);
    }
  }
}

.username-tag {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea15, #764ba215);
  border-radius: 20px;
  color: #667eea;
  font-weight: 600;
  font-size: 14px;
  margin-right: 8px;
  transition: all 0.3s ease;
  
  &:hover {
    background: linear-gradient(135deg, #667eea25, #764ba225);
    transform: scale(1.05);
  }
}

.search-bar {
  margin-bottom: 24px;
  max-width: 600px;
  
  .el-input {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    border-radius: 12px;
    overflow: hidden;
    transition: all 0.3s ease;
    
    &:hover {
      box-shadow: 0 4px 16px rgba(102, 126, 234, 0.2);
    }
  }
}

.book-card {
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  
  .price {
    color: #667eea;
    font-weight: 700;
    font-size: 16px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  :deep(.el-table) {
    transition: all 0.3s ease;
  }
  
  :deep(.el-table__row) {
    transition: all 0.2s ease;
    
    &:hover {
      background: linear-gradient(135deg, #667eea08, #764ba208) !important;
      transform: scale(1.005);
    }
  }
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: center;
  
  :deep(.el-pagination) {
    .btn-prev,
    .btn-next,
    .el-pager li {
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-2px);
      }
    }
    
    .el-pager li.is-active {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
