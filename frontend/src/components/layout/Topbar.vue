<template>
  <header class="h-16 flex items-center justify-between px-6 border-b border-white/10 bg-slate-800/20 backdrop-blur-xl">
    <!-- 左侧：页面标题 -->
    <div class="flex items-center gap-4">
      <h2 class="text-lg font-semibold text-slate-50">
        {{ currentRoute?.meta?.title || '仪表盘' }}
      </h2>
    </div>

    <!-- 右侧：状态信息 -->
    <div class="flex items-center gap-6">
      <!-- 系统状态 -->
      <div class="flex items-center gap-2">
        <span class="relative flex h-2.5 w-2.5">
          <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-status-success opacity-75"></span>
          <span class="relative inline-flex rounded-full h-2.5 w-2.5 bg-status-success"></span>
        </span>
        <span class="text-sm text-slate-400">系统在线</span>
      </div>

      <!-- 分隔线 -->
      <div class="w-px h-6 bg-white/10"></div>

      <!-- 服务器状态 -->
      <div class="flex items-center gap-2">
        <svg class="w-4 h-4 text-slate-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 12h14M5 12a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v4a2 2 0 01-2 2M5 12a2 2 0 00-2 2v4a2 2 0 002 2h14a2 2 0 002-2v-4a2 2 0 00-2-2m-2-4h.01M17 16h.01" />
        </svg>
        <span class="text-sm text-slate-400">GPU: 78%</span>
      </div>

      <!-- 分隔线 -->
      <div class="w-px h-6 bg-white/10"></div>

      <!-- 当前时间 -->
      <div class="flex items-center gap-2">
        <svg class="w-4 h-4 text-slate-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
        <span class="text-sm font-mono text-slate-300">{{ currentTime }}</span>
      </div>


    </div>
  </header>
</template>

<script setup>
import { ref, onMounted, computed, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const currentRoute = computed(() => route)

// 当前时间
const currentTime = ref('')

// 时间更新函数
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

let timer = null

// 生命周期钩子
onMounted(() => {
  // 设置时间更新
  updateTime()
  timer = setInterval(updateTime, 1000)
})

onBeforeUnmount(() => {
  // 清理定时器
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
/* 下拉菜单动画 */
.slide-fade-enter-active {
  transition: all 0.2s ease;
}

.slide-fade-leave-active {
  transition: all 0.15s ease;
}

.slide-fade-enter-from {
  opacity: 0;
  transform: translateY(-10px);
}

.slide-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>