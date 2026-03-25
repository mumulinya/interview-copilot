<template>
  <PageContainer>
    <PageIntro title="面试复盘报告" subtitle="这页已经接入真实报告接口：总分、维度评分、亮点、不足和建议都来自后端返回。">
      <template #extra>
        <el-button @click="$router.push('/history')">查看历史记录</el-button>
        <el-button type="primary" @click="$router.push('/setup')">再来一场模拟</el-button>
      </template>
    </PageIntro>

    <el-skeleton :loading="store.reportLoading" animated>
      <template #template>
        <el-card class="soft-card"><el-skeleton :rows="10" animated /></el-card>
      </template>

      <template #default>
        <div v-if="loadFailed" class="state-block soft-card">
          <el-result icon="error" title="报告加载失败" sub-title="请确认后端服务可用，或者稍后重试。">
            <template #extra>
              <el-button type="primary" @click="loadCurrentReport">重新加载</el-button>
              <el-button @click="$router.push('/history')">去历史记录页</el-button>
            </template>
          </el-result>
        </div>
        <el-row v-else-if="report.summary" :gutter="20">
          <el-col :xs="24" :lg="8">
            <el-card class="soft-card summary-card" shadow="never">
              <div class="muted">综合评分</div>
              <div class="score">{{ report.overallScore }}</div>
              <div class="muted score-desc">当前更适合继续强化项目深挖、指标量化和设计取舍表达。</div>
              <el-divider />
              <div class="next-focus">
                <div class="focus-title">下一轮建议重点</div>
                <ul>
                  <li v-for="item in report.suggestions.slice(0, 3)" :key="item">{{ item }}</li>
                </ul>
              </div>
            </el-card>
          </el-col>

          <el-col :xs="24" :lg="16">
            <el-card class="soft-card" shadow="never">
              <template #header>
                <div class="card-title">本次面试复盘</div>
              </template>
              <p class="summary-text">{{ report.summary || '暂无复盘摘要' }}</p>

              <el-row :gutter="16" class="metric-section">
                <el-col :xs="24" :sm="12" v-for="metric in report.metrics" :key="metric.label">
                  <el-card class="metric-card" shadow="never">
                    <div class="metric-head">
                      <span>{{ metric.label }}</span>
                      <strong>{{ metric.score }}</strong>
                    </div>
                    <el-progress :percentage="metric.score" :show-text="false" :stroke-width="10" />
                    <p class="muted">{{ metric.comment }}</p>
                  </el-card>
                </el-col>
              </el-row>

              <el-row :gutter="16">
                <el-col :xs="24" :md="8">
                  <div class="report-block">
                    <div class="block-title">亮点</div>
                    <el-tag v-for="item in report.strengths" :key="item" class="block-tag" type="success" effect="light">{{ item }}</el-tag>
                  </div>
                </el-col>
                <el-col :xs="24" :md="8">
                  <div class="report-block">
                    <div class="block-title">不足</div>
                    <el-tag v-for="item in report.weaknesses" :key="item" class="block-tag" type="danger" effect="light">{{ item }}</el-tag>
                  </div>
                </el-col>
                <el-col :xs="24" :md="8">
                  <div class="report-block">
                    <div class="block-title">建议</div>
                    <el-tag v-for="item in report.suggestions" :key="item" class="block-tag" type="warning" effect="light">{{ item }}</el-tag>
                  </div>
                </el-col>
              </el-row>
            </el-card>
          </el-col>
        </el-row>
        <div v-else class="state-block soft-card">
          <el-result icon="info" title="暂无报告数据" sub-title="当前会话还没有生成复盘报告。">
            <template #extra>
              <el-button type="primary" @click="loadCurrentReport">重新获取</el-button>
              <el-button @click="$router.push('/setup')">去开始新面试</el-button>
            </template>
          </el-result>
        </div>
      </template>
    </el-skeleton>
  </PageContainer>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute } from 'vue-router'
import PageContainer from '../components/PageContainer.vue'
import PageIntro from '../components/PageIntro.vue'
import { useInterviewStore } from '../stores/interview'

const route = useRoute()
const store = useInterviewStore()
const sessionId = Number(route.params.sessionId)
const loadFailed = ref(false)

const report = computed(() => store.report)

const loadCurrentReport = async () => {
  loadFailed.value = false
  try {
    await store.loadReport(sessionId)
  } catch (error) {
    console.error(error)
    loadFailed.value = true
    ElMessage.error('加载复盘报告失败，请检查后端服务')
  }
}

onMounted(() => {
  loadCurrentReport()
})
</script>

<style scoped>
.card-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}

.summary-card {
  padding: 12px 8px;
}

.state-block {
  min-height: 320px;
  display: grid;
  place-items: center;
  padding: 12px;
}

.score {
  margin-top: 10px;
  font-size: 64px;
  line-height: 1;
  font-weight: 800;
  color: #2563eb;
}

.score-desc,
.summary-text {
  line-height: 1.8;
}

.next-focus ul {
  margin: 10px 0 0;
  padding-left: 18px;
  color: #6b7280;
  line-height: 1.8;
}

.focus-title {
  font-weight: 700;
  color: #111827;
}

.metric-section {
  margin: 18px 0 10px;
}

.metric-card {
  border-radius: 16px;
  margin-bottom: 16px;
  border: 1px solid #e5e7eb;
}

.metric-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-weight: 700;
}

.report-block {
  margin-top: 10px;
}

.block-title {
  margin-bottom: 12px;
  font-weight: 700;
  color: #111827;
}

.block-tag {
  margin: 0 8px 8px 0;
  white-space: normal;
  height: auto;
  line-height: 1.6;
  padding: 8px 10px;
}
</style>
