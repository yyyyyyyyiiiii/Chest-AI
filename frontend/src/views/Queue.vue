<template>
  <div class="h-full flex flex-col gap-6">
    <!-- 页面标题和筛选 -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-slate-50">任务队列</h1>
        <p class="text-slate-400 mt-1">管理和监控所有诊断任务</p>
      </div>

      <!-- 筛选区域 -->
      <div class="flex items-center gap-4">
        <!-- 状态筛选 -->
        <select
          v-model="selectedStatus"
          class="input-field w-40"
          @change="handleFilterChange"
        >
          <option value="">全部状态</option>
          <option value="WAITING">等待中</option>
          <option value="PROCESSING">处理中</option>
          <option value="COMPLETED">已完成</option>
          <option value="CONFIRMED">已确认</option>
        </select>

        <!-- 搜索 -->
        <div class="relative">
          <svg class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <input
            v-model="searchQuery"
            type="text"
            placeholder="按任务ID搜索..."
            class="input-field pl-10 w-56"
            @input="handleSearch"
          />
        </div>

        <!-- 刷新按钮 -->
        <button
          class="btn-icon"
          :disabled="taskStore.loading"
          @click="refreshData"
        >
          <svg
            :class="['w-5 h-5', taskStore.loading ? 'animate-spin' : '']"
            fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"
          >
            <path stroke-linecap="round" stroke-linejoin="round" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
          </svg>
        </button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="grid grid-cols-4 gap-4">
      <div class="glass-card p-4 flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-status-warning/20 flex items-center justify-center">
          <svg class="w-6 h-6 text-status-warning" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
        </div>
        <div>
          <p class="text-2xl font-bold text-slate-50">{{ taskStore.statusStats.waiting }}</p>
          <p class="text-sm text-slate-500">等待中</p>
        </div>
      </div>

      <div class="glass-card p-4 flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-electric-blue/20 flex items-center justify-center">
          <svg class="w-6 h-6 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M13 10V3L4 14h7v7l9-11h-7z" />
          </svg>
        </div>
        <div>
          <p class="text-2xl font-bold text-slate-50">{{ taskStore.statusStats.processing }}</p>
          <p class="text-sm text-slate-500">处理中</p>
        </div>
      </div>

      <div class="glass-card p-4 flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-status-success/20 flex items-center justify-center">
          <svg class="w-6 h-6 text-status-success" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
        </div>
        <div>
          <p class="text-2xl font-bold text-slate-50">{{ taskStore.statusStats.completed }}</p>
          <p class="text-sm text-slate-500">已完成</p>
        </div>
      </div>

      <div class="glass-card p-4 flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-green-500/20 flex items-center justify-center">
          <svg class="w-6 h-6 text-green-500" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" />
          </svg>
        </div>
        <div>
          <p class="text-2xl font-bold text-slate-50">{{ taskStore.statusStats.confirmed }}</p>
          <p class="text-sm text-slate-500">已确认</p>
        </div>
      </div>
    </div>

    <!-- 任务列表 -->
    <div class="flex-1 glass-card p-6 flex flex-col min-h-0">
      <!-- 加载状态 -->
      <div v-if="taskStore.loading && taskStore.taskList.length === 0" class="flex-1 flex items-center justify-center">
        <div class="text-center">
          <svg class="w-10 h-10 text-electric-blue animate-spin mx-auto mb-4" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
          </svg>
          <p class="text-slate-400">加载任务中...</p>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else-if="taskStore.taskList.length === 0" class="flex-1 flex items-center justify-center">
        <div class="text-center">
          <svg class="w-20 h-20 text-slate-600 mx-auto mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
          </svg>
          <p class="text-slate-400 mb-2">未找到任务</p>
          <p class="text-slate-500 text-sm">从仪表盘上传图像创建任务</p>
        </div>
      </div>

      <!-- 任务表格 -->
      <template v-else>
        <div class="flex-1 overflow-auto">
          <table class="data-table">
            <thead>
              <tr>
                <th>任务ID</th>
                <th>文件ID</th>
                <th>状态</th>
                <th>创建时间</th>
                <th>更新时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr
                v-for="task in taskStore.taskList"
                :key="task.id"
                class="cursor-pointer transition-colors"
                @click="goToDetail(task.id)"
              >
                <td class="font-mono text-sm text-electric-blue">{{ task.taskNo }}</td>
                <td class="text-slate-400">{{ task.fileId || '-' }}</td>
                <td>
                  <span :class="getStatusBadgeClass(task.status)">
                    {{ formatStatus(task.status) }}
                  </span>
                </td>
                <td class="text-slate-400 text-sm">{{ formatDateTime(task.createTime) }}</td>
                <td class="text-slate-400 text-sm">{{ formatDateTime(task.updateTime) }}</td>
                <td @click.stop>
                  <div class="flex items-center gap-2">
                    <button
                      class="text-electric-blue hover:text-electric-blue-light text-sm font-medium"
                      @click="goToDetail(task.id)"
                    >
                      查看
                    </button>
                    <button
                      v-if="task.status !== 'CONFIRMED'"
                      class="text-status-danger hover:text-red-400 text-sm font-medium"
                      @click="deleteTask(task.id)"
                    >
                      删除
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 分页 -->
        <div class="flex items-center justify-between pt-4 border-t border-white/10 mt-4">
          <p class="text-sm text-slate-500">
            显示 {{ (taskStore.pagination.current - 1) * taskStore.pagination.size + 1 }} -
            {{ Math.min(taskStore.pagination.current * taskStore.pagination.size, taskStore.pagination.total) }}
            条，共 {{ taskStore.pagination.total }} 条任务
          </p>

          <div class="flex items-center gap-2">
            <button
              class="btn-icon"
              :disabled="taskStore.pagination.current <= 1"
              @click="goToPage(taskStore.pagination.current - 1)"
            >
              <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" />
              </svg>
            </button>

            <span class="px-4 py-2 text-sm text-slate-400">
              第 {{ taskStore.pagination.current }} 页，共 {{ totalPages }} 页
            </span>

            <button
              class="btn-icon"
              :disabled="taskStore.pagination.current >= totalPages"
              @click="goToPage(taskStore.pagination.current + 1)"
            >
              <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7" />
              </svg>
            </button>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTaskStore } from '@/stores'
