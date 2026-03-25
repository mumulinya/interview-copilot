import { defineStore } from 'pinia'
import {
  createSession,
  fetchHistory,
  fetchHistoryDetail,
  fetchReport,
  finishInterview as finishInterviewApi,
  replyInterview,
  startSession
} from '../api/interview'
import type { HistoryDetail, HistoryRecord, InterviewMessage, InterviewReport, InterviewSetupForm } from '../types/interview'

const emptyReport: InterviewReport = {
  overallScore: 0,
  summary: '',
  strengths: [],
  weaknesses: [],
  suggestions: [],
  metrics: []
}

export const useInterviewStore = defineStore('interview', {
  state: () => ({
    sessionId: 0,
    status: 'INIT',
    setup: {
      jobType: 'JAVA_BACKEND',
      interviewMode: 'PROJECT_DEEP_DIVE',
      difficulty: 'MEDIUM',
      totalRounds: 5
    } as InterviewSetupForm,
    messages: [] as InterviewMessage[],
    report: emptyReport as InterviewReport,
    historyRecords: [] as HistoryRecord[],
    historyDetail: null as HistoryDetail | null,
    loading: false,
    historyLoading: false,
    reportLoading: false,
    errorMessage: ''
  }),
  getters: {
    answeredRounds: (state) => state.messages.filter((item) => item.role === 'USER').length,
    progressPercent(): number {
      return Math.min(100, Math.round((this.answeredRounds / this.setup.totalRounds) * 100))
    }
  },
  actions: {
    setSession(id: number, status: string) {
      this.sessionId = id
      this.status = status
    },
    setSetup(form: InterviewSetupForm) {
      this.setup = form
    },
    clearError() {
      this.errorMessage = ''
    },
    addMessage(message: InterviewMessage) {
      this.messages.push(message)
    },
    reset() {
      this.sessionId = 0
      this.status = 'INIT'
      this.messages = []
      this.report = { ...emptyReport }
      this.historyDetail = null
    },
    async bootstrapSession() {
      this.loading = true
      this.clearError()
      try {
        const { data } = await createSession(this.setup)
        this.sessionId = data.data.sessionId
        this.status = data.data.status
        this.messages = []
        this.report = { ...emptyReport }
        this.historyDetail = null
        return this.sessionId
      } catch (error) {
        this.errorMessage = '创建面试会话失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async startCurrentSession() {
      if (!this.sessionId) return null
      if (this.messages.length) return this.messages[0]

      this.loading = true
      this.clearError()
      try {
        const { data } = await startSession(this.sessionId)
        const firstMessage: InterviewMessage = {
          role: 'AI',
          content: data.data.question,
          roundNo: data.data.roundNo,
          createdAt: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        }
        this.messages = [firstMessage]
        this.status = data.data.finished ? 'FINISHED' : 'IN_PROGRESS'
        return firstMessage
      } catch (error) {
        this.errorMessage = '初始化面试失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async submitAnswer(answer: string) {
      if (!this.sessionId) {
        throw new Error('当前没有可用的面试会话')
      }

      this.loading = true
      this.clearError()
      const answerRound = this.answeredRounds + 1
      const userMessage: InterviewMessage = {
        role: 'USER',
        content: answer,
        roundNo: answerRound,
        createdAt: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
      }

      this.addMessage(userMessage)

      try {
        const { data } = await replyInterview(this.sessionId, answer)
        const payload = data.data

        this.status = payload.finished ? 'FINISHED' : 'IN_PROGRESS'
        this.addMessage({
          role: 'AI',
          content: payload.question,
          roundNo: payload.roundNo,
          createdAt: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        })

        return payload
      } catch (error) {
        this.messages = this.messages.filter((message) => message !== userMessage)
        this.errorMessage = '提交回答失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async finishCurrentInterview() {
      if (!this.sessionId) return null
      this.loading = true
      this.clearError()
      try {
        const { data } = await finishInterviewApi(this.sessionId)
        this.status = data.data.finished ? 'FINISHED' : this.status
        return data.data
      } catch (error) {
        this.errorMessage = '结束面试失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async loadReport(sessionId?: number) {
      const targetSessionId = sessionId ?? this.sessionId
      if (!targetSessionId) return null
      this.reportLoading = true
      this.clearError()
      try {
        const { data } = await fetchReport(targetSessionId)
        this.report = data.data
        return this.report
      } catch (error) {
        this.errorMessage = '加载复盘报告失败'
        throw error
      } finally {
        this.reportLoading = false
      }
    },
    async loadHistory(userId = 1) {
      this.historyLoading = true
      this.clearError()
      try {
        const { data } = await fetchHistory(userId)
        this.historyRecords = data.data
        return this.historyRecords
      } catch (error) {
        this.errorMessage = '加载历史记录失败'
        throw error
      } finally {
        this.historyLoading = false
      }
    },
    async loadHistoryDetail(sessionId: number) {
      this.historyLoading = true
      this.clearError()
      try {
        const { data } = await fetchHistoryDetail(sessionId)
        this.historyDetail = data.data
        return this.historyDetail
      } catch (error) {
        this.errorMessage = '加载历史详情失败'
        throw error
      } finally {
        this.historyLoading = false
      }
    }
  }
})
