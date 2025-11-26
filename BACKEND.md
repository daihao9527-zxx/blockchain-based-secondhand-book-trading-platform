# 后端开发详细文档

## ⚙️ 技术栈

- **核心框架**: Spring Boot 2.7.x / 3.x
- **数据库**: SQLite
- **ORM框架**: Spring Data JPA
- **安全框架**: Spring Security + JWT
- **构建工具**: Maven
- **Java版本**: JDK 11+

---

## 🗂️ 项目结构

```
backend/
├── src/main/java/com/bookstore/
│   ├── controller/      # 控制器层（用户、图书、订单）
│   ├── service/         # 服务层（业务逻辑）
│   ├── repository/      # 数据访问层
│   ├── entity/          # 实体类
│   ├── dto/             # 数据传输对象
│   ├── security/        # JWT认证配置
│   └── exception/       # 异常处理
├── src/main/resources/
│   ├── application.yml  # 配置文件
│   └── data.sql         # 初始化数据脚本
└── pom.xml
```

---

## 🗄️ 数据库设计

### 1. 用户表 (user)

```sql
CREATE TABLE user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,        -- BCrypt加密
    email VARCHAR(100) UNIQUE NOT NULL,
    wallet_address VARCHAR(42),            -- 以太坊地址
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 2. 图书表 (book)

```sql
CREATE TABLE book (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(200) NOT NULL,
    price DECIMAL(10, 6) NOT NULL,         -- ETH价格
    stock INTEGER NOT NULL DEFAULT 0,
    description TEXT,
    seller_id INTEGER NOT NULL,
    seller_address VARCHAR(42) NOT NULL,   -- 卖家钱包地址
    status VARCHAR(20) DEFAULT 'active',   -- active/sold_out/removed
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES user(id)
);
```

### 3. 订单表 (order_table)

```sql
CREATE TABLE order_table (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_no VARCHAR(50) UNIQUE NOT NULL,
    book_id INTEGER NOT NULL,
    buyer_id INTEGER NOT NULL,
    seller_id INTEGER NOT NULL,
    price DECIMAL(10, 6) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1,   -- 购买数量，支持多本购买
    tx_hash VARCHAR(66),                   -- 区块链交易哈希
    status VARCHAR(20) DEFAULT 'pending',  -- pending/completed/failed
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES book(id)
);
```

### 4. 初始化数据 (DatabaseInitializer.java)

系统启动时会通过 `DatabaseInitializer.java` 自动初始化：

#### 👤 管理员账户
- **用户名**: `admin`
- **密码**: `123456` (BCrypt加密)
- **邮箱**: `admin@bookstore.com`
- **钱包地址**: `0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266` (Hardhat测试网络第一个账户)

#### 📚 20种图书数据，每种30本库存

#### 📚 计算机类图书（10种）
- **深入理解计算机系统** - 0.01 ETH
- **算法导论** - 0.015 ETH
- **操作系统概念** - 0.012 ETH
- **计算机网络** - 0.01 ETH
- **数据库系统概念** - 0.011 ETH
- **离散数学及其应用** - 0.009 ETH
- **计算机组成与设计** - 0.013 ETH
- **计算机程序的构造和解释** - 0.014 ETH
- **密码学** - 0.01 ETH
- **代码大全** - 0.012 ETH

#### 🎓 中国大学学习类图书（10种）
- **高等数学（上册）** - 0.008 ETH
- **线性代数** - 0.007 ETH
- **概率论与数理统计** - 0.009 ETH
- **大学物理（力学篇）** - 0.01 ETH
- **大学英语综合教程1** - 0.006 ETH
- **马克思主义基本原理** - 0.005 ETH
- **中国近现代史纲要** - 0.005 ETH
- **毛泽东思想和中国特色社会主义理论** - 0.006 ETH
- **大学生心理健康教育** - 0.004 ETH
- **大学体育与健康** - 0.005 ETH

> 💡 **说明**：
> - 所有图书由系统管理员账户（admin）发布
> - seller_id = admin的ID，seller_address = admin的钱包地址
> - 数据初始化位置：`backend/src/main/java/com/bookstore/config/DatabaseInitializer.java`
> - `data.sql` 已禁用（application.yml中设置 mode: never）

---

## 📡 API接口设计

### 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 用户模块 (/api/user)

| 接口 | 方法 | 说明 | 是否需要认证 |
|------|------|------|------------|
| `/register` | POST | 用户注册 | 否 |
| `/login` | POST | 用户登录 | 否 |
| `/info` | GET | 获取用户信息 | 是 |
| `/wallet` | PUT | 更新钱包地址 | 是 |

**示例 - 用户注册**:
```
POST /api/user/register
{
  "username": "zhangsan",
  "email": "zhangsan@example.com",
  "password": "123456"
}
```

**示例 - 用户登录**:
```
POST /api/user/login
{
  "username": "zhangsan",
  "password": "123456"
}

