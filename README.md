# Interview Copilot

Interview Copilot 是一个面向网页端的 **AI 模拟面试 / 面试陪练系统 V1**。

当前版本已经完成：
- 前端完整页面流：首页、配置页、聊天页、报告页、历史记录页、历史详情页
- 后端真实接口：创建会话、开始面试、追问推进、结束面试、报告生成、历史记录
- 数据持久化：默认使用本地 **H2 文件数据库**，已包含一份可演示数据文件
- 真实 AI 接入：后端支持通过 **OpenAI 兼容接口** 生成动态追问与结构化复盘报告
- 降级兜底：当 AI 接口超时、失败或返回脏 JSON 时，自动回退到规则逻辑，保证流程不断

---

## 1. 项目定位

这个项目的目标不是做一个“题库问答页”，而是做一个更接近真实场景的 **AI 网页面试官**：

- 用户可以先配置岗位、模式、难度和轮次
- 系统基于当前会话上下文动态追问
- 结束后返回结构化复盘报告
- 支持查看历史记录和单场详情

当前版本属于 **V1 可演示版**，重点是把主流程打通，并完成真实 AI + 持久化基础闭环。

---

## 2. 当前 V1 功能

### 前端
- 面试配置页
- 实时文字面试聊天页
- 多轮回答与追问推进
- 面试复盘报告页
- 历史记录列表页
- 历史详情页

### 后端
- `POST /api/interview/session/create` 创建面试会话
- `POST /api/interview/session/{sessionId}/start` 获取首轮问题
- `POST /api/interview/session/{sessionId}/reply` 提交回答并获取下一轮追问
- `POST /api/interview/session/{sessionId}/finish` 结束面试
- `GET /api/interview/session/{sessionId}/report` 获取复盘报告
- `GET /api/interview/history/list?userId=1` 获取历史记录
- `GET /api/interview/history/{sessionId}` 获取历史详情

### AI 能力
- 基于 **当前单场面试完整 transcript** 继续追问
- 基于 **当前单场面试完整 transcript** 生成结构化报告
- 自动解析 JSON 输出
- 自动失败回退（规则追问 / 规则报告）

---

## 3. 技术栈

### Frontend
- Vue 3
- Vite
- TypeScript
- Pinia
- Vue Router
- Element Plus
- Axios

### Backend
- Java 17
- Spring Boot 3
- MyBatis-Plus
- H2（默认本地持久化）
- MySQL（预留生产切换能力）
- OpenAI 兼容 Chat Completions 接口

> 说明：当前代码里真实 AI 调用采用 **OpenAI 兼容 HTTP 接口** 的方式接入；`application.yml` 中保留了 Spring AI 风格的配置键名，便于后续继续演进。

---

## 4. 目录结构

```text
interview-copilot/
├─ frontend/                     # Vue3 前端
│  ├─ src/
│  │  ├─ api/
│  │  ├─ components/
│  │  ├─ router/
│  │  ├─ stores/
│  │  ├─ types/
│  │  └─ views/
│  ├─ package.json
│  └─ vite.config.ts
├─ backend/                      # Spring Boot 后端
│  ├─ src/main/java/com/interview/copilot/
│  ├─ src/main/resources/
│  │  ├─ application.yml
│  │  └─ schema.sql
│  ├─ data/
│  │  └─ interview-copilot.mv.db # 已纳入仓库的 H2 演示数据库文件
│  └─ pom.xml
├─ docs/
│  ├─ blueprint-summary.md
│  ├─ frontend-api-spec.md
│  ├─ deployment.md
│  └─ database.md
├─ .gitignore
└─ README.md
```

---

## 5. 快速启动

### 5.1 前端

```bash
cd frontend
npm install
npm run dev
```

默认开发地址：
- `http://127.0.0.1:5173`

Vite 已配置代理：
- `/api -> http://127.0.0.1:8080`

### 5.2 后端

要求：
- Java 17+
- Maven 3.6+

```bash
cd backend
mvn spring-boot:run
```

默认启动地址：
- `http://127.0.0.1:8080`

---

## 6. AI 接口配置

后端默认通过环境变量读取模型配置：

```bash
export OPENAI_BASE_URL="https://your-openai-compatible-endpoint/v1"
export OPENAI_API_KEY="your-api-key"
export OPENAI_MODEL="gpt-4o-mini"
```

然后启动后端：

```bash
cd backend
mvn spring-boot:run
```

如果不配置 AI 环境变量，后端仍然可以启动，但会自动退回到规则追问 / 规则报告逻辑。

---

## 7. 数据库说明

当前版本默认使用 **H2 文件数据库**：

- 路径：`backend/data/interview-copilot.mv.db`
- 配置：`backend/src/main/resources/application.yml`
- 建表脚本：`backend/src/main/resources/schema.sql`

### 当前仓库数据库策略
本仓库会 **保留一份 H2 演示数据库文件**，方便：
- 本地直接启动演示
- GitHub 拉取后快速复现历史记录页与详情页
- 作为 V1 数据库结构样例

不会提交的数据库临时文件：
- `backend/data/*.lock.db`

### 切换到 MySQL
只需要切换以下环境变量：

```bash
export DB_DRIVER_CLASS_NAME=com.mysql.cj.jdbc.Driver
export DB_URL="jdbc:mysql://127.0.0.1:3306/interview_copilot?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

详细说明见：`docs/database.md`

---

## 8. 当前上下文能力边界

### 已实现
- 单场面试配置上下文
- 单场完整 transcript 上下文
- 基于 transcript 的动态追问
- 基于 transcript 的结构化报告
- 面试消息 / 报告 / 历史数据持久化

### 暂未实现（后续 V2）
- 简历 / 候选人画像上下文
- 岗位 JD 上下文
- 跨场次长期训练上下文
- 高级上下文压缩 / 记忆管理
- 更细的面试官 persona 模板

---

## 9. 已知限制

- 当前是文字面试版，不含语音 / 视频链路
- 当前 AI 上下文范围主要是 **单场会话级别**
- 报告存储当前为序列化字符串结构，后续可升级为 JSON 字段或拆表
- 前端构建目前存在较大的 chunk warning，不影响使用，但后续可继续优化分包

---

## 10. 文档

- 产品蓝图：`docs/blueprint-summary.md`
- 前后端接口文档：`docs/frontend-api-spec.md`
- 部署说明：`docs/deployment.md`
- 数据库说明：`docs/database.md`

---

## 11. V1 发布建议

如果你要把这个版本作为 GitHub 第一版发布，建议标签含义如下：

- `v0.1.0`：第一版可演示版本
- 前端主流程已打通
- 后端接口已真实可用
- 已具备 AI 问答 + 报告 + 历史记录闭环

---

## 12. License

当前仓库未单独附加 License，若准备公开开源，建议按你的目标补充：
- MIT
- Apache-2.0
- 或保留私有仓库
