import request from '@/utils/request'

// 用户相关API
export const userApi = {
  // 注册
  register(data) {
    return request.post('/api/user/register', data)
  },
  
  // 登录
  login(data) {
    return request.post('/api/user/login', data)
  },
  
  // 获取用户信息
  getUserInfo() {
    return request.get('/api/user/info')
  },
  
  // 更新钱包地址
  updateWallet(walletAddress) {
    return request.put('/api/user/wallet', { walletAddress })
  }
}

// 图书相关API
export const bookApi = {
  // 获取图书列表
  getBookList(params) {
    return request.get('/api/book/list', { params })
  },
  
  // 获取图书详情
  getBookById(id) {
    return request.get(`/api/book/${id}`)
  },
  
  // 发布图书
  createBook(data) {
    return request.post('/api/book/create', data)
  },
  
  // 更新图书
  updateBook(id, data) {
    return request.put(`/api/book/${id}`, data)
  },
  
  // 下架图书
  deleteBook(id) {
    return request.delete(`/api/book/${id}`)
  },
  
  // 获取我的在售图书
  getMyBooks() {
    return request.get('/api/book/my-books')
  }
}

// 订单相关API
export const orderApi = {
  // 创建订单
  createOrder(data) {
    return request.post('/api/order/create', data)
  },
  
  // 获取我的购买订单
  getMyPurchases() {
    return request.get('/api/order/my-purchases')
  },
  
  // 获取我的销售订单
  getMySales() {
    return request.get('/api/order/my-sales')
  },
  
  // 获取订单详情
  getOrderByNo(orderNo) {
    return request.get(`/api/order/${orderNo}`)
  },
  
  // 获取已有图书
  getOwnedBooks() {
    return request.get('/api/order/owned-books')
  }
}
