<template>
  <PageContainer>
    <el-row :gutter="20">
      <el-col :xs="24" :lg="15">
        <el-card class="soft-card" shadow="never">
          <template #header>
            <div>
              <div class="card-title">配置一场新的模拟面试</div>
              <div class="muted">选择岗位、模式、难度和轮次，开始你的 V1 训练流程。</div>
            </div>
          </template>

          <el-form :model="form" label-position="top" class="setup-form">
            <el-form-item label="岗位方向">
              <el-select v-model="form.jobType" size="large">
                <el-option v-for="item in jobTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>

            <el-form-item label="面试模式">
              <el-radio-group v-model="form.interviewMode" class="mode-group">
                <el-radio-button v-for="item in interviewModeOptions" :key="item.value" :label="item.value">
                  {{ item.label }}
                </el-radio-button>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="难度等级">
              <el-segmented v-model="form.difficulty" :options="difficultySegmentOptions" />
            </el-form-item>

            <el-form-item label="计划轮次">
              <el-slider v-model="form.totalRounds" :min="3" :max="12" show-input />
            </el-form-item>

            <div class="action-row">
              <el-button type="primary" size="large" :loading="submitting" @click="goNext">开始面试</el-button>
              <el-button size="large" @click="$router.push('/')">返回首页</el-button>
            </div>
          </el-form>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="9">
        <el-card class="soft-card side-card" shadow="never">
          <template #header>
            <div class="card-title">本次配置预览</div>
          </template>

          <div class="preview-block">
            <div class="preview-label">岗位方向</div>
            <div class="preview-value">{{ getJobTypeLabel(form.jobType) }}</div>
          </div>
          <div class="preview-block">
            <div class="preview-label">面试模式</div>
            <div class="preview-value">{{ getInterviewModeLabel(form.interviewMode) }}</div>
          </div>
          <div class="preview-block">
            <div class="preview-label">难度等级</div>
            <div class="preview-value">{{ getDifficultyLabel(form.difficulty) }}</div>
          </div>
          <div class="preview-block">
            <div class="preview-label">计划轮次</div>
            <div class="preview-value">{{ form.totalRounds }} 轮</div>
          </div>

          <el-divider />

          <div class="tips-box">
            <div class="tips-title">开始前小提示</div>
            <ul>
              <li>尽量按“背景 - 职责 - 难点 - 结果”来回答项目问题。</li>
              <li>每个亮点尽量带上指标或结果，比如响应时间、命中率、效率提升等。</li>
              <li>如果不知道如何展开，就先讲你的实际职责和做过的改动。</li>
            </ul>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </PageContainer>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import PageContainer from '../components/PageContainer.vue'
import { useInterviewStore } from '../stores/interview'
import {
  difficultyOptions,
  getDifficultyLabel,
  getInterviewModeLabel,
  getJobTypeLabel,
  interviewModeOptions,
  jobTypeOptions
} from '../mock/interview'

const router = useRouter()
const store = useInterviewStore()
const submitting = ref(false)

const form = reactive({
  jobType: store.setup.jobType,
  interviewMode: store.setup.interviewMode,
  difficulty: store.setup.difficulty,
  totalRounds: store.setup.totalRounds
})

const difficultySegmentOptions = computed(() =>
  difficultyOptions.map((item) => ({ label: item.label, value: item.value }))
)

const goNext = async () => {
  if (submitting.value) return
  submitting.value = true
  try {
    store.setSetup({ ...form })
    const sessionId = await store.bootstrapSession()
    router.push(`/chat/${sessionId}`)
  } catch (error) {
    console.error(error)
    ElMessage.error('创建面试会话失败，请检查后端服务是否启动')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.card-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}

.setup-form {
  margin-top: 8px;
}

.mode-group {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.action-row {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  flex-wrap: wrap;
}

.side-card {
  height: 100%;
}

.preview-block {
  padding: 14px 16px;
  border-radius: 16px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  margin-bottom: 12px;
}

.preview-label {
  font-size: 13px;
  color: #6b7280;
}

.preview-value {
  font-size: 18px;
  margin-top: 6px;
  font-weight: 700;
  color: #111827;
}

.tips-title {
  margin-bottom: 10px;
  font-weight: 700;
  color: #111827;
}

.tips-box ul {
  margin: 0;
  padding-left: 18px;
  color: #6b7280;
  line-height: 1.8;
}
</style>