Response:
{
  "code": 200,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": { "id": 1, "username": "zhangsan", "walletAddress": "0x..." }
  }
}
```

### 图书模块 (/api/book)

| 接口 | 方法 | 说明 | 是否需要认证 |
|------|------|------|------------|
| `/list` | GET | 获取图书列表（分页+搜索） | 是 |
| `/{id}` | GET | 获取图书详情 | 是 |
| `/create` | POST | 发布图书 | 是 |
| `/{id}` | PUT | 更新图书信息 | 是 |
| `/{id}` | DELETE | 下架图书 | 是 |
| `/my-books` | GET | 获取我的在售图书 | 是 |

**示例 - 获取图书列表**:
```
GET /api/book/list?page=1&size=10&keyword=算法

Response:
{
  "code": 200,
  "data": {
    "total": 100,
    "list": [
      {
        "id": 2,
        "title": "算法导论",
        "price": 0.015,
        "stock": 28,
        "sellerName": "admin",
        "sellerAddress": "0x..."
      }
    ]
  }
}
```

**示例 - 发布图书**:
```
POST /api/book/create
Authorization: Bearer {token}
{
  "title": "深入理解计算机系统",
  "price": 0.01,
  "stock": 5,
  "description": "CSAPP经典教材",
  "sellerAddress": "0x..."
}
```

### 订单模块 (/api/order)

| 接口 | 方法 | 说明 | 是否需要认证 |
|------|------|------|------------|
| `/create` | POST | 创建订单（支持多数量购买） | 是 |
| `/my-purchases` | GET | 获取我的购买订单 | 是 |
| `/my-sales` | GET | 获取我的销售订单 | 是 |
| `/{orderNo}` | GET | 获取订单详情 | 是 |
| `/owned-books` | GET | 获取已有图书 | 是 |

### 管理员模块 (/api/admin)

| 接口 | 方法 | 说明 | 是否需要认证 |
|------|------|------|------------|
| `/reset-data` | POST | 重置数据（仅admin可用） | 是 |

**示例 - 创建订单（支持多数量购买）**:
```
POST /api/order/create
Authorization: Bearer {token}
{
  "bookId": 2,
  "quantity": 3,  // 购买数量，默认1
  "txHash": "0x1234567890abcdef..."
}

Response:
{
  "code": 200,
  "message": "订单创建成功",
  "data": {
    "orderNo": "ORD20240101001",
    "bookTitle": "算法导论",
    "price": 0.015,
    "quantity": 3,
    "status": "completed"
  }
}
```

**示例 - 获取已有图书**:
```
GET /api/order/owned-books
Authorization: Bearer {token}

Response (普通用户):
{
  "code": 200,
  "data": [
    {
      "bookId": 2,
      "title": "算法导论",
      "description": "算法领域的圣经...",
      "price": 0.015,
      "sellerAddress": "0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266",
      "totalQuantity": 5  // 累计购买数量
    }
  ]
}

Response (admin用户):
{
  "code": 200,
  "data": [
    {
      "bookId": 1,
      "title": "深入理解计算机系统",
      "description": "经典计算机系统教材...",
      "price": 0.01,
      "sellerAddress": "0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266",
      "totalQuantity": 30  // 库存数量
    }
    // ... 其他20本初始图书
  ]
}
```

**示例 - 重置数据（仅admin）**:
```
POST /api/admin/reset-data
Authorization: Bearer {admin-token}

Response:
{
  "code": 200,
  "message": "数据重置成功"
}

功能：
1. 删除所有订单记录
2. 删除所有非admin用户
3. 删除新用户上架的图书
4. 重置20种初始图书库存为30
5. 重新上架被下架的初始图书
```

---

## 🔐 安全配置

### 1. JWT配置 (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:sqlite:bookstore.db
    driver-class-name: org.sqlite.JDBC
  jpa:
    hibernate:
      ddl-auto: update              # 自动更新表结构
    show-sql: true                  # 显示SQL语句
    properties:
      hibernate:
        dialect: org.sqlite.hibernate.dialect.SQLiteDialect
  sql:
    init:
      mode: never                   # 禁用data.sql

server:
  port: 8080

jwt:
  secret: bookstore-secret-key-change-in-production-2024
  expiration: 86400000              # 24小时（毫秒）
```

