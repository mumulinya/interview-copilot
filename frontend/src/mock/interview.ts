import type { HistoryRecord, InterviewReport } from '../types/interview'

export const jobTypeOptions = [
  { label: 'Java 后端', value: 'JAVA_BACKEND' },
  { label: '前端开发', value: 'FRONTEND' },
  { label: '测试开发', value: 'TEST' },
  { label: '通用技术岗', value: 'GENERAL_TECH' }
]

export const interviewModeOptions = [
  { label: '自我介绍', value: 'SELF_INTRO' },
  { label: '项目深挖', value: 'PROJECT_DEEP_DIVE' },
  { label: '综合模拟', value: 'FULL_SIMULATION' }
]

export const difficultyOptions = [
  { label: '初级', value: 'EASY' },
  { label: '中级', value: 'MEDIUM' },
  { label: '高级', value: 'HARD' }
]

export const getJobTypeLabel = (value: string) =>
  jobTypeOptions.find((item) => item.value === value)?.label ?? value

export const getInterviewModeLabel = (value: string) =>
  interviewModeOptions.find((item) => item.value === value)?.label ?? value

export const getDifficultyLabel = (value: string) =>
  difficultyOptions.find((item) => item.value === value)?.label ?? value

export const getStatusLabel = (value: string) => {
  const statusMap: Record<string, string> = {
    INIT: '未开始',
    IN_PROGRESS: '进行中',
    FINISHED: '已结束'
  }
  return statusMap[value] ?? value
}

const openingQuestions: Record<string, string> = {
  SELF_INTRO: '请先做一个 1 分钟左右的自我介绍，并突出你最有代表性的项目经历。',
  PROJECT_DEEP_DIVE: '请你挑一个最有代表性的项目，按背景、目标、职责和结果完整介绍一下。',
  FULL_SIMULATION: '我们从正式面试开始。先简单介绍一下你自己，并讲讲你最近做过的一个项目。'
}

const followUps: Record<string, string[]> = {
  SELF_INTRO: [
    '如果让我继续追问，你觉得你刚才介绍里最能体现个人能力的点是什么？',
    '你提到的优势里，哪一个是通过真实项目验证过的？请给我一个具体例子。',
    '如果面试官只允许你再补充一句，你最想让他记住你什么？'
  ],
  PROJECT_DEEP_DIVE: [
    '你刚才讲了项目背景，那这个项目当时最核心的业务难点是什么？',
    '如果继续深挖，你负责的模块为什么要这样设计？有没有做过方案权衡？',
    '如果线上流量突然翻倍，你现在这套方案最先可能出现的瓶颈在哪里？',
    '这个项目里有没有你亲自推动过的优化点？请讲一下数据上的变化。'
  ],
  FULL_SIMULATION: [
    '除了项目描述本身，我还想知道你在团队协作中承担了什么角色？',
    '如果我让你复盘这次项目经历，你觉得最值得展开讲的技术挑战是什么？',
    '那我们换个角度，如果让你重新做一遍这个项目，你会优先改哪一部分设计？'
  ]
}

export const getOpeningQuestion = (mode: string) =>
  openingQuestions[mode] ?? openingQuestions.FULL_SIMULATION

export const getFollowUpQuestion = (mode: string, answeredRounds: number) => {
  const pool = followUps[mode] ?? followUps.FULL_SIMULATION
  return pool[(answeredRounds - 1) % pool.length]
}

export const mockReport: InterviewReport = {
  overallScore: 82,
  summary: '整体表达流畅，项目主线比较清晰，能够抓住重点介绍背景和职责，但在技术细节、数据量化和设计权衡方面还有进一步提升空间。',
  strengths: [
    '表达自然，结构相对清晰',
    '项目主线明确，能快速讲清业务背景',
    '回答节奏稳定，适合继续做项目深挖训练'
  ],
  weaknesses: [
    '细节深度仍偏浅，缺少底层原理与设计取舍',
    '部分回答缺少数据支撑，例如优化前后指标',
    '对性能与异常场景的预案描述还不够完整'
  ],
  suggestions: [
    '补充项目中你亲自负责的关键模块、具体改动和结果',
    '每个亮点都尽量带上量化指标，例如耗时、QPS、命中率',
    '准备 2~3 个“为什么这么设计”的标准回答，增强深挖抗压能力'
  ],
  metrics: [
    { label: '表达能力', score: 86, comment: '能自然展开，不容易卡壳' },
    { label: '逻辑结构', score: 81, comment: '主线清楚，但层次还能更紧凑' },
    { label: '技术深度', score: 78, comment: '需要补足原理和权衡细节' },
    { label: '项目掌控感', score: 83, comment: '有主导感，但亮点需要更量化' }
  ]
}

export const mockHistory: HistoryRecord[] = [
  {
    sessionId: 1001,
    jobType: 'JAVA_BACKEND',
    interviewMode: 'PROJECT_DEEP_DIVE',
    difficulty: 'MEDIUM',
    overallScore: 82,
    createdAt: '2026-03-25 10:00:00',
    duration: '18 分钟',
    highlights: ['项目主线清晰', '表达稳定', '适合继续做深挖训练']
  },
  {
    sessionId: 1002,
    jobType: 'GENERAL_TECH',
    interviewMode: 'FULL_SIMULATION',
    difficulty: 'MEDIUM',
    overallScore: 79,
    createdAt: '2026-03-24 21:10:00',
    duration: '22 分钟',
    highlights: ['综合表现均衡', '回答节奏不错', '场景题要继续加强']
  },
  {
    sessionId: 1003,
    jobType: 'FRONTEND',
    interviewMode: 'SELF_INTRO',
    difficulty: 'EASY',
    overallScore: 85,
    createdAt: '2026-03-23 19:30:00',
    duration: '11 分钟',
    highlights: ['开场状态好', '自我介绍简洁', '感染力强']
  }
]
