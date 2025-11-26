<template>
  <div class="sell-book-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-left">
        <el-icon :size="32" color="#667eea" class="logo-icon">
          <Box />
        </el-icon>
        <h2 class="page-title">📚 我的书店</h2>
      </div>
      <div class="header-right">
        <el-button @click="$router.push('/books')" class="nav-btn">
          <el-icon><ShoppingCart /></el-icon>
          买书
        </el-button>
        <el-button @click="$router.push('/profile')" class="nav-btn">
          <el-icon><UserFilled /></el-icon>
          我的
        </el-button>
      </div>
    </div>
    
    <!-- 发布图书表单 -->
    <el-card class="form-card">
      <template #header>
        <span class="card-title">发布图书</span>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" placeholder="请输入书名" />
        </el-form-item>
        
        <el-form-item label="价格 (ETH)" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0.001"
            :max="10"
            :step="0.001"
            :precision="3"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="1"
            :max="1000"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入图书描述"
          />
        </el-form-item>
        
        <el-form-item label="卖家地址" prop="sellerAddress">
          <el-input
            v-model="form.sellerAddress"
            placeholder="请连接MetaMask获取地址"
            readonly
          >
            <template #append>
              <el-button @click="connectWallet" :loading="connectingWallet">
                {{ form.sellerAddress ? '已连接' : '连接钱包' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            :loading="publishing"
            @click="handlePublish"
          >
            发布图书
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 我的在售图书 -->
    <el-card class="my-books-card">
      <template #header>
        <span class="card-title">我的在售图书</span>
      </template>
      
      <el-table
        :data="myBooks"
        v-loading="loading"
        style="width: 100%"
      >
        <el-table-column prop="title" label="书名" min-width="200" />
        <el-table-column prop="price" label="价格 (ETH)" width="120">
          <template #default="{ row }">
            <span class="price">{{ row.price }} ETH</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" align="center" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button
              type="warning"
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleRemove(row)"
              style="margin-left: 8px"
            >
              下架
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 编辑图书对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑图书"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="书名">
          <el-input v-model="editForm.title" disabled />
        </el-form-item>
        
        <el-form-item label="价格 (ETH)" prop="price">
          <el-input-number
            v-model="editForm.price"
            :min="0.001"
            :max="10"
            :step="0.001"
            :precision="3"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="editForm.stock"
            :min="0"
            :max="1000"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入图书描述"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="updating" @click="handleUpdate">
          确认修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookApi } from '@/api'
import { getCurrentAccount } from '@/utils/web3'

const formRef = ref(null)
const publishing = ref(false)
const loading = ref(false)
const connectingWallet = ref(false)
const myBooks = ref([])

// 编辑相关
const editDialogVisible = ref(false)
const editFormRef = ref(null)
const updating = ref(false)
const editForm = ref({
  id: null,
  title: '',
  price: 0.01,
  stock: 1,
  description: '',
  sellerAddress: ''
})

const editRules = {
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    { type: 'number', min: 0.001, message: '价格必须大于0', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' },
    { type: 'number', min: 0, message: '库存不能为负数', trigger: 'blur' }
  ]
}

const form = reactive({
  title: '',
  price: 0.01,
  stock: 1,
  description: '',
  sellerAddress: ''
})

const rules = {
  title: [
    { required: true, message: '请输入书名', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' }
  ],
  sellerAddress: [
    { required: true, message: '请连接钱包获取地址', trigger: 'blur' }
  ]
}

// 连接钱包
const connectWallet = async () => {
  connectingWallet.value = true
  
  try {
    const address = await getCurrentAccount()
    if (address) {
      form.sellerAddress = address
      ElMessage.success('钱包连接成功')
    }
  } catch (error) {
    console.error('连接钱包失败:', error)
  } finally {
    connectingWallet.value = false
  }
}

// 发布图书
const handlePublish = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    publishing.value = true
    
    try {
      await bookApi.createBook(form)
      
      ElMessage.success('发布成功')
      resetForm()
      fetchMyBooks()
    } catch (error) {
      console.error('发布失败:', error)
    } finally {
      publishing.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  form.title = ''
  form.price = 0.01
  form.stock = 1
  form.description = ''
}

// 编辑图书
const handleEdit = (book) => {
  editForm.value = {
    id: book.id,
    title: book.title,
    price: parseFloat(book.price),
    stock: book.stock,
    description: book.description || '',
    sellerAddress: book.sellerAddress || form.sellerAddress
  }
  editDialogVisible.value = true
}

// 更新图书
const handleUpdate = async () => {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      await ElMessageBox.confirm(
        `确认修改《${editForm.value.title}》的价格和库存？`,
        '确认修改',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
      
      updating.value = true
      
      await bookApi.updateBook(editForm.value.id, {
        title: editForm.value.title,
        price: editForm.value.price,
        stock: editForm.value.stock,
        description: editForm.value.description,
        sellerAddress: editForm.value.sellerAddress
      })
      
      ElMessage.success('修改成功')
      editDialogVisible.value = false
      fetchMyBooks()
    } catch (error) {
      if (error !== 'cancel') {
        ElMessage.error('修改失败: ' + (error.message || '未知错误'))
      }
    } finally {
      updating.value = false
    }
  })
}

// 获取我的在售图书
const fetchMyBooks = async () => {
  loading.value = true
  
  try {
    const res = await bookApi.getMyBooks()
    myBooks.value = res.data
  } catch (error) {
    console.error('获取图书列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 下架图书
const handleRemove = async (book) => {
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
      console.error('下架失败:', error)
    }
  }
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  fetchMyBooks()
})
</script>

<style scoped lang="scss">
.sell-book-container {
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
    animation: shake 3s ease-in-out infinite;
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

.form-card {
  margin-bottom: 24px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 6px 24px rgba(102, 126, 234, 0.15);
  }
}

.my-books-card {
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  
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

@keyframes shake {
  0%, 100% {
    transform: rotate(0deg);
  }
  25% {
    transform: rotate(5deg);
  }
  75% {
    transform: rotate(-5deg);
  }
}
</style>
