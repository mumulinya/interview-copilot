import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
    { path: '/setup', name: 'setup', component: () => import('../views/InterviewSetupView.vue') },
    { path: '/chat/:sessionId?', name: 'chat', component: () => import('../views/InterviewChatView.vue') },
    { path: '/report/:sessionId', name: 'report', component: () => import('../views/InterviewReportView.vue') },
    { path: '/history', name: 'history', component: () => import('../views/HistoryListView.vue') },
    { path: '/history/:sessionId', name: 'history-detail', component: () => import('../views/HistoryDetailView.vue') }
  ]
})

export default router
