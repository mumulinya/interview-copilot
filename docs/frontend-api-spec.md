# Interview Copilot - 前端 API 梳理与接口文档（V1）

## 1. 文档目的
这份文档用于梳理当前前端已经定义的 API 调用、说明当前哪些页面仍在使用 mock 数据，以及明确后续前后端联调时应对接的接口协议。

适用范围：
- 前端：`frontend/src/api/interview.ts`
- 前端状态管理：`frontend/src/stores/interview.ts`
- 后端控制器：
  - `backend/src/main/java/com/interview/copilot/controller/InterviewSessionController.java`
  - `backend/src/main/java/com/interview/copilot/controller/InterviewHistoryController.java`

---

## 2. 当前前端 API 现状

### 2.1 已定义的前端 API 方法
当前前端已在 `frontend/src/api/interview.ts` 中定义以下 7 个 API 方法：

1. `createSession(data)`
2. `startSession(sessionId)`
3. `replyInterview(sessionId, answer)`
4. `finishInterview(sessionId)`
5. `fetchReport(sessionId)`
6. `fetchHistory(userId)`
7. `fetchHistoryDetail(sessionId)`

### 2.2 当前接入状态
目前这些 API **已定义但尚未接入页面实际调用**。

当前前端页面主要依赖：
- `frontend/src/stores/interview.ts`
- `frontend/src/mock/interview.ts`

也就是说：
- 页面展示层已经完成
- 当前页面流程仍然走本地 mock 数据
- 下一阶段需要将 store/mock 流程切换为真实接口调用

### 2.3 当前哪些页面依赖 mock
- 面试配置页：创建 session 时仍走本地 `bootstrapMockSession()`
- 面试聊天页：发送回答时仍走 `submitMockAnswer()`
- 报告页：仍读取 store 中的 mock report
- 历史记录页：仍读取 store 中的 mock history
- 历史详情页：仍读取 mockHistory 与 mockReport

---

## 3. 统一响应结构约定
当前后端统一响应结构为：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

建议 V1 联调阶段统一保持这个结构，不要在不同接口中混用裸数组、裸对象和包装对象。

### 字段说明
| 字段 | 类型 | 说明 |
|---|---|---|
| code | number | 业务状态码，0 表示成功 |
| message | string | 响应消息 |
| data | any | 实际业务数据 |

---

## 4. 接口清单总览

| 模块 | 方法 | URL | 用途 |
|---|---|---|---|
| 面试会话 | POST | `/api/interview/session/create` | 创建一场新的面试 |
| 面试会话 | POST | `/api/interview/session/{sessionId}/start` | 获取首轮问题 |
| 面试会话 | POST | `/api/interview/session/{sessionId}/reply` | 提交回答并获取下一轮问题 |
| 面试会话 | POST | `/api/interview/session/{sessionId}/finish` | 结束面试 |
| 面试会话 | GET | `/api/interview/session/{sessionId}/report` | 获取面试报告 |
| 历史记录 | GET | `/api/interview/history/list?userId=1` | 查询历史列表 |
| 历史记录 | GET | `/api/interview/history/{sessionId}` | 查询单次历史详情 |

---

## 5. 详细接口文档

---

## 5.1 创建面试会话
### 请求
**POST** `/api/interview/session/create`

### 请求体
```json
{
  "userId": 1,
  "jobType": "JAVA_BACKEND",
  "interviewMode": "PROJECT_DEEP_DIVE",
  "difficulty": "MEDIUM",
  "totalRounds": 5
}
```

### 字段说明
| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| userId | number | 是 | 用户 ID，V1 可固定为 1 |
| jobType | string | 是 | 岗位方向 |
| interviewMode | string | 是 | 面试模式 |
| difficulty | string | 是 | 难度等级 |
| totalRounds | number | 是 | 总轮次数 |

### 枚举建议
#### jobType
- `JAVA_BACKEND`
- `FRONTEND`
- `TEST`
- `GENERAL_TECH`

#### interviewMode
- `SELF_INTRO`
- `PROJECT_DEEP_DIVE`
- `FULL_SIMULATION`

#### difficulty
- `EASY`
- `MEDIUM`
- `HARD`

### 成功响应
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "sessionId": 1001,
    "status": "IN_PROGRESS"
  }
}
```

### 前端用途
- 面试配置页点击“开始面试”后调用
- 成功后保存 `sessionId`
- 跳转到聊天页 `/chat/{sessionId}`

---

## 5.2 获取首轮问题
### 请求
**POST** `/api/interview/session/{sessionId}/start`

### 路径参数
| 参数 | 类型 | 说明 |
|---|---|---|
| sessionId | number | 面试会话 ID |

### 成功响应
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "roundNo": 1,
    "question": "请先做一个简短的自我介绍，并重点讲一下你最近做过的项目。",
    "finished": false
  }
}
```

