_# 微服务改造进行中_

这个仓库已经从单体 Spring Boot 工程调整为一个 Gradle 多模块工程，并完成了前两阶段的基础改造：

1. 多模块拆分
2. API Gateway + Nacos 注册中心/配置中心接入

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
  - 文件服务占位模块，当前只提供启动入口和说明接口
- `common-core`
  - 未来放共享 DTO、异常、通用工具

## 当前状态

当前仍然是“渐进式拆分”：

- `auth-service` 已经是一个真实服务
- `user-service` 仍然保留 JWT 校验能力，用来校验来自 `auth-service` 签发的 token
- `gateway-service` 已切到 Spring Cloud Gateway，不再使用手写 Controller 代理
- 已接入 Nacos Discovery / Nacos Config，但远程配置内容还需要在 Nacos 中创建
- `file-service` 目前仍然主要是骨架，PDF 相关业务还在 `user-service`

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

- [infra/nacos/config](/Users/xiongwen/gitEE/spring-boot-pg/infra/nacos/config)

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
  - `/uploadPdf`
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

## 下一步建议

下一步不要继续停留在“能注册能路由”，而是做真实业务迁移和治理能力建设：

1. 把 `/uploadPdf` 和 JSON 处理迁到 `file-service`
2. 在 `gateway-service` 加统一鉴权、限流、全局异常处理
3. 把共享 DTO、JWT 工具、统一响应抽到 `common-core`
4. 接入链路追踪、指标、日志聚合