### 2. JWT Token生成与验证

```java
@Component
public class JwtTokenProvider {
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    
    // 生成Token
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        return Jwts.builder()
            .setSubject(username)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(SignatureAlgorithm.HS512, jwtSecret)
            .compact();
    }
    
    // 验证Token
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    // 从Token获取用户名
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
            .setSigningKey(jwtSecret)
            .parseClaimsJws(token)
            .getBody();
        return claims.getSubject();
    }
}
```

### 3. 密码加密

```java
@Service
public class UserService {
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    // 注册时加密密码
    public User register(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return userRepository.save(user);
    }
    
    // 登录时验证密码
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        String token = jwtTokenProvider.generateToken(user.getUsername());
        return new LoginResponse(token, user);
    }
}
```

### 4. CORS跨域配置

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

---

## 📦 Maven依赖 (pom.xml)

```xml
<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- Spring Boot Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <!-- SQLite JDBC -->
    <dependency>
        <groupId>org.xerial</groupId>
        <artifactId>sqlite-jdbc</artifactId>
        <version>3.42.0.0</version>
    </dependency>
    
    <!-- Hibernate SQLite Dialect -->
    <dependency>
        <groupId>org.hibernate.orm</groupId>
        <artifactId>hibernate-community-dialects</artifactId>
    </dependency>
    
    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt</artifactId>
        <version>0.9.1</version>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

---

## 🚀 启动项目

```bash
# 编译项目
mvn clean install

# 运行项目
mvn spring-boot:run

# 或打包后运行
mvn package
java -jar target/bookstore-0.0.1-SNAPSHOT.jar
```

项目将运行在 `http://localhost:8080`

---

## 🧪 测试接口

### 使用Postman或curl测试

```bash
# 注册用户
curl -X POST http://localhost:8080/api/user/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@example.com","password":"123456"}'

# 登录
curl -X POST http://localhost:8080/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'

# 获取图书列表（需要token）
curl -X GET "http://localhost:8080/api/book/list?page=1&size=10" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

## ✅ 功能清单

### 基础功能
- [x] 数据库表创建完成
- [x] 初始化数据（admin + 20种图书）
- [x] 用户注册/登录接口
- [x] JWT认证和密码加密
- [x] 图书CRUD接口
- [x] 订单管理接口
- [x] 全局异常处理
- [x] CORS跨域配置

### 高级功能
- [x] 多数量购买功能
- [x] 已有图书统计
- [x] 数据重置功能（admin）
- [x] 智能区分admin/普通用户

---

## 🔑 重要特性

### 1. 数据初始化方法
- ✅ 使用 `DatabaseInitializer.java` 而非 `data.sql`
- ✅ 确保bcrypt密码哈希正确
- ✅ admin钱包地址与Hardhat测试网络一致
- ✅ 20本初始图书的seller均为admin

### 2. 多数量购买
- ✅ 订单支持 `quantity` 字段
- ✅ 一次可购买多本同一图书
- ✅ 自动扣减相应数量库存
- ✅ 库存不足时抛出异常

### 3. 已有图书功能
- ✅ **admin用户**: 显示作为卖家上架的所有在售图书（库存管理）
- ✅ **普通用户**: 显示购买的图书及累计数量
- ✅ 智能区分用户类型
- ✅ 按图书分组统计

### 4. 数据重置功能
- ✅ admin可通过API重置数据
- ✅ 保留admin账户和20本初始图书
- ✅ 删除所有订单和非admin用户
- ✅ 恢复初始图书库存为30

## 📝 注意事项

1. **密码安全**: 使用BCrypt加密，不要明文存储
2. **Token管理**: JWT token有效期24小时，前端需要处理过期情况
3. **数据验证**: 所有输入参数需要验证（用户名长度、邮箱格式等）
4. **库存管理**: 购买时需要检查库存并减少库存数量
5. **订单状态**: 根据区块链交易结果更新订单状态
6. **接口权限**: 只有卖家可以修改/删除自己的图书
7. **SQLite配置**: 确保Hibernate方言配置正确
8. **初始化方式**: `data.sql` 已禁用，所有初始化由 `DatabaseInitializer` 完成
