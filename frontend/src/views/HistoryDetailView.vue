<template>
  <PageContainer>
    <PageIntro title="单次面试详情" subtitle="这一页已接入真实历史详情接口，可回看问答时间线、评分与复盘摘要。">
      <template #extra>
        <el-button @click="$router.push('/history')">返回历史记录</el-button>
        <el-button type="primary" @click="$router.push('/setup')">再来一场</el-button>
      </template>
    </PageIntro>

    <el-skeleton :loading="store.historyLoading" animated>
      <template #template>
        <el-card class="soft-card"><el-skeleton :rows="12" animated /></el-card>
      </template>

      <template #default>
        <div v-if="loadFailed" class="state-block soft-card">
          <el-result icon="error" title="历史详情加载失败" sub-title="请确认后端服务可用，或者稍后重试。">
            <template #extra>
              <el-button type="primary" @click="loadHistoryDetail">重新加载</el-button>
              <el-button @click="$router.push('/history')">去历史列表页</el-button>
            </template>
          </el-result>
        </div>
        <el-row v-else-if="detail" :gutter="20">
          <el-col :xs="24" :lg="7">
            <el-card class="soft-card detail-side" shadow="never">
              <template #header>
                <div class="card-title">基础信息</div>
              </template>
              <div class="info-item"><span>会话 ID</span><strong>{{ detail.sessionInfo.sessionId }}</strong></div>
              <div class="info-item"><span>岗位</span><strong>{{ getJobTypeLabel(detail.sessionInfo.jobType) }}</strong></div>
              <div class="info-item"><span>模式</span><strong>{{ getInterviewModeLabel(detail.sessionInfo.interviewMode) }}</strong></div>
              <div class="info-item"><span>难度</span><strong>{{ getDifficultyLabel(detail.sessionInfo.difficulty) }}</strong></div>
              <div class="info-item"><span>状态</span><strong>{{ detail.sessionInfo.status }}</strong></div>
              <div class="info-item"><span>评分</span><strong>{{ detail.sessionInfo.overallScore }}</strong></div>
              <div class="info-item"><span>时长</span><strong>{{ detail.sessionInfo.duration }}</strong></div>
              <div class="info-item"><span>时间</span><strong>{{ detail.sessionInfo.createdAt }}</strong></div>

              <el-divider />

              <div class="block-title">本次亮点</div>
              <el-tag v-for="item in detail.report.strengths" :key="item" class="tag-item" type="success" effect="light">{{ item }}</el-tag>
            </el-card>
          </el-col>

          <el-col :xs="24" :lg="17">
            <el-card class="soft-card" shadow="never">
              <template #header>
                <div class="card-title">问答时间线</div>
              </template>
              <el-timeline>
                <el-timeline-item
                  v-for="(message, index) in detail.messages"
                  :key="`${message.role}-${index}-${message.roundNo}`"
                  :timestamp="`Round ${message.roundNo}${message.role === 'USER' ? ' - 回答' : ''}`"
                  placement="top"
                >
                  {{ message.role === 'AI' ? 'AI：' : '用户：' }}{{ message.content }}
                </el-timeline-item>
              </el-timeline>
            </el-card>

            <el-card class="soft-card report-card" shadow="never">
              <template #header>
                <div class="card-title">复盘摘要</div>
              </template>
              <p class="muted report-text">{{ detail.report.summary }}</p>
              <el-row :gutter="16">
                <el-col :xs="24" :sm="12" v-for="metric in detail.report.metrics" :key="metric.label">
                  <el-card class="metric-card" shadow="never">
                    <div class="metric-head">
                      <span>{{ metric.label }}</span>
                      <strong>{{ metric.score }}</strong>
                    </div>
                    <el-progress :percentage="metric.score" :show-text="false" />
                  </el-card>
                </el-col>
              </el-row>
            </el-card>
          </el-col>
        </el-row>
        <div v-else class="state-block soft-card">
          <el-result icon="info" title="暂无历史详情" sub-title="当前会话还没有完整的问答记录和复盘报告。">
            <template #extra>
              <el-button type="primary" @click="loadHistoryDetail">重新获取</el-button>
              <el-button @click="$router.push('/history')">去历史列表</el-button>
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
import { getDifficultyLabel, getInterviewModeLabel, getJobTypeLabel } from '../mock/interview'
import { useInterviewStore } from '../stores/interview'

const route = useRoute()
const store = useInterviewStore()
const sessionId = Number(route.params.sessionId)
const loadFailed = ref(false)
const detail = computed(() => store.historyDetail)

const loadHistoryDetail = async () => {
  loadFailed.value = false
  try {
    await store.loadHistoryDetail(sessionId)
  } catch (error) {
    console.error(error)
    loadFailed.value = true
    ElMessage.error('加载历史详情失败，请检查后端服务')
  }
}

onMounted(() => {
  loadHistoryDetail()
})
</script>

<style scoped>
.card-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}

.detail-side,
.report-card {
  margin-bottom: 20px;
}

.state-block {
  min-height: 320px;
  display: grid;
  place-items: center;
  padding: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.block-title {
  font-weight: 700;
  color: #111827;
  margin-bottom: 10px;
}

.tag-item {
  margin: 0 8px 8px 0;
}

.report-text {
  line-height: 1.8;
}

.metric-card {
  border-radius: 16px;
  margin-bottom: 16px;
  border: 1px solid #e5e7eb;
}

.metric-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}
</style>
