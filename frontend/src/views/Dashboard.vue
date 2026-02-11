<template>
  <div class="h-full flex flex-col gap-6">
    <!-- 欢迎区域 -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-slate-50">
          {{ greeting }}, {{ userStore.getDisplayName() }}
        </h1>
        <p class="text-slate-400 mt-1">
          您有 <span class="text-status-warning font-medium">{{ taskStore.pendingCount }}</span> 项待分析任务
        </p>
      </div>
      
      <!-- 快捷统计 -->
      <div class="flex items-center gap-4">
        <div class="glass-card px-5 py-3 flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-status-success/20 flex items-center justify-center">
            <svg class="w-5 h-5 text-status-success" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7" />
            </svg>
          </div>
          <div>
            <p class="text-xl font-bold text-slate-50">{{ taskStore.statusStats.completed + taskStore.statusStats.confirmed }}</p>
            <p class="text-xs text-slate-500">今日完成</p>
          </div>
        </div>
        
        <div class="glass-card px-5 py-3 flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-electric-blue/20 flex items-center justify-center">
            <svg class="w-5 h-5 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6" />
            </svg>
          </div>
          <div>
            <p class="text-xl font-bold text-slate-50">{{ taskStore.pagination.total }}</p>
            <p class="text-xs text-slate-500">总任务数</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="grid grid-cols-12 gap-6 h-80">
      <!-- 左侧：上传区域 -->
      <div class="col-span-8 glass-card">
        <!-- 上传区域 -->
        <div
          :class="[
            'h-full upload-zone flex flex-col items-center justify-center gap-6 p-8',
            isDragging ? 'dragover' : ''
          ]"
          @dragenter.prevent="isDragging = true"
          @dragleave.prevent="isDragging = false"
          @dragover.prevent
          @drop.prevent="handleDrop"
        >
          <!-- 上传进度 -->
          <div v-if="fileStore.uploading" class="text-center">
            <div class="w-20 h-20 rounded-2xl bg-electric-blue/10 flex items-center justify-center mb-4">
              <svg class="w-10 h-10 text-electric-blue animate-spin" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
              </svg>
            </div>
            <p class="text-slate-50 font-medium">上传中... {{ fileStore.uploadProgress }}%</p>
            <div class="w-48 h-2 bg-slate-700 rounded-full mt-3 overflow-hidden">
              <div class="h-full bg-electric-blue rounded-full transition-all" :style="{ width: fileStore.uploadProgress + '%' }"></div>
            </div>
          </div>

          <!-- 上传图标 -->
          <template v-else>
            <div class="w-20 h-20 rounded-2xl bg-electric-blue/10 flex items-center justify-center">
              <svg class="w-10 h-10 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5m-13.5-9L12 3m0 0l4.5 4.5M12 3v13.5" />
              </svg>
            </div>
            
            <div class="text-center">
              <h3 class="text-lg font-semibold text-slate-50 mb-2">
                拖放 X 光图像
              </h3>
              <p class="text-slate-400 text-sm mb-4">
                或点击浏览文件 (DICOM, PNG, JPG)
              </p>
              <button class="btn-primary" @click="triggerUpload">
                <svg class="w-4 h-4 inline-block mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" />
                </svg>
                上传图像
              </button>
            </div>
          </template>
          
          <input
            ref="fileInput"
            type="file"
            accept=".dcm,.png,.jpg,.jpeg"
            class="hidden"
            @change="handleFileSelect"
          />
        </div>
      </div>

      <!-- 右侧：趋势图 -->
      <div class="col-span-4 glass-card p-6 flex flex-col h-full">
        <div class="flex items-center justify-between mb-4">
          <h3 class="font-semibold text-slate-50">任务统计</h3>
          <div class="flex items-center gap-2">
            <span class="w-2 h-2 rounded-full bg-electric-blue"></span>
            <span class="text-xs text-slate-400">任务</span>
          </div>
        </div>
        
        <!-- 图表容器 -->
        <div class="flex-1 min-h-[200px]">
          <v-chart class="w-full h-full" :option="chartOption" autoresize />
        </div>
        
        <!-- 统计数字 -->
        <div class="grid grid-cols-3 gap-4 mt-4 pt-4 border-t border-white/10">
          <div>
            <p class="text-2xl font-bold text-slate-50">{{ taskStore.statusStats.waiting }}</p>
            <p class="text-xs text-slate-500">等待中</p>
          </div>
          <div>
            <p class="text-2xl font-bold text-status-success">{{ taskStore.statusStats.completed }}</p>
            <p class="text-xs text-slate-500">已完成</p>
          </div>
          <div>
            <p class="text-2xl font-bold text-indigo-400">{{ taskStore.statusStats.confirmed }}</p>
            <p class="text-xs text-slate-500">已确认</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部：待处理列表 -->
    <div class="glass-card p-6 mt-10">
      <div class="flex items-center justify-between mb-4">
        <h3 class="font-semibold text-slate-50">最近任务</h3>
        <router-link to="/queue" class="text-sm text-electric-blue hover:text-electric-blue-light transition-colors">
          查看全部 →
        </router-link>
      </div>
      
      <!-- 加载状态 -->
      <div v-if="taskStore.loading" class="flex items-center justify-center py-12">
        <svg class="w-8 h-8 text-electric-blue animate-spin" fill="none" viewBox="0 0 24 24">
          <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
          <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
        </svg>
      </div>

      <!-- 空状态 -->
      <div v-else-if="taskStore.taskList.length === 0" class="text-center py-12">
        <svg class="w-16 h-16 text-slate-600 mx-auto mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
        </svg>
        <p class="text-slate-400">暂无任务，上传图像开始分析</p>
      </div>

      <!-- 任务列表 -->
      <table v-else class="data-table">
        <thead>
          <tr>
            <th>任务ID</th>
            <th>文件ID</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="task in taskStore.taskList.slice(0, 5)" :key="task.id">
            <td class="font-mono text-sm text-electric-blue">{{ task.taskNo }}</td>
            <td class="text-slate-400">{{ task.fileId || '-' }}</td>
            <td>
              <span :class="getStatusBadgeClass(task.status)">
                {{ formatStatus(task.status) }}
              </span>
            </td>
            <td class="text-slate-400 text-sm">{{ formatTime(task.createTime) }}</td>
            <td>
              <router-link
                :to="`/dashboard/diagnosis/${task.id}`"
                class="text-electric-blue hover:text-electric-blue-light text-sm font-medium transition-colors"
              >
                View
              </router-link>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { useTaskStore, useUserStore, useFileStore } from '@/stores'

