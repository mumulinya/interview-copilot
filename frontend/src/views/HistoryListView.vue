<template>
  <PageContainer>
    <PageIntro title="历史记录" subtitle="查看历次模拟面试的成绩、模式与复盘摘要，帮助你建立长期训练闭环。">
      <template #extra>
        <el-button type="primary" @click="$router.push('/setup')">开始新的面试</el-button>
      </template>
    </PageIntro>

    <el-row :gutter="20">
      <el-col :xs="24" :md="8" v-for="item in summaryCards" :key="item.label">
        <el-card class="soft-card summary-card" shadow="never">
          <div class="muted">{{ item.label }}</div>
          <div class="metric-value">{{ item.value }}</div>
          <div class="muted">{{ item.tip }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="soft-card table-card" shadow="never">
      <template #header>
        <div class="header-row">
          <div>
            <div class="card-title">历史场次列表</div>
            <div class="muted">当前表格已经接入真实历史列表接口。</div>
          </div>
          <el-button :loading="store.historyLoading" @click="loadHistoryRecords">刷新</el-button>
        </div>
      </template>

      <el-alert v-if="loadFailed" class="list-alert" type="error" :closable="false" show-icon title="历史记录加载失败，请检查后端服务后重试。" />

      <el-table v-if="rows.length" v-loading="store.historyLoading" :data="rows" style="width: 100%">
        <el-table-column prop="sessionId" label="会话 ID" width="110" />
        <el-table-column label="岗位">
          <template #default="scope">{{ getJobTypeLabel(scope.row.jobType) }}</template>
        </el-table-column>
        <el-table-column label="模式">
          <template #default="scope">{{ getInterviewModeLabel(scope.row.interviewMode) }}</template>
        </el-table-column>
        <el-table-column label="难度">
          <template #default="scope">{{ getDifficultyLabel(scope.row.difficulty) }}</template>
        </el-table-column>
        <el-table-column label="评分" width="100">
          <template #default="scope">
            <el-tag :type="scoreTagType(scope.row.overallScore)" effect="light">{{ scope.row.overallScore }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="110" />
        <el-table-column prop="createdAt" label="时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button link type="primary" @click="$router.push(`/history/${scope.row.sessionId}`)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-else-if="!store.historyLoading" description="还没有历史记录，先去开始一场新的模拟面试吧。">
        <el-button type="primary" @click="$router.push('/setup')">开始面试</el-button>
      </el-empty>
    </el-card>
  </PageContainer>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageContainer from '../components/PageContainer.vue'
import PageIntro from '../components/PageIntro.vue'
import { getDifficultyLabel, getInterviewModeLabel, getJobTypeLabel } from '../mock/interview'
import { useInterviewStore } from '../stores/interview'

const store = useInterviewStore()
const rows = computed(() => store.historyRecords)
const loadFailed = ref(false)

const averageScore = computed(() => {
  if (!rows.value.length) return 0
  return Math.round(rows.value.reduce((sum, item) => sum + item.overallScore, 0) / rows.value.length)
})

const summaryCards = computed(() => [
  { label: '累计训练场次', value: rows.value.length, tip: '持续沉淀历史记录，方便后续对比成长。' },
  { label: '平均得分', value: `${averageScore.value}`, tip: '当前整体表现稳定，适合继续刷项目深挖。' },
  { label: '最近训练频率', value: rows.value.length ? '已有历史数据' : '暂无记录', tip: '保持连续训练，提升回答稳定性。' }
])

const scoreTagType = (score: number) => {
  if (score >= 85) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 70) return 'warning'
  return 'danger'
}

const loadHistoryRecords = async () => {
  loadFailed.value = false
  try {
    await store.loadHistory(1)
  } catch (error) {
    console.error(error)
    loadFailed.value = true
    ElMessage.error('加载历史记录失败，请检查后端服务')
  }
}

onMounted(() => {
  loadHistoryRecords()
})
</script>

<style scoped>
.summary-card {
  margin-bottom: 20px;
}

.table-card {
  margin-top: 4px;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.card-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}
</style>
