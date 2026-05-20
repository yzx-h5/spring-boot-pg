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
  - 保留了原项目的大部分功能，包括用户、Redis、健康检查
- `file-service`
  - 文件服务模块，提供服务信息接口和 PDF 上传解析接口
  - 负责文件和结构化提取能力，包括 PDF、JSON 提取和 Excel 导出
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
SPRING_PROFILES_ACTIVE=dev \
NACOS_SERVER_ADDR=127.0.0.1:8848 \
./gradlew :gateway-service:bootRun

SPRING_PROFILES_ACTIVE=dev \
NACOS_SERVER_ADDR=127.0.0.1:8848 \
DB_USERNAME=your-db-user \
DB_PASSWORD=your-db-password \
REDIS_PASSWORD=your-redis-password \
./gradlew :auth-service:bootRun

SPRING_PROFILES_ACTIVE=dev \
NACOS_SERVER_ADDR=127.0.0.1:8848 \
./gradlew :user-service:bootRun

SPRING_PROFILES_ACTIVE=dev \
NACOS_SERVER_ADDR=127.0.0.1:8848 \
./gradlew :file-service:bootRun
```

也可以分别直接启动：

```bash
SPRING_PROFILES_ACTIVE=dev ./gradlew :gateway-service:bootRun
SPRING_PROFILES_ACTIVE=dev ./gradlew :auth-service:bootRun
SPRING_PROFILES_ACTIVE=dev ./gradlew :user-service:bootRun
SPRING_PROFILES_ACTIVE=dev ./gradlew :file-service:bootRun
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
curl -F "file=@demo.pdf" http://localhost:8080/api/uploadPdf
curl -F "jsonFile=@data.json" -F "configFile=@config.properties" http://localhost:8080/api/extractToJson
curl http://localhost:8080/api/extractToExcel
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

只构建可执行 jar：

```bash
./gradlew \
  :gateway-service:bootJar \
  :auth-service:bootJar \
  :user-service:bootJar \
  :file-service:bootJar
```

构建产物位于各模块自己的 `build/libs/` 目录。

## 服务器部署

推荐先用 `jar + systemd` 部署，当前仓库已经补了部署脚本和 `systemd` 模板。

### 1. 本地生成部署包

```bash
chmod +x scripts/package-deploy-bundle.sh
./scripts/package-deploy-bundle.sh
```

生成结果：

- `build/deploy/spring-boot-pg-deploy.tar.gz`

里面包含：

- `jars/` 四个服务的可执行 jar
- `bin/run-service.sh` 启动脚本
- `systemd/spring-boot-pg@.service`
- `env/*.example` 环境变量模板
- `install-systemd-services.sh` 服务器安装脚本

### 2. 上传到服务器

例如：

```bash
scp build/deploy/spring-boot-pg-deploy.tar.gz your-user@your-server:/tmp/
```

### 3. 服务器解压并安装

服务器需要先准备：

- JDK 25
- `systemd`
- Nacos
- PostgreSQL
- Redis

解压：

```bash
mkdir -p /tmp/spring-boot-pg-deploy
tar -xzf /tmp/spring-boot-pg-deploy.tar.gz -C /tmp/spring-boot-pg-deploy
```

直接执行部署包里的安装脚本：

```bash
chmod +x /tmp/spring-boot-pg-deploy/install-systemd-services.sh
sudo /tmp/spring-boot-pg-deploy/install-systemd-services.sh /tmp/spring-boot-pg-deploy
```

默认会安装到：

- 应用目录：`/opt/spring-boot-pg`
- 环境变量目录：`/etc/spring-boot-pg`
- `systemd` 单元：`/etc/systemd/system/spring-boot-pg@.service`

### 4. 配置环境变量

复制模板：

```bash
sudo cp /etc/spring-boot-pg/common.env.example /etc/spring-boot-pg/common.env
```

编辑：

```bash
sudo vi /etc/spring-boot-pg/common.env
```

至少要改这些值：

```bash
SPRING_PROFILES_ACTIVE=prod
NACOS_SERVER_ADDR=your-nacos-host:8848
DB_NAME=nest
DB_USERNAME=your-db-user
DB_PASSWORD=your-db-password
REDIS_PASSWORD=your-redis-password
APP_JWT_SECRET=your-random-secret-with-at-least-32-characters
JAVA_OPTS=-Xms256m -Xmx512m
```

如果某个服务需要单独内存参数，可以再复制对应模板：

```bash
sudo cp /etc/spring-boot-pg/user-service.env.example /etc/spring-boot-pg/user-service.env
sudo vi /etc/spring-boot-pg/user-service.env
```

### 5. 发布 Nacos 配置

在能访问 Nacos 的机器上执行：

```bash
chmod +x scripts/publish-nacos-config.sh
NACOS_SERVER_ADDR=your-nacos-host:8848 ./scripts/publish-nacos-config.sh
```

### 6. 启动服务

建议顺序：

```bash
sudo systemctl enable --now spring-boot-pg@auth-service
sudo systemctl enable --now spring-boot-pg@user-service
sudo systemctl enable --now spring-boot-pg@file-service
sudo systemctl enable --now spring-boot-pg@gateway-service
```

查看状态：

```bash
systemctl status spring-boot-pg@auth-service
journalctl -u spring-boot-pg@gateway-service -f
```

## Docker

根目录 `Dockerfile` 现在支持通过 `SERVICE_NAME` 构建任意一个微服务镜像。

先启动基础设施：

```bash
docker compose up -d nacos postgres redis
```

再启动应用服务：

```bash
docker compose -f docker-compose.app.yml up -d --build
```

当前 `docker-compose.app.yml` 会启动：

- `gateway-service`
- `auth-service`
- `user-service`
- `file-service`

说明：

- `docker-compose.yml` 负责基础设施：Nacos、PostgreSQL、Redis
- `docker-compose.app.yml` 负责业务微服务
- 两套 compose 通过共享网络 `spring-boot-pg-network` 通信
- 只对宿主机暴露 `gateway-service` 的 `8080` 端口
- `auth-service`、`user-service`、`file-service` 只走容器内网络
- 容器内健康检查统一使用 `/actuator/health/readiness`

## 治理约定

- 业务请求统一经由 `gateway-service` 进入。
- 服务间调用优先使用 Nacos 服务发现。
- 密钥、数据库密码、Redis 密码通过环境变量或 Nacos 配置注入。
- `build/`、`.gradle/`、`.idea/` 等本地/构建产物不应提交。