// 注册 ECharts 组件
use([CanvasRenderer, PieChart, TooltipComponent, LegendComponent])

// Stores
const taskStore = useTaskStore()
const userStore = useUserStore()
const fileStore = useFileStore()

// 问候语
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

// 拖拽状态
const isDragging = ref(false)
const fileInput = ref(null)

// 初始化数据
onMounted(async () => {
  await Promise.all([
    taskStore.fetchTaskPage({ size: 20 }),
    userStore.fetchCurrentUser()
  ])
})

// 获取状态徽章样式
const getStatusBadgeClass = (status) => {
  const classes = {
    'WAITING': 'badge-warning',
    'PROCESSING': 'badge-info',
    'COMPLETED': 'badge-success',
    'CONFIRMED': 'badge-primary'
  }
  return classes[status] || 'badge-info'
}

// 格式化状态
const formatStatus = (status) => {
  const labels = {
    'WAITING': '等待中',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'CONFIRMED': '已确认'
  }
  return labels[status] || status
}

// 格式化时间
const formatTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const now = new Date()
  const diff = Math.floor((now - date) / 1000 / 60)
  
  if (diff < 1) return '刚刚'
  if (diff < 60) return `${diff} 分钟前`
  if (diff < 1440) return `${Math.floor(diff / 60)} 小时前`
  return date.toLocaleDateString()
}

// 图表配置 - 饼图显示状态分布
const chartOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: 'rgba(30, 41, 59, 0.9)',
    borderColor: 'rgba(255, 255, 255, 0.1)',
    textStyle: { color: '#f8fafc' }
  },
  series: [
    {
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#0f172a',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      data: [
        { value: taskStore.statusStats.waiting, name: '等待中', itemStyle: { color: '#f59e0b' } },
        { value: taskStore.statusStats.completed, name: '已完成', itemStyle: { color: '#10b981' } },
        { value: taskStore.statusStats.confirmed, name: '已确认', itemStyle: { color: '#6366f1' } }
      ].filter(d => d.value > 0)
    }
  ]
}))

// 文件上传处理
const triggerUpload = () => {
  fileInput.value?.click()
}

const handleFileSelect = async (e) => {
  const files = e.target.files
  if (files?.length) {
    await handleFiles(files)
  }
  // 清空 input，允许重复上传同一文件
  e.target.value = ''
}

const handleDrop = async (e) => {
  isDragging.value = false
  const files = e.dataTransfer?.files
  if (files?.length) {
    await handleFiles(files)
  }
}

const handleFiles = async (files) => {
  console.log('=== 开始处理文件上传 ===')
  console.log('文件列表:', files)
  
  try {
    for (const file of files) {
      console.log('\n--- 处理单个文件 ---')
      console.log('文件名:', file.name)
      console.log('文件大小:', file.size)
      console.log('文件类型:', file.type)
      
      // 1. 上传文件
      console.log('1. 开始上传文件...')
      const fileResult = await fileStore.uploadFile(file)
      console.log('1. 文件上传响应:', fileResult)
      
      // 2. 创建诊断任务
      console.log('2. 开始创建诊断任务...')
      // 检查返回数据结构，兼容不同的响应格式
      let fileId = null;
      
      // 尝试从不同位置获取ID
      if (fileResult?.id) {
        fileId = fileResult.id;
        console.log('从fileResult.id获取到fileId:', fileId)
      } else if (fileResult?.data?.id) {
        fileId = fileResult.data.id;
        console.log('从fileResult.data.id获取到fileId:', fileId)
      } else if (fileResult?.data) {
        // 如果data是一个对象，尝试从中获取id
        fileId = fileResult.data.id || fileResult.data.fileId || fileResult.data.file_id;
        console.log('从fileResult.data中获取到fileId:', fileId)
        console.log('完整的data对象:', fileResult.data)
      }
      
      if (fileId) {
        console.log('准备创建任务，fileId:', fileId)
        const taskResult = await taskStore.createTask(fileId)
        console.log('任务创建完成:', taskResult)
        
        // 任务创建成功后，刷新任务列表
        console.log('刷新任务列表...')
        await taskStore.fetchTaskPage({ size: 20 })
        console.log('任务列表刷新完成')
      } else {
        console.error('❌ 无法从文件上传结果中提取ID:')
        console.error('fileResult:', fileResult)
        console.error('fileResult.data:', fileResult?.data)
      }
    }
    console.log('=== 文件处理完成 ===')
  } catch (error) {
    console.error('❌ 处理文件过程中发生错误:', error)
    console.error('错误详情:', {
      message: error.message,
      stack: error.stack,
      response: error.response
    })
  }
}
</script>
