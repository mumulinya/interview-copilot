export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface InterviewSetupForm {
  jobType: string
  interviewMode: string
  difficulty: string
  totalRounds: number
}

export interface InterviewSession {
  sessionId: number
  status: string
}

export interface InterviewMessage {
  id?: number
  role: 'AI' | 'USER'
  content: string
  roundNo: number
  createdAt?: string
}

export interface InterviewQuestionResponse {
  roundNo: number
  question: string
  finished: boolean
}

export interface FinishInterviewResponse {
  sessionId: number
  finished: boolean
}

export interface InterviewMetric {
  label: string
  score: number
  comment: string
}

export interface InterviewReport {
  overallScore: number
  summary: string
  strengths: string[]
  weaknesses: string[]
  suggestions: string[]
  metrics: InterviewMetric[]
}

export interface HistoryRecord {
  sessionId: number
  jobType: string
  interviewMode: string
  difficulty: string
  overallScore: number
  createdAt: string
  duration: string
  highlights: string[]
}

export interface HistorySessionInfo {
  sessionId: number
  jobType: string
  interviewMode: string
  difficulty: string
  status: string
  overallScore: number
  duration: string
  createdAt: string
}

export interface HistoryDetail {
  sessionInfo: HistorySessionInfo
  messages: InterviewMessage[]
  report: InterviewReport
}
