# 二手图书交易平台 - 前端

## 项目说明

这是二手图书交易平台的前端项目，使用Vue 3 + Vite + Element Plus + Ethers.js构建。

## 技术栈

- **Vue 3** - 渐进式JavaScript框架
- **Vite** - 下一代前端构建工具
- **Vue Router** - 官方路由管理器
- **Pinia** - 状态管理
- **Element Plus** - UI组件库
- **Axios** - HTTP客户端
- **Ethers.js v6** - 以太坊JavaScript库
- **SCSS** - CSS预处理器

## 功能特性

### 页面

1. **登录页面** (`/login`)
   - 用户名/密码登录
   - 表单验证
   - 自动跳转

2. **注册页面** (`/register`)
   - 用户注册
   - 邮箱验证
   - 密码确认

3. **买书页面** (`/books`)
   - 图书列表展示
   - 搜索功能
   - 分页
   - MetaMask购买
   - **支持多数量购买**（一次购买多本）

4. **卖书页面** (`/sell`)
   - 发布图书
   - 我的在售图书
   - 下架功能

5. **我的页面** (`/profile`)
   - 用户信息
   - 钱包连接
   - 余额查询
   - **已有图书**（admin显示库存，普通用户显示购买量）
   - 购买/销售订单
   - 我的在售图书
   - **admin专用**：数据重置功能

### 核心功能

#### 基础功能
- ✅ JWT认证
- ✅ 路由守卫
- ✅ MetaMask集成
- ✅ 智能合约调用
- ✅ 响应式设计
- ✅ 错误处理
- ✅ Loading状态

#### 高级功能
- ✅ **多数量购买**：支持一次购买多本同一图书
- ✅ **已有图书统计**：智能区分admin和普通用户
- ✅ **账户切换钱包重连**：切换账户时自动清除钱包信息
- ✅ **admin数据重置**：仅admin用户可重置系统数据

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 配置环境变量

```bash
cp .env.example .env
# 编辑.env文件，配置后端API地址
```

### 3. 启动开发服务器

```bash
npm run dev
```

项目将运行在 `http://localhost:5173`

### 4. 构建生产版本

```bash
npm run build
```

### 5. 预览生产版本

```bash
npm run preview
```

## 项目结构

```
frontend/
├── public/                 # 静态资源
├── src/
│   ├── api/               # API接口
│   │   └── index.js
│   ├── assets/            # 资源文件
│   ├── components/        # 公共组件
│   ├── config/            # 配置文件
│   │   └── contract.json  # 智能合约配置
│   ├── router/            # 路由配置
│   │   └── index.js
│   ├── store/             # 状态管理
│   │   └── index.js
│   ├── utils/             # 工具函数
│   │   ├── request.js     # Axios封装
│   │   └── web3.js        # Web3工具
│   ├── views/             # 页面组件
│   │   ├── Login.vue
│   │   ├── Register.vue
│   │   ├── BookList.vue
│   │   ├── SellBook.vue
│   │   └── Profile.vue
│   ├── App.vue            # 根组件
│   └── main.js            # 入口文件
├── index.html             # HTML模板
├── vite.config.js         # Vite配置
├── package.json           # 依赖配置
└── README.md              # 本文件
```

## 配置说明

### 环境变量

在 `.env` 文件中配置：

```
VITE_API_BASE_URL=http://localhost:8080
```

### 智能合约配置

在 `src/config/contract.json` 中配置合约地址和ABI（部署智能合约后自动生成）：

```json
{
  "address": "0x...",
  "abi": [...]
}
```

## MetaMask配置

### 本地测试网

- **网络名称**: Localhost 8545
- **RPC URL**: http://127.0.0.1:8545
- **链ID**: 31337
- **货币符号**: ETH

### Sepolia测试网

- **网络名称**: Sepolia
- **RPC URL**: https://sepolia.infura.io/v3/YOUR_KEY
- **链ID**: 11155111
- **货币符号**: ETH

## 使用流程

### 1. 注册/登录

1. 访问注册页面创建账户
2. 使用用户名和密码登录

### 2. 连接钱包

1. 进入"我的"页面
2. 点击"连接钱包"按钮
3. 在MetaMask中确认连接

### 3. 购买图书

1. 进入“买书”页面
2. 浏览图书列表
3. 点击“购买”按钮
4. **输入购买数量**（默认1本，可一次购买多本）
5. 在MetaMask中确认交易
6. 等待交易确认

### 4. 出售图书

1. 进入"卖书"页面
2. 填写图书信息
3. 连接钱包获取地址
4. 点击"发布图书"

### 5. 查看已有图书和订单

1. 进入“我的”页面
2. **查看已有图书**：
   - admin用户：显示所有在售图书及库存
   - 普通用户：显示购买的图书及拥有数量
3. 查看购买订单和销售订单
4. 查看我的在售图书（可下架）

### 6. admin重置数据（仅admin）

1. 使用admin账户登录（admin / 123456）
2. 进入“我的”页面
3. 滚动到底部“管理员操作”卡片
4. 点击“重置所有数据”按钮
5. 确认操作

## API接口

### 用户接口

- `POST /api/user/register` - 注册
- `POST /api/user/login` - 登录
- `GET /api/user/info` - 获取用户信息
- `PUT /api/user/wallet` - 更新钱包地址

### 图书接口

- `GET /api/book/list` - 获取图书列表
- `GET /api/book/:id` - 获取图书详情
- `POST /api/book/create` - 发布图书
- `PUT /api/book/:id` - 更新图书
- `DELETE /api/book/:id` - 下架图书
- `GET /api/book/my-books` - 获取我的图书

### 订单接口

- `POST /api/order/create` - 创建订单（支持quantity字段）
- `GET /api/order/my-purchases` - 我的购买订单
- `GET /api/order/my-sales` - 我的销售订单
- `GET /api/order/:orderNo` - 订单详情
- `GET /api/order/owned-books` - 获取已有图书

### 管理员接口

- `POST /api/admin/reset-data` - 重置数据（仅admin可用）

## 常见问题

### 1. MetaMask未安装

确保已安装MetaMask浏览器插件：https://metamask.io/download/

### 2. 网络连接失败

检查后端服务是否启动：`http://localhost:8080`

### 3. 交易失败

- 检查账户余额是否充足
- 确认MetaMask连接的网络正确
- 检查库存是否足够（多数量购买时）
- 查看浏览器控制台错误信息

### 4. 合约配置错误

确保智能合约已部署，并且 `contract.json` 配置正确

## 重要特性

### 1. 多数量购买
- 购买时可输入数量（默认1）
- 自动计算总价
- 检查库存是否足够
- 支持一次购买多本同一图书

### 2. 已有图书功能
- **admin用户**：显示作为卖家上架的所有在售图书（库存管理）
- **普通用户**：显示购买的图书及累计数量
- 按图书分组统计
- 实时显示拥有数量

### 3. admin管理功能
- 数据重置：仅admin可用
- 保留admin账户和20本初始图书
- 删除所有订单和非admin用户
- 恢复初始图书库存

### 4. 账户切换
- 登录时自动清除之前的钱包信息
- 需要重新连接MetaMask
- 确保每个账户使用独立的钱包

## 开发建议

1. 使用Vue DevTools调试
2. 查看浏览器控制台日志
3. 使用MetaMask测试网
4. 先在本地测试再部署
5. admin账户：admin / 123456
6. 测试多数量购买功能
7. 验证账户切换后钱包重连

## 浏览器支持

- Chrome (推荐)
- Firefox
- Edge
- Safari (需要安装MetaMask)

## License

MIT
