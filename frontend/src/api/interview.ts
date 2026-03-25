import axios from 'axios'
import type {
  ApiResponse,
  FinishInterviewResponse,
  HistoryDetail,
  HistoryRecord,
  InterviewQuestionResponse,
  InterviewReport,
  InterviewSession,
  InterviewSetupForm
} from '../types/interview'

const http = axios.create({
  baseURL: '/api',
  timeout: 60000
})

export const createSession = (data: InterviewSetupForm) =>
  http.post<ApiResponse<InterviewSession>>('/interview/session/create', {
    userId: 1,
    ...data
  })

export const startSession = (sessionId: number) =>
  http.post<ApiResponse<InterviewQuestionResponse>>(`/interview/session/${sessionId}/start`)

export const replyInterview = (sessionId: number, answer: string) =>
  http.post<ApiResponse<InterviewQuestionResponse>>(`/interview/session/${sessionId}/reply`, { answer })

export const finishInterview = (sessionId: number) =>
  http.post<ApiResponse<FinishInterviewResponse>>(`/interview/session/${sessionId}/finish`)

export const fetchReport = (sessionId: number) =>
  http.get<ApiResponse<InterviewReport>>(`/interview/session/${sessionId}/report`)

export const fetchHistory = (userId = 1) =>
  http.get<ApiResponse<HistoryRecord[]>>(`/interview/history/list?userId=${userId}`)

export const fetchHistoryDetail = (sessionId: number) =>
  http.get<ApiResponse<HistoryDetail>>(`/interview/history/${sessionId}`)
