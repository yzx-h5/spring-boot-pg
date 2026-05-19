# Spring Boot PG 微服务

这是一个基于 Gradle 多模块的 Spring Boot 微服务工程，包含 API Gateway、认证服务、用户服务、文件服务和共享基础模块。

## 当前模块

- `gateway-service`
  - Spring Cloud Gateway MVC 网关
  - 通过服务发现把请求路由到 `auth-service`、`user-service`、`file-service`
- `auth-service`
  - 认证服务
  - 现在承接 `/api/auth/**` 登录、注册、登出、token 校验
- `user-service`
  - 现阶段主服务
  - 保留了原项目的大部分功能，包括用户、Redis、PDF、健康检查
- `file-service`
  - 文件服务模块，提供服务信息接口和 PDF 上传解析接口
- `common-core`
  - 共享响应模型、请求 ID、请求日志等基础能力

## 目录结构

```text
spring-boot-pg/
  auth-service/
  common-core/
  file-service/
  gateway-service/
  user-service/
```

## 本地运行

### 1. 启动基础设施

```bash
docker-compose up -d nacos postgres redis
```

### 2. 启动 Nacos

默认读取：

- `NACOS_SERVER_ADDR=127.0.0.1:8848`
- `NACOS_DISCOVERY_GROUP=DEFAULT_GROUP`
- `NACOS_CONFIG_GROUP=DEFAULT_GROUP`

本地默认使用 `docker-compose.yml` 中的 `nacos/nacos-server:v3.0.3`。

配置模板已经放在：

- `infra/nacos/config`

可以直接发布：

```bash
chmod +x scripts/publish-nacos-config.sh
./scripts/publish-nacos-config.sh
```

默认会写入这些 Data ID：

- `gateway-service.yml`
- `auth-service.properties`
- `auth-service-dev.properties`
- `user-service.properties`
- `user-service-dev.properties`
- `file-service.properties`

### 3. 启动网关和各业务服务

先准备本地环境变量文件：

```bash
cp .env.example .env
# 按你的本地数据库、Redis 和 JWT 配置修改 .env
```

```bash
NACOS_SERVER_ADDR=127.0.0.1:8848 ./gradlew :gateway-service:bootRun

NACOS_SERVER_ADDR=127.0.0.1:8848 \
DB_USERNAME=your-db-user \
DB_PASSWORD=your-db-password \
REDIS_PASSWORD=your-redis-password \
./gradlew :auth-service:bootRun

NACOS_SERVER_ADDR=127.0.0.1:8848 ./gradlew :user-service:bootRun
NACOS_SERVER_ADDR=127.0.0.1:8848 ./gradlew :file-service:bootRun
```

也可以分别直接启动：

```bash
./gradlew :gateway-service:bootRun
./gradlew :auth-service:bootRun
./gradlew :user-service:bootRun
./gradlew :file-service:bootRun
```

默认端口：

- `gateway-service`: `8080`
- `user-service`: `8081`
- `auth-service`: `8082`
- `file-service`: `8083`

### 4. 通过网关访问接口

网关默认端口为 `8080`，推荐统一通过网关访问：

网关当前内置了统一鉴权过滤：

- 白名单：
  - `/api/auth/login`
  - `/api/auth/register`
  - `/api/gateway/info`
  - `/actuator/**`
  - `/api/uploadPdf`
- 其他网关路由默认要求 `Authorization` 头
- 鉴权失败返回统一 JSON，包含 `requestId`
- 网关响应头会回传 `X-Request-Id`
- 网关已启用基础限流：
  - 登录/注册默认 `10 req/min`
  - 其他请求默认 `120 req/min`
  - 返回 `429` 时会带 `X-RateLimit-Remaining` 和 `Retry-After`
- 网关已启用基础容错：
  - 对 `auth-service` / `user-service` / `file-service` 路由启用 `CircuitBreaker`
  - 默认 `TimeLimiter` 超时为 `3s`

认证接口：

```bash
curl -X POST http://localhost:8080/api/auth/login
curl -X POST http://localhost:8080/api/auth/register
curl -X POST http://localhost:8080/api/auth/validate
curl -X POST http://localhost:8080/api/auth/logout
```

用户服务接口：

```bash
curl http://localhost:8080/api/users/stats
curl http://localhost:8080/api/health/alive
```

文件服务接口：

```bash
curl http://localhost:8080/api/gateway/info
curl http://localhost:8080/api/file-service/info
```

## 构建

构建全部模块：

```bash
./gradlew build
```

只构建用户服务：

```bash
./gradlew :user-service:build
```

## Docker

根目录 `Dockerfile` 当前默认构建的是 `user-service`。

```bash
docker build -t user-service:latest .
docker-compose -f docker-compose.app.yml up -d
```

## 治理约定

- 业务请求统一经由 `gateway-service` 进入。
- 服务间调用优先使用 Nacos 服务发现。
- 密钥、数据库密码、Redis 密码通过环境变量或 Nacos 配置注入。
- `build/`、`.gradle/`、`.idea/` 等本地/构建产物不应提交。