### 前端用途
- 聊天页首次进入时调用
- 将返回问题插入消息流，作为 AI 第一条消息

---

## 5.3 提交回答并获取下一轮问题
### 请求
**POST** `/api/interview/session/{sessionId}/reply`

### 请求体
```json
{
  "answer": "我最近做了一个智慧社区项目，主要负责后端接口设计和缓存优化。"
}
```

### 成功响应（未结束）
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "roundNo": 2,
    "question": "你提到缓存优化，能具体讲一下为什么要引入 Redis，以及你具体做了哪些优化吗？",
    "finished": false
  }
}
```

### 成功响应（已结束）
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "roundNo": 5,
    "question": "本场面试到这里结束，接下来为你生成复盘报告。",
    "finished": true
  }
}
```

### 前端用途
- 聊天页发送用户回答后调用
- 前端需要：
  1. 先插入用户消息
  2. 再请求下一轮
  3. 如果 `finished = false`，插入 AI 下一轮问题
  4. 如果 `finished = true`，跳转报告页

### 注意事项
建议后端始终返回 `finished` 字段，避免前端自行推断是否结束。

---

## 5.4 结束面试
### 请求
**POST** `/api/interview/session/{sessionId}/finish`

### 成功响应
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "sessionId": 1001,
    "finished": true
  }
}
```

### 前端用途
- 用户在聊天页点击“结束面试”时调用
- 成功后跳转报告页

---

## 5.5 获取面试报告
### 请求
**GET** `/api/interview/session/{sessionId}/report`

### 成功响应（建议版）
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "overallScore": 82,
    "summary": "整体表达流畅，项目主线清晰，但技术细节仍可继续加强。",
    "strengths": [
      "表达自然",
      "项目主线清晰",
      "能快速概括背景"
    ],
    "weaknesses": [
      "技术细节深挖偏浅",
      "缺少量化结果",
      "设计权衡表达不足"
    ],
    "suggestions": [
      "补充 Redis 与数据库优化细节",
      "准备项目亮点量化结果",
      "补强异常场景与高并发预案"
    ],
    "metrics": [
      {
        "label": "表达能力",
        "score": 86,
        "comment": "表达自然，节奏稳定"
      },
      {
        "label": "逻辑结构",
        "score": 81,
        "comment": "整体顺畅，但层次还可更紧凑"
      },
      {
        "label": "技术深度",
        "score": 78,
        "comment": "细节深挖仍需加强"
      },
      {
        "label": "项目掌控感",
        "score": 83,
        "comment": "有主导感，但亮点需要更量化"
      }
    ]
  }
}
```

### 当前后端现状
当前后端 `InterviewReportResponse` 已升级为更适配前端页面的结构，当前实际返回包含：
- `overallScore`
- `summary`
- `strengths: string[]`
- `weaknesses: string[]`
- `suggestions: string[]`
- `metrics: InterviewMetricResponse[]`

这意味着报告接口在字段结构上已经基本和当前前端展示需求对齐，联调时前端不需要再对 `strengths / weaknesses / suggestions` 做字符串拆分。

### 当前实测返回示例
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "overallScore": 73,
    "summary": "整体表达较流畅，项目主线比较清晰，能够围绕职责与结果展开回答，但在技术深挖、设计权衡和量化指标方面还有提升空间。",
    "strengths": ["表达自然", "项目主线清晰", "回答节奏稳定"],
    "weaknesses": ["技术细节深挖偏浅", "缺少量化结果", "设计权衡表达不足"],
    "suggestions": ["补充项目优化前后对比数据", "准备 2~3 个设计权衡标准回答", "强化异常场景与高并发问题表达"],
    "metrics": [
      {
        "label": "表达能力",
        "score": 77,
        "comment": "表达整体顺畅，建议继续强化重点信息密度"
      }
    ]
  }
}
```

### 结论
报告接口这一块，后端已经完成了适配前端的 V1 结构。

---

## 5.6 查询历史记录列表
### 请求
**GET** `/api/interview/history/list?userId=1`

### 成功响应（建议版）
```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "sessionId": 1001,
      "jobType": "JAVA_BACKEND",
      "interviewMode": "PROJECT_DEEP_DIVE",
      "difficulty": "MEDIUM",
      "overallScore": 82,
      "duration": "18 分钟",
      "createdAt": "2026-03-25 10:00:00",
      "highlights": [
        "项目主线清晰",
        "表达稳定",
        "适合继续深挖训练"
      ]
    }
  ]
}
```

### 前端用途
- 历史记录页表格数据源
- 首页统计卡片数据源也可复用该接口

### 建议说明
当前前端历史页已经展示：
- 岗位
- 模式
- 难度
- 评分
- 时长
- 时间

所以建议后端返回中直接包含：
- `difficulty`
- `duration`

---

## 5.7 查询历史详情
### 请求
**GET** `/api/interview/history/{sessionId}`

### 成功响应（建议版）
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "sessionInfo": {
      "sessionId": 1001,
      "jobType": "JAVA_BACKEND",
      "interviewMode": "PROJECT_DEEP_DIVE",
      "difficulty": "MEDIUM",
      "overallScore": 82,
      "duration": "18 分钟",
      "createdAt": "2026-03-25 10:00:00"
    },
    "messages": [
      {
        "role": "AI",
        "roundNo": 1,
        "content": "请先介绍一下你最近做过的一个项目，并说说你主要负责的部分。",
        "createdAt": "2026-03-25 10:00:10"
      },
      {
        "role": "USER",
        "roundNo": 1,
        "content": "我主要负责后端接口设计、缓存方案和部分性能优化。",
        "createdAt": "2026-03-25 10:00:55"
      }
    ],
    "report": {
      "overallScore": 82,
      "summary": "整体表现不错，项目主线清晰。",
      "strengths": ["表达稳定", "项目主线清晰"],
      "weaknesses": ["技术细节略浅"],
      "suggestions": ["加强量化结果表达"]
    }
  }
}
```

