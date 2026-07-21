# short-link-service

基于 Spring Boot + MyBatis + MySQL + Redis 的短链接服务，支持短链创建、访问跳转、过期控制、点击统计与访问日志记录，并提供基础用户注册登录能力。

## 功能特性

- 短链创建：将长链接转换为短码链接
- 短链跳转：通过 `/{code}` 自动重定向到原始链接
- 过期控制：支持为短链设置过期时间
- 点击统计：自动累计短链访问次数
- 访问日志：记录访问 IP、User-Agent、Referer
- 缓存加速：Redis 缓存短链映射，降低数据库压力
- 用户模块：支持基础注册与登录接口
- Web 管理页：支持创建、复制、访问和查看短链，适配桌面端与移动端

## 技术栈

- Java 8
- Spring Boot 2.7.18
- MyBatis
- MySQL 8
- Redis
- Maven

## 项目结构

```text
src/main/java/com/example/shortlink
├── controller   # 接口层
├── service      # 业务层
├── mapper       # MyBatis 数据访问层
├── entity       # 实体类
├── dto          # 请求/响应 DTO
├── config       # 配置类（如 Redis）
└── utils        # 工具类（短码生成等）
src/main/resources/static  # 原生 HTML/CSS/JavaScript 管理页
database/schema.sql        # MySQL 初始化脚本
```

## 快速开始

### 1. 环境准备

- JDK 8+
- Maven 3.6+
- MySQL 8+
- Redis 6+

### 2. 配置数据库和 Redis

先执行数据库初始化脚本：

```bash
mysql -u root -p < database/schema.sql
```

通过环境变量提供数据库账号和密码：

```properties
DB_USERNAME=root
DB_PASSWORD=your_password
```

本地开发也可以在项目根目录创建不会被 Git 提交的 `application-local.properties`：

```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

Redis 默认连接本机 `6379` 端口，也可以修改 `src/main/resources/application.properties`：

```properties

spring.redis.host=localhost
spring.redis.port=6379
spring.redis.password=
```

### 3. 启动项目

```bash
mvn clean spring-boot:run
```

默认启动端口：`8080`

浏览器访问：`http://localhost:8080`

### 4. 健康检查

```http
GET /test
```

返回示例：

```text
短链服务运行成功！
```

## 核心接口

### 1) 创建短链

```http
POST /api/short-link
Content-Type: application/json
```

请求示例：

```json
{
  "originalUrl": "https://www.baidu.com",
  "title": "百度",
  "expireTime": "2026-12-31T23:59:59"
}
```

### 2) 访问短链并跳转

```http
GET /{code}
```

### 3) 获取用户短链列表

```http
GET /api/short-links
```

### 4) 用户注册

```http
POST /api/user/register
Content-Type: application/json
```

请求示例：

```json
{
  "username": "test",
  "password": "123456",
  "email": "test@example.com"
}
```

### 5) 用户登录

```http
POST /api/user/login
Content-Type: application/json
```

请求示例：

```json
{
  "username": "test",
  "password": "123456"
}
```

## 当前说明

- 当前短链接口中的用户 ID 为临时写死，后续可接入完整鉴权（JWT / Session）
- 当前密码为明文校验，仅用于学习与开发，生产环境请务必加密存储（如 BCrypt）

## License

仅供学习与交流使用。
