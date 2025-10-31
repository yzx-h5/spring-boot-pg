# Docker 打包和部署指南

## 📦 项目打包方式

### 方式 1: 使用 Gradle 直接打包 JAR

```bash
# 清理并构建
./gradlew clean build

# 构建成功后，JAR 文件位于：
# build/libs/extraction-results-0.0.1-SNAPSHOT.jar
```

### 方式 2: 构建 Docker 镜像

```bash
# 构建 Docker 镜像
docker build -t spring-boot-app:latest .

# 查看镜像
docker images | grep spring-boot-app
```

### 方式 3: 使用 Docker Compose（推荐）

```bash
# 构建并启动所有服务（应用 + PostgreSQL + Redis）
docker-compose up -d --build

# 查看服务状态
docker-compose ps

# 查看应用日志
docker-compose logs -f app
```

## 🐳 Dockerfile 说明

项目使用 **多阶段构建** 来优化镜像大小：

1. **构建阶段**：使用 Gradle 镜像编译项目
2. **运行阶段**：使用轻量级的 JDK 镜像运行应用

**优势**：
- ✅ 镜像体积小（只包含运行时需要的文件）
- ✅ 构建过程利用 Docker 缓存，加快构建速度
- ✅ 使用非 root 用户运行，更安全
- ✅ 内置健康检查

## 🚀 快速开始

### 1. 本地开发环境

```bash
# 只启动数据库和 Redis
docker-compose up -d postgres redis

# 本地运行应用（使用 dev 配置）
./gradlew bootRun
```

### 2. 完整 Docker 环境

```bash
# 启动所有服务（应用 + 数据库 + Redis）
docker-compose up -d

# 等待服务启动（大约 30-40 秒）
docker-compose logs -f app

# 检查健康状态
curl http://localhost:8080/api/health

# 测试应用
curl http://localhost:8080/api/health/alive
curl http://localhost:8080/api/redis/ping
```

### 3. 停止服务

```bash
# 停止所有服务
docker-compose down

# 停止服务并删除数据卷（⚠️ 会删除数据库数据）
docker-compose down -v
```

## 📋 常用命令

### Docker 镜像管理

```bash
# 构建镜像
docker build -t spring-boot-app:latest .

# 构建时不使用缓存
docker build --no-cache -t spring-boot-app:latest .

# 查看镜像
docker images

# 删除镜像
docker rmi spring-boot-app:latest

# 给镜像打标签（准备推送到仓库）
docker tag spring-boot-app:latest your-registry/spring-boot-app:1.0.0
```

### Docker 容器管理

```bash
# 运行单个容器（需要先启动 postgres 和 redis）
docker run -d \
  --name spring-boot-app \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_URL="jdbc:postgresql://host.docker.internal:5432/nest" \
  -e DB_USERNAME="root" \
  -e DB_PASSWORD="Yzx1999" \
  -e REDIS_HOST="host.docker.internal" \
  -e REDIS_PORT="6379" \
  -e REDIS_PASSWORD="123456" \
  spring-boot-app:latest

# 查看容器日志
docker logs -f spring-boot-app

# 查看容器状态
docker ps

# 进入容器
docker exec -it spring-boot-app /bin/sh

# 停止容器
docker stop spring-boot-app

# 删除容器
docker rm spring-boot-app
```

### Docker Compose 管理

```bash
# 启动所有服务
docker-compose up -d

# 重新构建并启动
docker-compose up -d --build

# 只启动特定服务
docker-compose up -d postgres redis

# 查看服务状态
docker-compose ps

# 查看所有服务日志
docker-compose logs

# 查看特定服务日志
docker-compose logs -f app
docker-compose logs -f postgres
docker-compose logs -f redis

# 重启服务
docker-compose restart app

# 停止服务
docker-compose stop

# 停止并删除容器
docker-compose down

# 停止并删除容器和数据卷
docker-compose down -v
```

## 🔍 健康检查

应用内置了健康检查端点：

