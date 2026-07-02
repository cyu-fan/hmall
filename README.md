基于 Spring Cloud 的微服务电商平台后端系统。

## 技术栈

| 分类 | 技术 | 版本 |
| :--- | :--- | :--- |
| 语言 | Java | 17 |
| 框架 | Spring Boot | 3.2.x |
| 框架 | Spring Cloud | 2023.x |
| 框架 | Spring Cloud Alibaba | 2022.x |
| ORM | MyBatis Plus | 3.5.x |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis | 7.0+ |
| 消息队列 | RabbitMQ | 3.12+ |
| 服务注册 | Nacos | 2.2.x |
| 容器化 | Docker | 24.0+ |

## 项目结构

## 核心功能

### 1. 用户服务 (user-service)
- 用户注册、登录
- 用户信息管理
- JWT认证

### 2. 商品服务 (item-service)
- 商品管理（CRUD）
- 商品搜索
- 商品库存管理

### 3. 购物车服务 (cart-service)
- 购物车增删改查
- 购物车合并
- 库存检查

### 4. 交易服务 (trade-service)
- 订单创建
- 订单管理
- 订单状态流转

### 5. 支付服务 (pay-service)
- 支付申请
- 支付回调处理
- 支付状态查询

### 6. 网关服务 (hm-gateway)
- 请求路由转发
- 统一认证拦截
- JWT令牌校验
- 动态路由配置

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.0+
- RabbitMQ 3.12+
- Nacos 2.2+

### 启动步骤

1. **启动依赖服务**
```bash
# 启动Nacos
cd nacos/bin
./startup.sh -m standalone

# 启动Redis
redis-server

# 启动RabbitMQ
rabbitmq-server
```

2. **配置数据库**
- 创建数据库：`hm-item`, `hm-cart`, `hm-user`, `hm-trade`, `hm-pay`
- 执行SQL初始化脚本（如有）

3. **启动微服务**
```bash
# 启动网关服务
cd hm-gateway
mvn spring-boot:run

# 启动商品服务
cd item-service
mvn spring-boot:run

# 启动其他服务...
```

### Docker部署

```bash
# 构建镜像
cd hm-service
docker build -t hm-service:1.0.0 .

# 运行容器
docker run -d -p 8080:8080 --name hm-service hm-service:1.0.0
```

## 配置说明

### Nacos配置中心
- 共享配置：`shared-jdbc.yaml`, `shared-log.yaml`, `shared-swagger.yaml`, `shared-seata.yaml`
- 网关路由配置：`gateway-route.json`

### 数据库配置
```yaml
hm:
  db:
    host: 192.168.150.101
    port: 3306
    database: hm-item
    un: root
    pw: 123
```

### JWT配置
```yaml
hm:
  jwt:
    location: classpath:hmall.jks
    alias: hmall
    password: hmall123
    tokenTTL: 30m
```

## API文档

启动服务后访问：`http://localhost:8080/doc.html`

## 项目特点

1. **微服务架构**：基于Spring Cloud实现服务拆分
2. **服务治理**：使用Nacos实现服务注册与配置管理
3. **统一认证**：基于JWT的分布式认证方案
4. **消息驱动**：使用RabbitMQ实现异步通信
5. **动态路由**：支持Nacos配置中心动态更新路由
6. **Docker支持**：提供Dockerfile便于容器化部署

## 开发规范

- 代码风格：遵循阿里巴巴Java开发规范
- 接口规范：RESTful风格
- 异常处理：统一异常处理框架
- 日志规范：使用SLF4J+Logback

## 许可证

MIT License
