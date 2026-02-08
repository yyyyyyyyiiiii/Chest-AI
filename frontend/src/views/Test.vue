<template>
  <div class="p-8">
    <h1 class="text-3xl font-bold text-green-500 mb-4">🎉 测试页面</h1>
    <p class="text-lg mb-4">如果能看到这个页面，说明Vue应用正常工作！</p>
    
    <div class="bg-blue-900/30 p-4 rounded-lg">
      <h2 class="text-xl font-semibold mb-2">调试信息：</h2>
      <ul class="space-y-1">
        <li>✅ Vue应用已启动</li>
        <li>✅ 路由系统正常</li>
        <li>✅ 组件渲染正常</li>
        <li>✅ 控制台日志正常</li>
      </ul>
    </div>
    
    <button 
      @click="testClick"
      class="mt-6 px-4 py-2 bg-blue-600 hover:bg-blue-700 rounded-lg text-white font-medium"
    >
      点击测试按钮
    </button>
    
    <div v-if="clickCount > 0" class="mt-4 text-yellow-400">
      按钮已被点击 {{ clickCount }} 次
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const clickCount = ref(0)

onMounted(() => {
  console.log('=== Test.vue 组件已挂载 ===')
})

const testClick = () => {
  clickCount.value++
  console.log('按钮被点击，当前次数:', clickCount.value)
}
</script>