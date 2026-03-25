<template>
  <PageContainer>
    <PageIntro title="模拟面试进行中" subtitle="当前已切到真实后端接口：创建会话、首轮问题、追问推进和结束面试都会调用后端。">
      <template #extra>
        <el-tag type="primary" effect="light">Session #{{ store.sessionId || 'Preview' }}</el-tag>
        <el-tag :type="store.status === 'FINISHED' ? 'success' : 'warning'" effect="light">
          {{ getStatusLabel(store.status) }}
        </el-tag>
      </template>
    </PageIntro>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="6">
        <el-card class="soft-card side-panel" shadow="never">
          <template #header>
            <div class="card-title">本场面试信息</div>
          </template>

          <div class="info-item">
            <span class="label">岗位</span>
            <strong>{{ getJobTypeLabel(store.setup.jobType) }}</strong>
          </div>
          <div class="info-item">
            <span class="label">模式</span>
            <strong>{{ getInterviewModeLabel(store.setup.interviewMode) }}</strong>
          </div>
          <div class="info-item">
            <span class="label">难度</span>
            <strong>{{ getDifficultyLabel(store.setup.difficulty) }}</strong>
          </div>
          <div class="info-item">
            <span class="label">当前进度</span>
            <strong>{{ store.answeredRounds }}/{{ store.setup.totalRounds }}</strong>
          </div>
          <div class="info-item">
            <span class="label">剩余轮次</span>
            <strong>{{ remainingRounds }}</strong>
          </div>

          <el-divider />

          <div class="muted">当前训练进度</div>
          <el-progress :percentage="store.progressPercent" :stroke-width="10" status="success" />

          <el-alert class="prototype-alert" type="success" :closable="false" show-icon title="当前页面已经接入真实后端接口。" />

          <el-divider />

          <div class="tips-title">答题提示</div>
          <ul class="tips-list">
            <li>尽量说清背景、职责、方案和结果。</li>
            <li>如果讲优化，请补充优化前后变化。</li>
            <li>回答不必太长，但一定要有重点。</li>
          </ul>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="18">
        <el-card class="soft-card chat-card" shadow="never">
          <template #header>
            <div class="header-row">
              <div>
                <div class="card-title">模拟面试对话</div>
                <div class="muted">你可以像真实面试一样逐轮回答，系统会自动推进追问。</div>
              </div>
              <div class="header-tags">
                <el-tag effect="plain">真实接口</el-tag>
                <el-tag effect="plain">动态追问</el-tag>
                <el-tag effect="plain">结构化复盘</el-tag>
              </div>
            </div>
          </template>

          <div v-if="loadFailed" class="state-block">
            <el-result icon="error" title="初始化失败" sub-title="首轮问题加载失败，请确认后端服务正常后重试。">
              <template #extra>
                <el-button type="primary" @click="ensureSessionReady">重新加载</el-button>
                <el-button @click="$router.push('/setup')">返回配置页</el-button>
              </template>
            </el-result>
          </div>

          <div v-else ref="messagePanelRef" class="message-panel">
            <el-empty v-if="!store.messages.length && !initializing" description="正在准备第一轮问题..." />
            <template v-else>
              <div class="welcome-banner">
                建议先从“项目背景 / 你负责什么 / 做了什么 / 结果如何”这四件事展开回答。
              </div>
              <div v-for="(msg, index) in store.messages" :key="index" :class="['bubble-row', msg.role === 'USER' ? 'is-user' : 'is-ai']">
                <div class="bubble-meta">
                  <span>{{ msg.role === 'AI' ? 'AI 面试官' : '我的回答' }}</span>
                  <span>{{ msg.createdAt || '--:--' }}</span>
                </div>
                <div :class="['bubble', msg.role === 'USER' ? 'bubble-user' : 'bubble-ai']">
                  <div class="bubble-round">第 {{ msg.roundNo }} 轮</div>
                  <div>{{ msg.content }}</div>
                </div>
              </div>
            </template>
          </div>

          <div class="quick-prompts">
            <span class="quick-label">快捷思路：</span>
            <el-tag v-for="tip in quickPrompts" :key="tip" class="quick-tag" effect="plain" @click="appendPrompt(tip)">
              {{ tip }}
            </el-tag>
          </div>

          <el-input
            v-model="answer"
            type="textarea"
            :rows="5"
            maxlength="1000"
            show-word-limit
            :disabled="store.status === 'FINISHED' || store.loading"
            placeholder="请输入你的回答，例如：我负责的是后端接口设计与缓存优化，主要解决高并发下的查询性能问题……"
            @keydown.ctrl.enter.prevent="sendAnswer"
          />

          <div class="footer-row">
            <div class="muted">支持 Ctrl + Enter 快速发送。建议尽量结合真实项目经验回答，这样后续追问会更接近真实面试。</div>
            <div class="footer-actions">
              <el-button :disabled="store.loading" @click="restartInterview">重新开始</el-button>
              <el-button :disabled="store.loading || store.status === 'FINISHED'" @click="handleFinishInterview">结束面试</el-button>
              <el-button type="primary" :loading="store.loading" :disabled="!canSend" @click="sendAnswer">发送回答</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </PageContainer>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import PageContainer from '../components/PageContainer.vue'
