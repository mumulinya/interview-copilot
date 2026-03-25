# 数据库说明（Interview Copilot V1）

## 1. 当前数据库方案

当前版本默认使用 **H2 文件数据库**，兼顾：
- 本地零门槛启动
- 数据持久化
- 演示数据随仓库一起交付

默认数据库文件：
- `backend/data/interview-copilot.mv.db`

临时锁文件（不提交）：
- `backend/data/interview-copilot.lock.db`

---

## 2. 表结构

### 2.1 interview_session
记录单场面试会话信息：
- 用户 ID
- 岗位方向
- 面试模式
- 难度
- 总轮次
- 当前轮次
- 状态
- 开始 / 结束 / 创建 / 更新时间

### 2.2 interview_message
记录单场面试中的问答消息：
- 会话 ID
- 角色（AI / USER）
- 轮次
- 内容
- 消息类型
- 创建时间

### 2.3 interview_report
记录复盘报告：
- 会话 ID
- 综合评分
- 总结
- 亮点
- 不足
- 建议
- 四维指标
- 创建 / 更新时间

完整建表 SQL 见：
- `backend/src/main/resources/schema.sql`

---

## 3. 当前仓库为什么提交数据库文件

这次 GitHub 第一版特意保留了一份数据库文件，是为了：

1. 让仓库拉下来就能看到历史记录页有数据
2. 让 V1 演示更完整
3. 保留当前第一版的数据库结构与样例数据

也就是说，这份数据库文件在当前仓库里扮演的是：
- **演示数据包**
- **结构样本**
- **快速启动辅助文件**

---

## 4. 当前数据库内容特征

当前数据库里保存的是本地演示和联调过程中产生的 V1 数据，例如：
- 已创建的模拟面试会话
- 样例问答记录
- AI/规则生成的复盘报告

如果后续你想把仓库公开开源，而不希望带当前演示数据，可以：
- 删掉 `backend/data/interview-copilot.mv.db`
- 仅保留 `schema.sql`
- 启动时重新初始化空库

---

## 5. 切换 MySQL 方案

当前代码已经预留了 MySQL 切换能力，只需要更改环境变量：

```bash
export DB_DRIVER_CLASS_NAME=com.mysql.cj.jdbc.Driver
export DB_URL="jdbc:mysql://127.0.0.1:3306/interview_copilot?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

后端启动后即可使用 MySQL 作为数据源。

---

## 6. 后续数据库演进建议

如果准备从 V1 往 V2 升级，推荐继续做这些演进：

1. 将报告字段从序列化字符串升级为 JSON 字段或拆表
2. 增加用户画像表、岗位 JD 表、上下文配置表
3. 增加面试模板 / prompt 配置表
4. 为历史训练能力增加跨场次统计表

---

## 7. 注意事项

- `*.lock.db` 是运行时临时文件，不应提交
- `*.mv.db` 会随着本地演示数据变化而变化
- 如果多人协作，建议尽快切换到 MySQL，而不是长期共用 H2 文件
