<template>
  <section class="intro soft-card">
    <div>
      <h1 class="title">{{ title }}</h1>
      <p class="subtitle">{{ subtitle }}</p>
    </div>
    <div v-if="$slots.extra" class="extra">
      <slot name="extra" />
    </div>
  </section>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  subtitle: string
}>()
</script>

<style scoped>
.intro {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding: 22px 24px;
  margin-bottom: 20px;
  background: rgba(255, 255, 255, 0.88);
}

.title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #111827;
}

.subtitle {
  margin: 8px 0 0;
  color: #6b7280;
  line-height: 1.8;
}

.extra {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .intro {
    flex-direction: column;
    align-items: flex-start;
  }

  .title {
    font-size: 24px;
  }
}
</style>