```bash
# 检查应用是否存活
curl http://localhost:8080/api/health/alive

# 检查应用是否就绪（包括数据库和 Redis）
curl http://localhost:8080/api/health/ready

# 完整健康检查
curl http://localhost:8080/api/health

# 只检查数据库
curl http://localhost:8080/api/health/db

# 只检查 Redis
curl http://localhost:8080/api/health/redis

# Spring Boot Actuator 健康端点
curl http://localhost:8080/actuator/health
```

Docker Compose 会自动使用这些端点进行健康检查。

## 🌐 部署到生产环境

### 1. 推送镜像到 Docker Hub

```bash
# 登录 Docker Hub
docker login

# 给镜像打标签
docker tag spring-boot-app:latest your-username/spring-boot-app:1.0.0
docker tag spring-boot-app:latest your-username/spring-boot-app:latest

# 推送镜像
docker push your-username/spring-boot-app:1.0.0
docker push your-username/spring-boot-app:latest
```

### 2. 推送镜像到私有仓库

```bash
# 登录私有仓库
docker login your-registry.com

# 给镜像打标签
docker tag spring-boot-app:latest your-registry.com/spring-boot-app:1.0.0

# 推送镜像
docker push your-registry.com/spring-boot-app:1.0.0
```

### 3. 在服务器上部署

```bash
# 方式 1: 使用 docker-compose.yml
# 在服务器上创建目录
mkdir -p /opt/spring-boot-app
cd /opt/spring-boot-app

# 上传 docker-compose.yml 文件
# 然后启动服务
docker-compose up -d

# 方式 2: 直接运行容器
docker pull your-username/spring-boot-app:latest
docker run -d \
  --name spring-boot-app \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_URL="jdbc:postgresql://your-db-host:5432/nest" \
  -e DB_USERNAME="your-username" \
  -e DB_PASSWORD="your-password" \
  -e REDIS_HOST="your-redis-host" \
  -e REDIS_PORT="6379" \
  -e REDIS_PASSWORD="your-redis-password" \
  --restart=always \
  your-username/spring-boot-app:latest
```

## 🔧 环境变量配置

在 `docker-compose.yml` 或 `docker run` 命令中可以配置以下环境变量：

| 环境变量 | 说明 | 默认值 |
|---------|------|--------|
| `SPRING_PROFILES_ACTIVE` | 激活的配置环境 | `prod` |
| `DB_URL` | PostgreSQL 连接地址 | - |
| `DB_USERNAME` | 数据库用户名 | - |
| `DB_PASSWORD` | 数据库密码 | - |
| `REDIS_HOST` | Redis 主机地址 | - |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | Redis 密码 | - |

## 📊 监控和维护

### 查看容器资源使用

```bash
# 查看所有容器资源使用情况
docker stats

# 查看特定容器资源使用
docker stats spring-boot-app
```

### 清理 Docker 资源

```bash
# 清理未使用的镜像
docker image prune -a

# 清理未使用的容器
docker container prune

# 清理未使用的数据卷
docker volume prune

# 清理所有未使用的资源
docker system prune -a --volumes
```

### 备份数据

```bash
# 备份 PostgreSQL 数据
docker exec spring-postgres pg_dump -U root nest > backup.sql

# 恢复 PostgreSQL 数据
docker exec -i spring-postgres psql -U root nest < backup.sql

# 备份 Docker 数据卷
docker run --rm \
  -v spring-boot-pg_pgdata:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/pgdata-backup.tar.gz /data
```

## 🐛 故障排查

### 应用无法启动

```bash
# 查看应用日志
docker-compose logs app

# 查看容器状态
docker-compose ps

# 检查网络连接
docker network ls
docker network inspect spring-boot-pg_app_network
```

### 数据库连接失败

```bash
# 检查 PostgreSQL 是否运行
docker-compose ps postgres

# 查看 PostgreSQL 日志
docker-compose logs postgres

# 测试数据库连接
docker exec -it spring-postgres psql -U root -d nest
```

### Redis 连接失败

```bash
# 检查 Redis 是否运行
docker-compose ps redis

# 查看 Redis 日志
docker-compose logs redis

# 测试 Redis 连接
docker exec -it spring-redis redis-cli -a 123456 ping
```

### 重新构建

```bash
# 清理并重新构建
docker-compose down
docker-compose build --no-cache
docker-compose up -d
```