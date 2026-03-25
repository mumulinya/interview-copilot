<template>
  <PageContainer>
    <section class="hero soft-card">
      <div class="hero-content">
        <div class="hero-copy">
          <el-tag class="hero-tag" type="primary" effect="light">Interview Copilot V1</el-tag>
          <h1 class="page-title">
            让 <span class="gradient-text">AI 面试官</span> 陪你完成一整场模拟面试
          </h1>
          <p class="page-subtitle">
            从自我介绍、项目深挖到综合模拟，一次训练完成提问、追问、复盘与历史沉淀。
            这是一个面向真实求职场景的网页面试陪练系统原型。
          </p>
          <div class="hero-actions">
            <el-button type="primary" size="large" @click="$router.push('/setup')">开始模拟面试</el-button>
            <el-button size="large" @click="$router.push('/history')">查看历史记录</el-button>
          </div>
        </div>
        <div class="hero-panel">
          <el-card class="hero-card soft-card" shadow="never">
            <div class="metric-grid">
              <div>
                <div class="muted">累计模拟场次</div>
                <div class="metric-value">128</div>
              </div>
              <div>
                <div class="muted">平均复盘耗时</div>
                <div class="metric-value">15m</div>
              </div>
              <div>
                <div class="muted">可选训练模式</div>
                <div class="metric-value">3</div>
              </div>
              <div>
                <div class="muted">本周建议训练</div>
                <div class="metric-value">4 次</div>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </section>

    <el-row :gutter="20" class="section-gap">
      <el-col :xs="24" :md="8" v-for="feature in features" :key="feature.title">
        <el-card class="soft-card feature-card" shadow="never">
          <h3>{{ feature.title }}</h3>
          <p>{{ feature.description }}</p>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="section-gap">
      <el-col :xs="24" :lg="14">
        <el-card class="soft-card scenario-card" shadow="never">
          <template #header>
            <div class="card-title">你可以怎么使用它</div>
          </template>
          <div class="scenario-list">
            <div class="scenario-item" v-for="item in scenarios" :key="item.title">
              <div class="scenario-title">{{ item.title }}</div>
              <div class="scenario-desc">{{ item.desc }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card class="soft-card scenario-card" shadow="never">
          <template #header>
            <div class="card-title">V1 核心能力</div>
          </template>
          <el-timeline>
            <el-timeline-item timestamp="Step 1" placement="top">选择岗位 / 面试模式 / 难度 / 轮次</el-timeline-item>
            <el-timeline-item timestamp="Step 2" placement="top">AI 发起提问并根据回答动态追问</el-timeline-item>
            <el-timeline-item timestamp="Step 3" placement="top">生成结构化复盘报告和历史记录</el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </PageContainer>
</template>

<script setup lang="ts">
import PageContainer from '../components/PageContainer.vue'

const features = [
  { title: '动态追问', description: '不是死题库问答，而是根据候选人的回答继续深挖项目背景、职责与设计取舍。' },
  { title: '结构化复盘', description: '训练结束自动生成总评、亮点、不足与建议，形成完整训练闭环。' },
  { title: '历史沉淀', description: '把每场模拟面试沉淀为记录，方便后续回看、对比与持续优化。' }
]

const scenarios = [
  { title: '练 1 分钟自我介绍', desc: '快速打磨开场表达，让面试官第一印象更清楚。' },
  { title: '练项目深挖', desc: '重点补强“你为什么这样设计”“你做了什么优化”“线上怎么处理”这些高频追问。' },
  { title: '练完整模拟', desc: '从开场到结束，体验更接近真实一面/二面的问答节奏。' }
]
</script>

<style scoped>
.hero {
  padding: 32px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.96), rgba(239, 246, 255, 0.96));
}

.hero-content {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 28px;
  align-items: center;
}

.hero-tag {
  margin-bottom: 14px;
}

.hero-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  flex-wrap: wrap;
}

.hero-card {
  border-radius: 20px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18px;
}

.section-gap {
  margin-top: 22px;
}

.feature-card h3,
.card-title,
.scenario-title {
  margin: 0 0 10px;
  color: #111827;
}

.feature-card p,
.scenario-desc {
  margin: 0;
  line-height: 1.75;
  color: #6b7280;
}

.scenario-list {
  display: grid;
  gap: 16px;
}

.scenario-item {
  padding: 14px 16px;
  border-radius: 16px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
}

@media (max-width: 900px) {
  .hero-content {
    grid-template-columns: 1fr;
  }
}
</style>
