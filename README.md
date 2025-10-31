# Spring Boot 项目示例

这是一个基于 Spring Boot 的示例项目，展示了如何构建一个包含 PDF 和 JSON 文件处理功能的后端服务。

## 项目特点

- 提供 PDF 文件内容提取功能
- 支持 JSON 文件处理
- 包含完整的用户管理模块（创建、查询、更新、删除）
- 使用 Spring Data JPA 进行数据库操作
- 提供全局异常处理
- 支持分页查询和条件搜索

## 技术栈

- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Apache PDFBox (用于 PDF 处理)
- Jackson (用于 JSON 处理)

## 主要功能

### PDF 处理
- 上传 PDF 文件
- 提取文本内容
- 分析文本样式（颜色、字体大小、加粗等）

### JSON 处理
- 从 JSON 文件提取数据
- 将数据导出为 Excel 文件

### 用户管理
- 创建用户
- 查询用户信息
- 更新用户资料
- 软删除和硬删除
- 分页查询
- 条件搜索
- 用户状态管理

## API 文档

### 用户管理 API (`/api/users`)
- `POST` 创建用户
- `GET /{id}` 获取用户详情
- `GET` 获取所有用户
- `GET /page` 分页查询用户
- `GET /status/{status}` 按状态查询用户
- `GET /search` 条件搜索用户
- `PUT /{id}` 更新用户
- `DELETE /{id}` 删除用户
- `POST /{id}/soft-delete` 软删除用户
- `GET /stats` 获取用户统计信息

### PDF 处理 API (`/uploadPdf`)
- `POST` 上传并处理 PDF 文件

### JSON 处理 API (`/extractToJson`)
- `POST` 从 JSON 文件提取数据
- `GET /extractToExcel` 提取数据并导出为 Excel

## 异常处理
- 全局异常处理
- 资源未找到异常
- 重复资源异常
- 请求参数验证异常

## 数据库设计
- 使用 PostgreSQL 数据库
- 用户表包含索引（用户名和邮箱）
- 支持软删除

## 安全性
- 请求参数验证
- 异常安全处理

## 如何运行
1. 确保已安装 Java 11+ 和 PostgreSQL
2. 配置数据库连接信息（在 application.properties 中）
3. 执行 `./gradlew bootRun` 启动应用

## 测试
- 包含基本的上下文加载测试
- 可以使用 Postman 或 curl 测试 API 接口

## 构建
- 使用 Gradle 构建
- 执行 `./gradlew build` 进行构建

## 配置
- 所有配置都在 application.properties 中
- 可以配置数据库连接、服务器端口等

这个项目可以作为 Spring Boot 后端服务的基础模板，您可以根据需要扩展更多功能。