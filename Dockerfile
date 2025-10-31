# 使用多阶段构建优化镜像大小

# 阶段 1: 构建阶段
FROM gradle:8.5-jdk17 AS builder

WORKDIR /app

# 复制 Gradle 配置文件
COPY build.gradle settings.gradle ./
COPY gradle ./gradle
COPY gradlew ./

# 下载依赖（利用 Docker 缓存）
RUN ./gradlew dependencies --no-daemon || true

# 复制源代码
COPY src ./src

# 构建应用
RUN ./gradlew clean build -x test --no-daemon

# 阶段 2: 运行阶段
FROM openjdk:17-jdk-slim

WORKDIR /app

# 创建非 root 用户
RUN groupadd -r spring && useradd -r -g spring spring

# 从构建阶段复制 JAR 文件
COPY --from=builder /app/build/libs/*.jar app.jar

# 修改文件所有者
RUN chown spring:spring app.jar

# 切换到非 root 用户
USER spring:spring

# 暴露端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/api/health/alive || exit 1

# 设置 JVM 参数和启动应用
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", \
    "app.jar"]

