<template>
  <div class="max-w-4xl mx-auto space-y-6">
    <h1 class="text-2xl font-bold text-slate-50">Settings</h1>

    <!-- AI 模型配置 -->
    <div class="glass-card p-6">
      <h2 class="text-lg font-semibold text-slate-50 mb-4">AI Model Configuration</h2>
      
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-slate-400 mb-2">Detection Threshold</label>
          <div class="flex items-center gap-4">
            <input type="range" min="0" max="100" v-model="threshold" class="flex-1" />
            <span class="text-slate-50 font-mono w-12">{{ threshold }}%</span>
          </div>
          <p class="text-xs text-slate-500 mt-1">Minimum confidence score to display findings</p>
        </div>
        
        <div>
          <label class="block text-sm font-medium text-slate-400 mb-2">Model Version</label>
          <select class="input-field">
            <option>ChestAI v2.1.0 (Latest)</option>
            <option>ChestAI v2.0.3</option>
            <option>ChestAI v1.9.5</option>
          </select>
        </div>
      </div>
    </div>

    <!-- 显示设置 -->
    <div class="glass-card p-6">
      <h2 class="text-lg font-semibold text-slate-50 mb-4">Display Settings</h2>
      
      <div class="space-y-4">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-slate-50 font-medium">Show Detection Boxes</p>
            <p class="text-sm text-slate-500">Display bounding boxes on images by default</p>
          </div>
          <button
            :class="['w-12 h-6 rounded-full transition-colors', showBoxes ? 'bg-electric-blue' : 'bg-slate-600']"
            @click="showBoxes = !showBoxes"
          >
            <span
              :class="['block w-5 h-5 bg-white rounded-full transition-transform', showBoxes ? 'translate-x-6' : 'translate-x-0.5']"
            ></span>
          </button>
        </div>
        
        <div class="flex items-center justify-between">
          <div>
            <p class="text-slate-50 font-medium">Dark Mode</p>
            <p class="text-sm text-slate-500">Use dark theme (recommended for radiology)</p>
          </div>
          <button class="w-12 h-6 rounded-full bg-electric-blue">
            <span class="block w-5 h-5 bg-white rounded-full translate-x-6"></span>
          </button>
        </div>
      </div>
    </div>

    <!-- 保存按钮 -->
    <div class="flex justify-end">
      <button class="btn-primary">
        Save Changes
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const threshold = ref(25)
const showBoxes = ref(true)
</script>
