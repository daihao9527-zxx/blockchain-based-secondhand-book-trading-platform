import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store'

const routes = [
  {
    path: '/',
    redirect: '/books'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/books',
    name: 'BookList',
    component: () => import('@/views/BookList.vue'),
    meta: { requiresAuth: true, title: '买书' }
  },
  {
    path: '/sell',
    name: 'SellBook',
    component: () => import('@/views/SellBook.vue'),
    meta: { requiresAuth: true, title: '卖书' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true, title: '我的' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 二手图书交易平台` : '二手图书交易平台'
  
  const token = localStorage.getItem('token')
  const userStore = useUserStore()
  
  // 如果是从登录页跳转到其他页面，清除钱包信息强制重新连接
  if (from.path === '/login' && to.meta.requiresAuth && token) {
    userStore.setWalletAddress('')
    userStore.setBalance('0')
  }
  
  // 需要认证的页面
  if (to.meta.requiresAuth && !token) {
    ElMessage.warning('请先登录')
    next('/login')
  } 
  // 已登录用户访问登录/注册页，重定向到首页
  else if ((to.path === '/login' || to.path === '/register') && token) {
    next('/books')
  } 
  else {
    next()
  }
})

export default router
