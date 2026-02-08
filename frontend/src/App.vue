<template>
  <router-view />
</template>

<script setup>
// App 根组件
import { onMounted } from 'vue'

onMounted(() => {
  console.log('=== App.vue 组件已挂载 ===')
  console.log('当前时间:', new Date().toLocaleString())
})
</script>