### 前端用途
- 历史详情页展示：
  - 左侧基础信息
  - 问答时间线
  - 复盘摘要

---

## 6. 前端联调改造建议

## 6.1 面试配置页联调路径
当前：
- 调 `store.bootstrapMockSession()`

联调后建议：
1. 调 `createSession(form)`
2. 保存 `sessionId`
3. 跳转聊天页

---

## 6.2 聊天页联调路径
当前：
- 页面进入时直接生成本地 mock 首轮问题
- 回答后调用 `submitMockAnswer()`

联调后建议：
1. 首次进入时调用 `startSession(sessionId)`
2. 发送回答时调用 `replyInterview(sessionId, answer)`
3. 若返回 `finished = true`，跳转报告页
4. 否则插入 AI 下一轮问题

---

## 6.3 报告页联调路径
当前：
- 直接使用 mock report

联调后建议：
1. 进入页面后调用 `fetchReport(sessionId)`
2. 将结果写入 store 或页面本地状态

---

## 6.4 历史页联调路径
当前：
- 直接使用 mock history

联调后建议：
1. 页面进入时调用 `fetchHistory(userId)`
2. 历史详情页调用 `fetchHistoryDetail(sessionId)`

---

## 7. 当前存在的字段差异

## 7.1 createSession 请求字段差异
前端当前 `InterviewSetupForm` 中没有 `userId` 字段。

而后端 `CreateInterviewSessionRequest` 要求：
- `userId`
- `jobType`
- `interviewMode`
- `difficulty`
- `totalRounds`

### 建议处理方式
有两种可选：

#### 方案 A（推荐）
前端创建请求时，在 API 层补一个默认 `userId: 1`

#### 方案 B
直接把后端 `userId` 改为可选，V1 默认后台兜底

---

## 7.2 report 字段结构
前端当前期望：
- 数组型 `strengths/weaknesses/suggestions`
- `metrics` 数组

后端当前实际返回：
- 已是数组型 `strengths/weaknesses/suggestions`
- 已包含 `metrics`

### 结论
这部分结构已经基本对齐，前端接报告页时可以直接消费。

---

## 7.3 history 详情结构
当前后端 `historyDetail()` 已不再返回松散 `Map<String, Object>`，而是明确返回 `InterviewHistoryDetailResponse`，其中包含：
- `sessionInfo`
- `messages`
- `report`

对应 controller 签名为：
```java
public ApiResponse<InterviewHistoryDetailResponse> detail(@PathVariable Long sessionId)
```

### 结论
历史详情接口结构也已经完成 DTO 化，联调时可直接按文档结构接入。

---

## 8. 推荐的前后端联调顺序
建议按下面顺序推进：

### 第一步：打通主流程
1. 创建面试会话
2. 获取首轮问题
3. 提交回答
4. 结束面试
5. 获取报告

### 第二步：补历史记录
6. 查询历史列表
7. 查询历史详情

---

## 9. 下一步建议
基于当前状态，下一步最推荐做的是：

### 方案 A
先补后端 DTO 和返回结构，使其和前端页面完全对齐。

### 方案 B
直接开始改前端，把聊天页、报告页、历史页切成真实接口调用。

### 我建议的顺序
**先改后端返回结构，再接前端真实接口。**

这样会少很多前端兼容判断，联调更顺。
