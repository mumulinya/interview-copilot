<template>
  <div class="page-shell">
    <div class="page-inner">
      <header class="top-nav soft-card">
        <div class="brand" @click="router.push('/')">
          <div class="brand-mark">IC</div>
          <div>
            <div class="brand-name">Interview Copilot</div>
            <div class="brand-sub">AI 网页面试官 · V1 原型</div>
          </div>
        </div>

        <nav class="nav-actions">
          <el-button
            v-for="item in navItems"
            :key="item.path"
            :type="isActive(item.path) ? 'primary' : 'default'"
            :plain="!isActive(item.path)"
            round
            @click="router.push(item.path)"
          >
            {{ item.label }}
          </el-button>
        </nav>
      </header>

      <main class="content-area">
        <slot />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'

const router = useRouter()
const route = useRoute()

const navItems = [
  { label: '首页', path: '/' },
  { label: '开始面试', path: '/setup' },
  { label: '历史记录', path: '/history' }
]

const isActive = (path: string) => {
  if (path === '/') return route.path === '/'
  return route.path === path || route.path.startsWith(`${path}/`)
}
</script>

<style scoped>
.page-shell {
  min-height: 100vh;
  padding: 24px;
}

.page-inner {
  max-width: 1180px;
  margin: 0 auto;
}

.top-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding: 14px 18px;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(14px);
  position: sticky;
  top: 14px;
  z-index: 10;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.brand-mark {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  color: #fff;
  font-weight: 800;
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.25);
}

.brand-name {
  font-size: 16px;
  font-weight: 700;
  color: #111827;
}

.brand-sub {
  font-size: 12px;
  color: #6b7280;
}

.nav-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.content-area {
  margin-top: 22px;
}

@media (max-width: 768px) {
  .page-shell {
    padding: 14px;
  }

  .top-nav {
    position: static;
    flex-direction: column;
    align-items: flex-start;
  }

  .nav-actions {
    width: 100%;
  }
}
</style>
