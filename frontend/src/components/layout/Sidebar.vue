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
        v-for="item in filteredMenuItems"
        :key="item.path"
        :to="item.path"
        custom
        v-slot="{ isActive, navigate }"
      >
        <div
          @click="navigate"
          :class="[
            'menu-item',
            (item.path === '/dashboard' 
              ? router.currentRoute.value.path === item.path 
              : router.currentRoute.value.path.startsWith(item.path)) ? 'active' : ''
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
    <div class="p-4 border-t border-white/10 relative">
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
        <button 
          @click="toggleMenu"
          class="p-1.5 rounded-lg hover:bg-white/10 transition-colors"
          ref="menuButton"
        >
          <svg class="w-4 h-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 5v.01M12 12v.01M12 19v.01" />
          </svg>
        </button>
      </div>
      
      <!-- 下拉菜单 -->
      <div 
        v-show="menuVisible"
        class="absolute left-4 right-4 bottom-full mb-2 bg-slate-800/95 backdrop-blur-lg rounded-lg border border-white/10 shadow-xl z-50"
        ref="dropdownMenu"
      >
        <!-- 菜单头部 - 用户信息 -->
        <div class="p-3 border-b border-white/10">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-gradient-to-br from-electric-blue to-status-success flex items-center justify-center text-white font-bold text-sm">
              {{ userStore.getInitials() }}
            </div>
            <div class="flex-1 min-w-0">
              <div class="text-sm font-medium text-slate-200 truncate">{{ userStore.getDisplayName() }}</div>
              <div class="text-xs text-slate-400 truncate">{{ userStore.getRoleLabel() }}</div>
            </div>
          </div>
        </div>
        
        <!-- 菜单项 -->
        <div class="py-1">
          <button 
            @click="handleProfile"
            class="w-full px-4 py-2 text-left text-sm text-slate-300 hover:bg-white/5 hover:text-white transition-colors flex items-center gap-2"
          >
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
            </svg>
            个人资料
          </button>
          
          <button 
            @click="handleSettings"
            class="w-full px-4 py-2 text-left text-sm text-slate-300 hover:bg-white/5 hover:text-white transition-colors flex items-center gap-2"
          >
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
            系统设置
          </button>
          
          <div class="border-t border-white/10 my-1"></div>
          
          <button 
            @click="handleLogout"
            class="w-full px-4 py-2 text-left text-sm text-red-400 hover:bg-red-500/10 hover:text-red-300 transition-colors flex items-center gap-2"
          >
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
            </svg>
            退出登录
          </button>
        </div>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { h, computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useTaskStore, useUserStore } from '@/stores'
import { ElMessageBox, ElMessage } from 'element-plus'

const taskStore = useTaskStore()
const userStore = useUserStore()
const router = useRouter()

// 菜单状态
const menuVisible = ref(false)
const menuButton = ref(null)
const dropdownMenu = ref(null)

// 切换菜单显示
const toggleMenu = () => {
  menuVisible.value = !menuVisible.value
}

// 处理点击外部关闭菜单
const handleClickOutside = (event) => {
  if (!menuButton.value?.contains(event.target) && 
      !dropdownMenu.value?.contains(event.target)) {
    menuVisible.value = false
  }
}

// 菜单选项处理函数
const handleProfile = () => {
  menuVisible.value = false
  ElMessage.info('个人资料功能开发中')
}

const handleSettings = () => {
  menuVisible.value = false
  router.push('/dashboard/settings')
}

// 处理退出登录
const handleLogout = async () => {
  menuVisible.value = false
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '退出确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }
    )
    
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
    // 用户取消退出
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
})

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

const LogIcon = {
  render() {
    return h('svg', { fill: 'none', viewBox: '0 0 24 24', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', d: 'M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z' })
    ])
  }
}

const UsersIcon = {
  render() {
    return h('svg', { fill: 'none', viewBox: '0 0 24 24', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', d: 'M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z' })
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

// 菜单配置（带权限控制）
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
    path: '/dashboard/log',
    label: '系统日志',
    icon: LogIcon,
    requiredRole: 'ADMIN'  // 仅管理员可见
  },
  {
    path: '/dashboard/users',
    label: '用户管理',
    icon: UsersIcon,
    requiredRole: 'ADMIN'  // 仅管理员可见
  },
  {
    path: '/dashboard/settings',
    label: '系统设置',
    icon: SettingsIcon
  }
]

// 过滤后的菜单（根据权限）
const filteredMenuItems = computed(() => {
  return menuItems.filter(item => {
    // 如果没有设置 requiredRole，则所有人可见
    if (!item.requiredRole) return true
    // 检查用户是否有指定角色
    return userStore.hasRole(item.requiredRole)
  })
})
</script>

<style scoped>
.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #94a3b8;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #f1f5f9;
}

.menu-item.active {
  background: rgba(59, 130, 246, 0.15);
  color: #3b82f6;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.menu-item span {
  font-size: 14px;
  font-weight: 500;
}
</style>
