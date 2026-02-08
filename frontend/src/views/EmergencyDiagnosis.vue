<template>
  <div class="p-8">
    <div class="bg-red-900/30 border border-red-500 rounded-lg p-6 mb-6">
      <h1 class="text-2xl font-bold text-red-400 mb-2">🚨 紧急诊断页面</h1>
      <p class="text-red-300">如果能看到这个页面，说明路由和组件加载正常</p>
    </div>

    <div class="grid grid-cols-2 gap-6">
      <!-- 左侧：基本信息 -->
      <div class="bg-slate-800/50 rounded-lg p-6">
        <h2 class="text-xl font-semibold mb-4 text-slate-200">📋 任务信息</h2>
        <div class="space-y-3">
          <div>
            <label class="text-slate-400 text-sm">任务ID:</label>
            <div class="text-slate-100 font-mono">{{ taskId || '未获取' }}</div>
          </div>
          <div>
            <label class="text-slate-400 text-sm">路由参数:</label>
            <div class="text-slate-100 font-mono">{{ route.params }}</div>
          </div>
          <div>
            <label class="text-slate-400 text-sm">当前时间:</label>
            <div class="text-slate-100">{{ currentTime }}</div>
          </div>
        </div>
      </div>

      <!-- 右侧：操作区域 -->
      <div class="bg-slate-800/50 rounded-lg p-6">
        <h2 class="text-xl font-semibold mb-4 text-slate-200">⚡ 操作测试</h2>
        <div class="space-y-4">
          <button 
            @click="testFunction"
            class="w-full py-3 bg-blue-600 hover:bg-blue-700 rounded-lg text-white font-medium transition-colors"
          >
            测试按钮功能
          </button>
          
          <button 
            @click="loadTestData"
            class="w-full py-3 bg-green-600 hover:bg-green-700 rounded-lg text-white font-medium transition-colors"
          >
            加载测试数据
          </button>

          <div v-if="testResult" class="mt-4 p-3 bg-yellow-900/30 rounded-lg">
            <p class="text-yellow-300 text-sm">{{ testResult }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 调试信息 -->
    <div class="mt-8 bg-slate-900/50 rounded-lg p-6">
      <h3 class="text-lg font-semibold mb-3 text-slate-200">🔧 调试信息</h3>
      <div class="text-sm text-slate-400 font-mono whitespace-pre-wrap">
        {{ debugInfo }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const taskId = computed(() => route.params.id)
const currentTime = ref(new Date().toLocaleString())
const testResult = ref('')
const debugInfo = ref('')

// 初始化调试信息
onMounted(() => {
  console.log('=== 紧急诊断页面已加载 ===')
  console.log('路由参数:', route.params)
  console.log('任务ID:', taskId.value)
  
  debugInfo.value = JSON.stringify({
    routePath: route.path,
    routeParams: route.params,
    taskId: taskId.value,
    timestamp: new Date().toISOString()
  }, null, 2)
  
  // 每秒更新时间
  setInterval(() => {
    currentTime.value = new Date().toLocaleString()
  }, 1000)
})

const testFunction = () => {
  const message = `✅ 按钮功能正常！时间: ${new Date().toLocaleTimeString()}`
  testResult.value = message
  console.log(message)
}

const loadTestData = async () => {
  testResult.value = '🔄 正在加载测试数据...'
  
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    const testData = {
      id: taskId.value || 'test-123',
      taskNo: 'TEST20241205001',
      status: 'COMPLETED',
      createTime: new Date().toISOString()
    }
    
    testResult.value = `✅ 数据加载成功: ${JSON.stringify(testData, null, 2)}`
    console.log('测试数据:', testData)
  } catch (error) {
    testResult.value = `❌ 数据加载失败: ${error.message}`
    console.error('加载失败:', error)
  }
}
</script>