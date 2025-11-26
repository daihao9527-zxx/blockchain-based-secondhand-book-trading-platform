# 二手图书交易平台 - 后端

## 项目说明

这是二手图书交易平台的后端服务，使用Spring Boot + SQLite + JWT实现。

## 技术栈

- Spring Boot 2.7.14
- Spring Data JPA
- Spring Security + JWT
- SQLite数据库
- Lombok
- Maven

## 快速开始

### 1. 环境要求

- JDK 11 或更高版本
- Maven 3.6 或更高版本

### 2. 编译项目

```bash
mvn clean install
```

### 3. 运行项目

```bash
mvn spring-boot:run
```

或者：

```bash
java -jar target/bookstore-backend-1.0.0.jar
```

项目将运行在 `http://localhost:8080`

## 数据库

项目使用SQLite数据库，数据库文件 `bookstore.db` 会自动创建在项目根目录。

### 初始数据

系统启动时会通过 `DatabaseInitializer.java` 自动初始化：
- **管理员账户**: 
  - 用户名: `admin`
  - 密码: `123456`
  - 钱包地址: `0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266` (Hardhat测试网络第一个账户)
- **20种图书**，每种30本库存
  - 10种计算机类图书
  - 10种大学学习类图书

## API接口

### 用户模块 (/api/user)

- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/info` - 获取用户信息（需要认证）
- `PUT /api/user/wallet` - 更新钱包地址（需要认证）

### 图书模块 (/api/book)

- `GET /api/book/list` - 获取图书列表（需要认证）
- `GET /api/book/{id}` - 获取图书详情（需要认证）
- `POST /api/book/create` - 发布图书（需要认证）
- `PUT /api/book/{id}` - 更新图书（需要认证）
- `DELETE /api/book/{id}` - 下架图书（需要认证）
- `GET /api/book/my-books` - 获取我的在售图书（需要认证）

### 订单模块 (/api/order)

- `POST /api/order/create` - 创建订单（需要认证，支持多数量购买）
- `GET /api/order/my-purchases` - 获取我的购买订单（需要认证）
- `GET /api/order/my-sales` - 获取我的销售订单（需要认证）
- `GET /api/order/{orderNo}` - 获取订单详情（需要认证）
- `GET /api/order/owned-books` - 获取已有图书（需要认证）
  - admin用户：返回作为卖家上架的所有在售图书及库存
  - 普通用户：返回购买的图书及拥有数量

### 管理员模块 (/api/admin)

- `POST /api/admin/reset-data` - 重置数据（仅admin用户可用）
  - 删除所有订单
  - 删除所有非admin用户
  - 删除非admin上架的图书
  - 恢复20本初始图书库存为30

## 测试接口

### 使用curl测试

```bash
# 注册用户
curl -X POST http://localhost:8080/api/user/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@example.com","password":"123456"}'

# 登录
curl -X POST http://localhost:8080/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'

# 获取图书列表（需要替换YOUR_TOKEN）
curl -X GET "http://localhost:8080/api/book/list?page=1&size=10" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 项目结构

```
backend/
├── src/main/java/com/bookstore/
│   ├── BookStoreApplication.java   # 启动类
│   ├── config/                     # 配置类
│   │   ├── SecurityConfig.java     # Spring Security配置
│   │   ├── CorsConfig.java         # CORS跨域配置
│   │   └── DatabaseInitializer.java # 数据库初始化（替代data.sql）
│   ├── controller/                 # 控制器层
│   │   ├── UserController.java     # 用户相关接口
│   │   ├── BookController.java     # 图书相关接口
│   │   ├── OrderController.java    # 订单相关接口
│   │   └── AdminController.java    # 管理员相关接口（重置数据）
│   ├── service/                    # 服务层
│   │   ├── UserService.java        # 用户业务逻辑
│   │   ├── BookService.java        # 图书业务逻辑
│   │   └── OrderService.java       # 订单业务逻辑
│   ├── repository/                 # 数据访问层
│   │   ├── UserRepository.java
│   │   ├── BookRepository.java
│   │   └── OrderRepository.java
│   ├── entity/                     # 实体类
│   │   ├── User.java               # 用户实体
│   │   ├── Book.java               # 图书实体
│   │   └── Order.java              # 订单实体（含quantity字段）
│   ├── dto/                        # 数据传输对象
│   │   ├── ApiResponse.java        # 统一响应格式
│   │   ├── LoginRequest.java       # 登录请求
│   │   ├── LoginResponse.java      # 登录响应
│   │   ├── RegisterRequest.java    # 注册请求
│   │   ├── BookRequest.java        # 图书请求
│   │   ├── OrderRequest.java       # 订单请求（含quantity字段）
│   │   ├── OwnedBookDTO.java       # 已有图书数据传输对象
│   │   └── WalletRequest.java      # 钱包请求
│   ├── security/                   # 安全相关
│   │   ├── JwtTokenProvider.java   # JWT生成与验证
│   │   ├── JwtAuthenticationFilter.java # JWT过滤器
│   │   └── CustomUserDetailsService.java # 用户详情服务
│   ├── exception/                  # 异常处理
│   │   ├── BusinessException.java  # 业务异常
│   │   └── GlobalExceptionHandler.java # 全局异常处理
│   └── util/                       # 工具类
│       ├── DataResetUtil.java      # 数据重置工具
│       └── PasswordGenerator.java  # 密码生成器
├── src/main/resources/
│   ├── application.yml             # 配置文件
│   ├── data.sql                    # 初始化数据脚本（已禁用）
│   └── reset-data.sql              # 数据重置脚本
└── pom.xml                         # Maven配置
```

## 配置说明

### application.yml

```yaml
spring:
  datasource:
    url: jdbc:sqlite:bookstore.db
    driver-class-name: org.sqlite.JDBC
  jpa:
    hibernate:
      ddl-auto: update              # 自动更新表结构
    show-sql: true                  # 显示SQL语句
  sql:
    init:
      mode: never                   # 禁用data.sql，使用DatabaseInitializer

server:
  port: 8080

jwt:
  secret: bookstore-secret-key-change-in-production-2024
  expiration: 86400000              # 24小时（毫秒）
```

### 安全配置

- 使用BCrypt加密用户密码
- 使用JWT进行用户认证
- Token有效期：24小时
- 支持CORS跨域请求

## 重要特性

### 1. 数据初始化方式
- 使用 `DatabaseInitializer.java` 而非 `data.sql`
- 确保正确的密码哈希（BCrypt）
- 保证admin钱包地址与Hardhat测试网络一致

### 2. 多数量购买
- 订单支持 `quantity` 字段
- 一次可购买多本同一图书
- 自动扣减相应库存

### 3. 已有图书功能
- **admin用户**：显示作为卖家上架的所有在售图书（库存管理）
- **普通用户**：显示购买的图书及累计数量

### 4. 数据重置功能
- admin可通过API重置所有数据
- 保留admin账户和20本初始图书
- 删除所有订单和非admin用户

## 注意事项

1. 首次运行会自动创建数据库表和初始化数据
2. JWT密钥在生产环境中需要修改为更安全的值
3. 管理员账户密码建议在生产环境中修改
4. 数据库文件包含所有数据，注意备份
5. `data.sql` 已禁用，所有初始化由 `DatabaseInitializer` 完成

## 开发建议

1. 使用Postman或类似工具测试API
2. 查看日志了解系统运行状态
3. 修改配置文件中的CORS设置以匹配前端地址
4. 生产环境建议使用MySQL或PostgreSQL替代SQLite