import { taskApi } from '@/api/modules'

const router = useRouter()
const taskStore = useTaskStore()

// 筛选状态
const selectedStatus = ref('')
const searchQuery = ref('')
let searchTimeout = null

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(taskStore.pagination.total / taskStore.pagination.size) || 1
})

// 初始化
onMounted(() => {
  // 首次加载任务列表
  taskStore.fetchTaskPage({ size: 10 })
  
  // 每30秒刷新一次任务列表（轻量级刷新）
  const interval = setInterval(() => {
    if (!selectedStatus.value && !searchQuery.value) {
      taskStore.fetchTaskPage({
        current: taskStore.pagination.current,
        size: taskStore.pagination.size
      })
    }
  }, 30000)
  
  // 组件卸载时清理定时器
  onUnmounted(() => {
    clearInterval(interval)
  })
})

// 刷新数据
const refreshData = () => {
  taskStore.fetchTaskPage({
    current: taskStore.pagination.current,
    size: taskStore.pagination.size,
    status: selectedStatus.value,
    taskNo: searchQuery.value
  })
}

// 处理筛选变更
const handleFilterChange = () => {
  taskStore.fetchTaskPage({
    current: 1,
    size: taskStore.pagination.size,
    status: selectedStatus.value,
    taskNo: searchQuery.value
  })
}

// 处理搜索（防抖）
const handleSearch = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout)
  }
  searchTimeout = setTimeout(() => {
    taskStore.fetchTaskPage({
      current: 1,
      size: taskStore.pagination.size,
      status: selectedStatus.value,
      taskNo: searchQuery.value
    })
  }, 300)
}

// 分页跳转
const goToPage = (page) => {
  taskStore.fetchTaskPage({
    current: page,
    size: taskStore.pagination.size,
    status: selectedStatus.value,
    taskNo: searchQuery.value
  })
}

// 跳转详情页
const goToDetail = (id) => {
  console.log('=== 点击查看按钮 ===')
  console.log('任务ID:', id)
  console.log('当前路由:', router.currentRoute.value.path)

  try {
    router.push(`/dashboard/diagnosis/${id}`)
    console.log('路由跳转成功')
  } catch (error) {
    console.error('路由跳转失败:', error)
  }
}

// 删除任务
const deleteTask = async (id) => {
  if (!confirm('确定要删除此任务吗?')) return

  try {
    await taskApi.delete(id)
    refreshData()
  } catch (error) {
    console.error('删除任务失败:', error)
  }
}

// 工具方法
const getStatusBadgeClass = (status) => {
  const classes = {
    'WAITING': 'badge-warning',
    'PROCESSING': 'badge-info',
    'COMPLETED': 'badge-success',
    'CONFIRMED': 'badge-success'
  }
  return classes[status] || 'badge-info'
}

const formatStatus = (status) => {
  const labels = {
    'WAITING': '等待中',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'CONFIRMED': '已确认'
  }
  return labels[status] || status
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>