import PageIntro from '../components/PageIntro.vue'
import { getDifficultyLabel, getInterviewModeLabel, getJobTypeLabel, getStatusLabel } from '../mock/interview'
import { useInterviewStore } from '../stores/interview'

const route = useRoute()
const router = useRouter()
const store = useInterviewStore()
const answer = ref('')
const initializing = ref(false)
const loadFailed = ref(false)
const messagePanelRef = ref<HTMLElement | null>(null)

const quickPrompts = ['背景是什么', '我负责哪块', '遇到了什么难点', '怎么优化的', '结果如何']

const remainingRounds = computed(() => Math.max(store.setup.totalRounds - store.answeredRounds, 0))
const canSend = computed(() => !!answer.value.trim() && store.status !== 'FINISHED' && !store.loading)

const scrollToBottom = async () => {
  await nextTick()
  if (messagePanelRef.value) {
    messagePanelRef.value.scrollTop = messagePanelRef.value.scrollHeight
  }
}

watch(() => store.messages.length, scrollToBottom)

const ensureSessionReady = async () => {
  const routeSessionId = Number(route.params.sessionId)
  if (routeSessionId && routeSessionId !== store.sessionId) {
    store.sessionId = routeSessionId
    store.messages = []
    store.status = 'IN_PROGRESS'
  }

  if (!store.sessionId) {
    router.replace('/setup')
    return
  }

  initializing.value = true
  loadFailed.value = false
  try {
    await store.startCurrentSession()
    await scrollToBottom()
  } catch (error) {
    console.error(error)
    loadFailed.value = true
    ElMessage.error('初始化面试失败，请确认后端服务正常')
  } finally {
    initializing.value = false
  }
}

onMounted(() => {
  ensureSessionReady()
})

const appendPrompt = (tip: string) => {
  answer.value = answer.value ? `${answer.value}；${tip}` : tip
}

const sendAnswer = async () => {
  if (!canSend.value) return
  try {
    const result = await store.submitAnswer(answer.value.trim())
    answer.value = ''
    if (result.finished) {
      router.push(`/report/${store.sessionId || 1}`)
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('提交回答失败，请稍后重试')
  }
}

const handleFinishInterview = async () => {
  try {
    await store.finishCurrentInterview()
    router.push(`/report/${store.sessionId || 1}`)
  } catch (error) {
    console.error(error)
    ElMessage.error('结束面试失败，请稍后重试')
  }
}

const restartInterview = async () => {
  answer.value = ''
  store.messages = []
  store.status = 'INIT'
  try {
    await store.bootstrapSession()
    await store.startCurrentSession()
  } catch (error) {
    console.error(error)
    ElMessage.error('重新开始失败，请检查后端服务')
  }
}
</script>

<style scoped>
.card-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}

.side-panel,
.chat-card {
  height: calc(100vh - 190px);
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  color: #374151;
}

.label {
  color: #6b7280;
}

.prototype-alert {
  margin-top: 16px;
}

.tips-title {
  font-weight: 700;
  color: #111827;
}

.tips-list {
  margin: 10px 0 0;
  padding-left: 18px;
  color: #6b7280;
  line-height: 1.8;
}

.header-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
}

.header-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.message-panel {
  height: calc(100% - 270px);
  min-height: 360px;
  overflow: auto;
  padding: 10px 4px 10px 0;
  margin-bottom: 16px;
}

.state-block {
  min-height: 360px;
  display: grid;
  place-items: center;
  margin-bottom: 16px;
}

.welcome-banner {
  margin-bottom: 16px;
  padding: 12px 14px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.08), rgba(124, 58, 237, 0.08));
  color: #475569;
  border: 1px solid rgba(99, 102, 241, 0.14);
}

.bubble-row {
  display: flex;
  flex-direction: column;
  margin-bottom: 16px;
}

.bubble-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 8px;
}

.bubble {
  max-width: 88%;
  border-radius: 18px;
  padding: 14px 16px;
  line-height: 1.8;
}

.bubble-round {
  font-size: 12px;
  margin-bottom: 4px;
  opacity: 0.8;
}

.is-user {
  align-items: flex-end;
}

.is-ai {
  align-items: flex-start;
}

.bubble-user {
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #fff;
  box-shadow: 0 14px 30px rgba(37, 99, 235, 0.22);
}

.bubble-ai {
  background: #f8fafc;
  color: #1f2937;
  border: 1px solid #e5e7eb;
}

.quick-prompts {
  margin-bottom: 12px;
}

.quick-label {
  font-size: 13px;
  color: #6b7280;
  margin-right: 6px;
}

.quick-tag {
  margin: 4px 8px 4px 0;
  cursor: pointer;
}

.footer-row {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
  margin-top: 16px;
}

.footer-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

@media (max-width: 1200px) {
  .side-panel,
  .chat-card {
    height: auto;
  }

  .message-panel {
    height: auto;
    min-height: 320px;
  }

  .footer-row,
  .header-row {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
