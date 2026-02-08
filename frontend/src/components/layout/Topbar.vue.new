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

      <!-- 分隔线 -->
      <div class="w-px h-6 bg-white/10"></div>

      <!-- 用户信息和菜单 -->
      <div class="flex items-center gap-3 relative">
        <!-- 用户头像和信息 -->
        <div class="flex items-center gap-2">
          <div class="w-8 h-8 rounded-full bg-blue-500 flex items-center justify-center text-white font-medium text-sm">
            {{ userInitials }}
          </div>
          <div class="text-left hidden sm:block">
            <div class="text-sm font-medium text-slate-200">{{ displayName }}</div>
            <div class="text-xs text-slate-400">{{ roleLabel }}</div>
          </div>
        </div>
        
        <!-- 三点菜单按钮 -->
        <button 
          @click="toggleMenu"
          class="p-1 rounded-md hover:bg-white/10 transition-colors"
          ref="menuButton"
        >
          <svg class="w-5 h-5 text-slate-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 12h.01M12 12h.01M19 12h.01" />
          </svg>
        </button>
        
        <!-- 下拉菜单 -->
        <div 
          v-show="menuVisible"
          class="absolute right-0 top-full mt-2 w-48 bg-slate-800/90 backdrop-blur-lg rounded-lg border border-white/10 shadow-xl z-50"
          ref="dropdownMenu"
        >
          <!-- 菜单头部 - 用户信息 -->
          <div class="p-3 border-b border-white/10">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-full bg-blue-500 flex items-center justify-center text-white font-medium">
                {{ userInitials }}
              </div>
              <div>
                <div class="text-sm font-medium text-slate-200">{{ displayName }}</div>
                <div class="text-xs text-slate-400">{{ roleLabel }}</div>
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
    </div>
  </header>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'
import { ElMessageBox, ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentRoute = computed(() => route)

// 当前时间
const currentTime = ref('')

// 菜单状态
const menuVisible = ref(false)
const menuButton = ref(null)
const dropdownMenu = ref(null)

// 用户信息计算属性
const displayName = computed(() => userStore.getDisplayName())
const userInitials = computed(() => userStore.getInitials())
const roleLabel = computed(() => userStore.getRoleLabel())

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
  // TODO: 跳转到个人资料页面
  ElMessage.info('个人资料功能开发中')
}

const handleSettings = () => {
  menuVisible.value = false
  router.push('/settings')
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
  
  // 设置点击外部关闭菜单
  document.addEventListener('click', handleClickOutside)
})

onBeforeUnmount(() => {
  // 清理定时器
  if (timer) clearInterval(timer)
  // 移除事件监听器
  document.removeEventListener('click', handleClickOutside)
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