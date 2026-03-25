# 部署说明（Interview Copilot V1）

本文档说明如何在本地或服务器上运行 Interview Copilot V1。

---

## 1. 运行要求

### Frontend
- Node.js 18+
- npm 9+

### Backend
- Java 17+
- Maven 3.6+

---

## 2. 本地开发启动

### 2.1 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认端口：
- `8080`

### 2.2 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认端口：
- `5173`

前端代理已配置：
- `/api -> http://127.0.0.1:8080`

---

## 3. AI 配置

后端使用 OpenAI 兼容接口，需要以下环境变量：

```bash
export OPENAI_BASE_URL="https://your-openai-compatible-endpoint/v1"
export OPENAI_API_KEY="your-api-key"
export OPENAI_MODEL="gpt-4o-mini"
```

如果没有配置，后端仍可运行，但会自动降级为规则追问和规则报告。

---

## 4. 数据库配置

### 默认 H2 文件库
默认配置如下：

```yaml
spring:
  datasource:
    driver-class-name: org.h2.Driver
    url: jdbc:h2:file:./data/interview-copilot;MODE=MySQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE
    username: sa
    password:
```

### 切换到 MySQL

```bash
export DB_DRIVER_CLASS_NAME=com.mysql.cj.jdbc.Driver
export DB_URL="jdbc:mysql://127.0.0.1:3306/interview_copilot?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

启动时会根据 `schema.sql` 自动初始化表结构。

---

## 5. 推荐启动顺序

1. 先配置 AI 环境变量
2. 启动后端 `mvn spring-boot:run`
3. 启动前端 `npm run dev`
4. 打开 `http://127.0.0.1:5173`

---

## 6. 可选的生产化建议

### 后端
- 使用 systemd / supervisor / pm2-java 类方案管理 Java 进程
- 将 AI 环境变量写入部署环境，而不是硬编码进仓库
- 使用 MySQL 替代 H2 作为正式数据库

### 前端
- 使用 `npm run build` 产出静态文件
- 通过 Nginx 托管 `dist/`
- 将 `/api` 反向代理到后端服务

---

## 7. 当前 V1 适用场景

适合：
- 本地开发
- 作品集演示
- 小规模个人使用
- 面试训练流程演示

暂不建议直接作为高并发正式产品版本。
