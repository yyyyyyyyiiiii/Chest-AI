<template>
  <aside class="w-[260px] h-full flex flex-col bg-slate-800/30 backdrop-blur-xl border-r border-white/10">
    <!-- Logo 区域 -->
    <div class="p-6 border-b border-white/10">
      <div class="flex items-center gap-3">
        <!-- Logo 图标 -->
        <div class="w-10 h-10 rounded-xl bg-electric-blue/20 flex items-center justify-center">
          <svg class="w-6 h-6 text-electric-blue" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 12h-4l-3 9L9 3l-3 9H2" />
          </svg>
        </div>
        <div>
          <h1 class="text-lg font-bold text-slate-50">ChestAI</h1>
          <p class="text-xs text-slate-500">医学影像诊断</p>
        </div>
      </div>
    </div>

    <!-- 菜单列表 -->
    <nav class="flex-1 p-4 space-y-2">
      <router-link
        v-for="item in menuItems"
        :key="item.path"
        :to="item.path"
        custom
        v-slot="{ isActive, navigate }"
      >
        <div
          @click="navigate"
          :class="[
            'menu-item',
            isActive ? 'active' : ''
          ]"
        >
          <component :is="item.icon" class="w-5 h-5" />
          <span>{{ item.label }}</span>
          
          <!-- 角标 -->
          <span
            v-if="getBadge(item)"
            class="ml-auto px-2 py-0.5 text-xs font-medium rounded-full"
            :class="getBadge(item)?.type === 'warning' ? 'bg-status-warning/20 text-status-warning' : 'bg-electric-blue/20 text-electric-blue'"
          >
            {{ getBadge(item)?.value }}
          </span>
        </div>
      </router-link>
    </nav>

    <!-- 用户信息 -->
    <div class="p-4 border-t border-white/10">
      <div class="flex items-center gap-3 p-3 rounded-xl bg-white/5 hover:bg-white/10 transition-colors cursor-pointer">
        <!-- 头像 -->
        <div class="w-10 h-10 rounded-full bg-gradient-to-br from-electric-blue to-status-success flex items-center justify-center text-white font-bold text-sm">
          {{ userStore.getInitials() }}
        </div>
        <div class="flex-1 min-w-0">
          <p class="text-sm font-medium text-slate-50 truncate">{{ userStore.getDisplayName() }}</p>
          <p class="text-xs text-slate-500 truncate">{{ userStore.getRoleLabel() }}</p>
        </div>
        <!-- 更多按钮 -->
        <button class="p-1.5 rounded-lg hover:bg-white/10 transition-colors">
          <svg class="w-4 h-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 5v.01M12 12v.01M12 19v.01" />
          </svg>
        </button>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { h, computed } from 'vue'
import { useTaskStore, useUserStore } from '@/stores'

const taskStore = useTaskStore()
const userStore = useUserStore()

// 图标组件
const DashboardIcon = {
  render() {
    return h('svg', { fill: 'none', viewBox: '0 0 24 24', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', d: 'M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z' })
    ])
  }
}

const QueueIcon = {
  render() {
    return h('svg', { fill: 'none', viewBox: '0 0 24 24', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', d: 'M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10' })
    ])
  }
}

const ReportIcon = {
  render() {
    return h('svg', { fill: 'none', viewBox: '0 0 24 24', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', d: 'M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z' })
    ])
  }
}

const SettingsIcon = {
  render() {
    return h('svg', { fill: 'none', viewBox: '0 0 24 24', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', d: 'M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z' }),
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', d: 'M15 12a3 3 0 11-6 0 3 3 0 016 0z' })
    ])
  }
}

// 获取badge值（处理computed和普通对象）
const getBadge = (item) => {
  if (!item.badge) return null
  // 如果是computed ref，获取其value
  if (item.badge && typeof item.badge === 'object' && 'value' in item.badge && item.badge.value?.value !== undefined) {
    return item.badge.value
  }
  // 如果是普通对象
  return item.badge
}

// 菜单配置
const menuItems = [
  {
    path: '/dashboard',
    label: '仪表盘',
    icon: DashboardIcon
  },
  {
    path: '/dashboard/queue',
    label: '任务队列',
    icon: QueueIcon,
    get badge() {
      return taskStore.pendingCount > 0 ? { value: taskStore.pendingCount, type: 'warning' } : null
    }
  },
  {
    path: '/dashboard/diagnosis',
    label: '诊断报告',
    icon: ReportIcon
  },
  {
    path: '/dashboard/settings',
    label: '系统设置',
    icon: SettingsIcon
  }
]
</script>
