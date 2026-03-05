<template>
  <div class="h-full flex gap-6">
    <!-- 加载状态 -->
    <div v-if="loading" class="flex-1 flex items-center justify-center">
      <div class="text-center">
        <svg class="w-12 h-12 text-electric-blue animate-spin mx-auto mb-4" fill="none" viewBox="0 0 24 24">
          <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
          <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
        </svg>
        <p class="text-slate-400">加载诊断数据中...</p>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="flex-1 flex items-center justify-center">
      <div class="text-center">
        <svg class="w-16 h-16 text-status-danger mx-auto mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
        </svg>
        <p class="text-slate-50 font-medium mb-2">加载任务失败</p>
        <p class="text-slate-400 text-sm mb-4">{{ error }}</p>
        <button class="btn-secondary" @click="loadTask">重试</button>
      </div>
    </div>

    <!-- 无任务ID时显示引导页面 -->
    <div v-else-if="!route.params.id" class="flex-1 flex flex-col gap-6 p-6 overflow-auto">
      <!-- 引导卡片 -->
      <div class="glass-card p-8 text-center">
        <svg class="w-20 h-20 text-electric-blue mx-auto mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5">
          <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
        </svg>
        <h2 class="text-xl font-semibold text-slate-50 mb-2">诊断报告</h2>
        <p class="text-slate-400 mb-6">选择下方最近的任务查看诊断报告，或前往任务队列选择具体任务</p>
        
        <div class="flex justify-center gap-4">
          <button class="btn-primary px-6 py-2.5" @click="goToQueue">
            <svg class="w-5 h-5 mr-2 inline-block" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
            </svg>
            前往任务队列
          </button>
        </div>
      </div>

      <!-- 最近诊断列表 -->
      <div class="glass-card p-5">
        <h3 class="font-semibold text-slate-50 mb-4 flex items-center gap-2">
          <svg class="w-5 h-5 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
          最近诊断 ({{ recentTasks.length }})
        </h3>
        
        <div v-if="recentTasksLoading" class="text-center py-8">
          <svg class="w-8 h-8 text-electric-blue animate-spin mx-auto" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"></path>
          </svg>
          <p class="text-slate-400 text-sm mt-2">加载中...</p>
        </div>
        
        <div v-else-if="recentTasks.length === 0" class="text-center py-8">
          <p class="text-slate-500">暂无诊断记录</p>
        </div>
        
        <div v-else class="space-y-3">
          <div
            v-for="task in recentTasks"
            :key="task.id"
            class="p-4 rounded-xl border border-white/10 hover:border-electric-blue/50 hover:bg-white/5 cursor-pointer transition-all"
            @click="goToTask(task.id)"
          >
            <div class="flex items-center justify-between">
              <div class="flex items-center gap-3">
                <div class="w-10 h-10 rounded-lg bg-electric-blue/10 flex items-center justify-center">
                  <svg class="w-5 h-5 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                  </svg>
                </div>
                <div>
                  <p class="text-slate-50 font-medium">{{ task.taskNo }}</p>
                  <p class="text-xs text-slate-500">{{ formatDateTime(task.createTime) }}</p>
                </div>
              </div>
              <div class="flex items-center gap-3">
                <span :class="getStatusBadgeClass(task.status)">
                  {{ formatStatus(task.status) }}
                </span>
                <svg class="w-5 h-5 text-slate-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                </svg>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <template v-else-if="task">
      <!-- 左侧：图像预览区 (70%) -->
      <div class="w-[70%] flex flex-col gap-4">
        <!-- 工具栏 -->
        <div class="glass-card px-4 py-3 flex items-center justify-between">
          <div class="flex items-center gap-4">
            <button 
              class="btn-icon" 
              title="返回"
              @click="$router.back()"
            >
              <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
              </svg>
            </button>
            
            <div class="h-6 w-px bg-white/10"></div>
            
            <span class="text-sm text-slate-400">
              任务： <span class="text-electric-blue font-mono">{{ task.taskNo }}</span>
            </span>
            
            <span :class="getStatusBadgeClass(task.status)">
              {{ formatStatus(task.status) }}
            </span>
          </div>
          
          <div class="flex items-center gap-2">
            <!-- 诊断按钮 (仅在 WAITING 状态显示) -->
            <button 
              v-if="task.status === 'WAITING'"
              class="btn-primary py-1.5 px-4 text-sm h-9"
              :disabled="diagnosing"
              @click="startDiagnose"
            >
              <svg v-if="diagnosing" class="w-4 h-4 animate-spin mr-2 inline-block" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"></path>
              </svg>
              {{ diagnosing ? '诊断中...' : '开始 AI 分析' }}
            </button>

            <div v-if="task.status === 'WAITING'" class="h-6 w-px bg-white/10 mx-2"></div>

            <button class="btn-icon" title="放大" @click="zoomIn">
              <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM10 7v6m3-3H7" />
              </svg>
            </button>
            <button class="btn-icon" title="缩小" @click="zoomOut">
              <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM7 10h6" />
              </svg>
            </button>
            
            <div class="h-6 w-px bg-white/10 mx-2"></div>
            
            <button 
              :class="['btn-icon', showBoxes ? 'text-electric-blue' : '']" 
              title="切换检测框"
              @click="showBoxes = !showBoxes"
            >
              <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M4 5a1 1 0 011-1h4a1 1 0 011 1v4a1 1 0 01-1 1H5a1 1 0 01-1-1V5zM14 5a1 1 0 011-1h4a1 1 0 011 1v4a1 1 0 01-1 1h-4a1 1 0 01-1-1V5zM4 15a1 1 0 011-1h4a1 1 0 011 1v4a1 1 0 01-1 1H5a1 1 0 01-1-1v-4zM14 15a1 1 0 011-1h4a1 1 0 011 1v4a1 1 0 01-1 1h-4a1 1 0 01-1-1v-4z" />
              </svg>
            </button>
          </div>
        </div>
        
        <!-- 图像区域 - 医学影像查看器 -->
        <div 
          class="flex-1 glass-card p-4 overflow-auto cursor-grab active:cursor-grabbing"
          ref="viewerContainer"
          @mousedown="handleMouseDown"
          @mousemove="handleMouseMove"
          @mouseup="handleMouseUp"
          @mouseleave="handleMouseUp"
          @wheel="handleWheel"
          @dblclick="resetView"
        >
          <!-- 图片容器 -->
          <div class="inline-block relative" :style="containerStyle">
            <!-- 图片 -->
            <img
              v-if="fileInfo?.fileUrl"
              ref="imageElement"
              :src="fileInfo.fileUrl"
              :alt="fileInfo.fileName"
              class="block"
              draggable="false"
              @load="onImageLoad"
            />
            
            <!-- 空状态 -->
            <div v-else class="w-96 h-96 flex items-center justify-center">
              <svg class="w-20 h-20 text-slate-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
            </div>
            
            <!-- 检测框叠加层 -->
            <div v-if="showBoxes && detectionBoxes.length > 0" class="absolute inset-0 pointer-events-none">
              <div
                v-for="(box, index) in detectionBoxes"
                :key="index"
                :class="['detection-box', box.severity]"
                :style="getBoxStyle(box)"
              >
                <span :class="['detection-label', box.severity]">
                  {{ box.label }} {{ Math.round(box.confidence * 100) }}%
                </span>
              </div>
            </div>
          </div>
          
          <!-- 缩放比例显示 -->
          <div class="fixed bottom-6 right-6 px-3 py-1.5 bg-black/60 backdrop-blur-sm rounded-lg text-sm text-white font-mono z-50">
            {{ Math.round(zoom * 100) }}%
          </div>
        </div>
      </div>
      
      <!-- 右侧：诊断结果面板 (30%) -->
      <div class="w-[30%] flex flex-col gap-4">
        <!-- 文件信息 -->
        <div class="glass-card p-5">
          <h3 class="font-semibold text-slate-50 mb-4 flex items-center gap-2">
            <svg class="w-5 h-5 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
            文件信息
          </h3>
          
          <div class="space-y-3">
            <div class="flex justify-between text-sm">
              <span class="text-slate-400">文件名</span>
              <span class="text-slate-200 truncate max-w-[180px]" :title="fileInfo?.fileName">
                {{ fileInfo?.fileName || '-' }}
              </span>
            </div>
            <div class="flex justify-between text-sm">
              <span class="text-slate-400">分辨率</span>
              <span class="text-slate-200">{{ aiData?.imageWidth || '-' }} x {{ aiData?.imageHeight || '-' }}</span>
            </div>
            <div class="flex justify-between text-sm">
              <span class="text-slate-400">上传时间</span>
              <span class="text-slate-200">{{ formatDateTime(task.createTime) }}</span>
            </div>
          </div>
        </div>
        
        <!-- AI 诊断结果 -->
        <div class="glass-card p-5 flex-1 overflow-y-auto">
          <h3 class="font-semibold text-slate-50 mb-4 flex items-center gap-2">
            <svg class="w-5 h-5 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            AI 检测结果 ({{ detectionBoxes.length }})
          </h3>
          
          <div v-if="task.status === 'WAITING'" class="text-center py-8">
            <p class="text-slate-500 text-sm">点击"开始 AI 分析"开始诊断</p>
          </div>

          <div v-else-if="detectionBoxes.length === 0" class="text-center py-8">
            <p class="text-slate-400 text-sm">未检测到病变</p>
          </div>
          
          <div v-else class="space-y-3">
            <div
              v-for="(finding, index) in detectionBoxes"
              :key="index"
              class="p-4 rounded-xl border transition-all hover:bg-white/5 cursor-pointer"
              :class="getSeverityBorderClass(finding.severity)"
            >
              <div class="flex items-start justify-between mb-2">
                <span class="font-medium text-slate-50">{{ finding.label }}</span>
                <span :class="getSeverityBadgeClass(finding.severity)" class="text-xs px-2 py-1 rounded-full">
                  {{ Math.round(finding.confidence * 100) }}%
                </span>
              </div>
              <p class="text-xs text-slate-500 font-mono">框： {{ finding.rawBox }}</p>
            </div>
          </div>
        </div>
        
        <!-- 医生操作区 -->
        <div class="glass-card p-5">
          <h3 class="font-semibold text-slate-50 mb-4 flex items-center gap-2">
            <svg class="w-5 h-5 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
            </svg>
            临床诊断意见
          </h3>
          
          <!-- 已确认状态提示 -->
          <div v-if="task.status === 'CONFIRMED'" class="mb-3 p-3 bg-electric-blue/10 border border-electric-blue/30 rounded-lg">
            <div class="flex items-center gap-2 text-electric-blue text-sm">
              <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              <span>报告已确认定稿</span>
            </div>
            <p v-if="doctorJson?.finalizedAt" class="text-xs text-slate-400 mt-1 ml-6">
              确认时间: {{ formatDateTime(doctorJson.finalizedAt) }}
            </p>
          </div>

          <!-- PDF 导出和预览按钮（仅在已确认状态下显示） -->
          <div v-if="task.status === 'CONFIRMED'" class="mb-3 flex gap-2">
            <button
              class="btn-secondary flex-1 text-sm py-2"
              :disabled="exportingPdf"
              @click="downloadPdf"
            >
              <svg v-if="exportingPdf" class="w-4 h-4 animate-spin mr-2 inline-block" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"></path>
              </svg>
              <svg v-else class="w-4 h-4 mr-2 inline-block" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
              </svg>
              {{ exportingPdf ? '生成中...' : '下载 PDF 报告' }}
            </button>
            <button
              class="btn-secondary flex-1 text-sm py-2"
              :disabled="previewingPdf"
              @click="previewPdf"
            >
              <svg v-if="previewingPdf" class="w-4 h-4 animate-spin mr-2 inline-block" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"></path>
              </svg>
              <svg v-else class="w-4 h-4 mr-2 inline-block" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
              </svg>
              {{ previewingPdf ? '生成中...' : '预览 PDF' }}
            </button>
          </div>

          <!-- 等待AI诊断提示 -->
          <div v-if="task.status === 'WAITING'" class="mb-3 p-3 bg-amber-500/10 border border-amber-500/30 rounded-lg">
            <div class="flex items-center gap-2 text-amber-400 text-sm">
              <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              <span>请先完成 AI 诊断后再提交医生意见</span>
            </div>
          </div>
          
          <textarea
            v-model="doctorNotes"
            rows="4"
            class="input-field w-full resize-none text-sm"
            :class="{ 'bg-slate-800/50': task.status === 'CONFIRMED' }"
            placeholder="请输入医生的诊断意见、治疗建议或备注信息..."
            :disabled="task.status === 'CONFIRMED'"
          ></textarea>
          
          <div class="flex gap-2 mt-3">
            <button 
              class="btn-secondary flex-1 text-sm py-2"
              :disabled="aiAnalyzing || task.status === 'WAITING' || task.status === 'CONFIRMED'"
              @click="aiAnalyze"
            >
              <svg v-if="aiAnalyzing" class="w-4 h-4 animate-spin mr-2 inline-block" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"></path>
              </svg>
              <svg v-else class="w-4 h-4 mr-2 inline-block" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z" />
              </svg>
              {{ aiAnalyzing ? '分析中...' : 'AI 一键分析' }}
            </button>
          </div>
          
          <div class="flex gap-3 mt-4">
            <button 
              class="btn-primary flex-1" 
              :disabled="task.status === 'CONFIRMED' || confirming"
              @click="confirmDiagnosis"
            >
              <svg v-if="confirming" class="w-4 h-4 animate-spin mr-2 inline-block" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"></path>
              </svg>
              <svg v-else-if="task.status === 'CONFIRMED'" class="w-4 h-4 mr-2 inline-block" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
              </svg>
              <svg v-else class="w-4 h-4 mr-2 inline-block" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              {{ task.status === 'CONFIRMED' ? '报告已定稿' : '完成报告' }}
            </button>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTaskStore, useFileStore } from '@/stores'
import { taskApi } from '@/api/modules'
import { ElMessage } from 'element-plus'

console.log('=== Diagnosis.vue 开始加载 ===')

const route = useRoute()
const router = useRouter()
const taskStore = useTaskStore()
const fileStore = useFileStore()

console.log('路由参数:', route.params)
console.log('任务ID:', route.params.id)

// ============ DOM 引用 ============
const viewerContainer = ref(null)
const imageElement = ref(null)

// ============ 状态 ============
const loading = ref(false)
const diagnosing = ref(false)
const error = ref(null)
const task = ref(null)
const fileInfo = ref(null)
const showBoxes = ref(true)
const doctorNotes = ref('')
const confirming = ref(false)
const exportingPdf = ref(false)
const previewingPdf = ref(false)
const aiAnalyzing = ref(false)

// 最近任务列表
const recentTasks = ref([])
const recentTasksLoading = ref(false)

// ============ 视图状态 ============
const zoom = ref(1)           // 缩放比例
const isDragging = ref(false)
const startX = ref(0)
const startY = ref(0)
const scrollLeft = ref(0)
const scrollTop = ref(0)

// ============ 计算属性 ============

// 图片容器样式
const containerStyle = computed(() => ({
  transform: `scale(${zoom.value})`,
  transformOrigin: 'top left'
}))

// 原始 AI 数据
const aiData = computed(() => {
  if (!task.value?.aiJson) return null
  return typeof task.value.aiJson === 'string' 
    ? JSON.parse(task.value.aiJson) 
    : task.value.aiJson
})

// 医生诊断数据
const doctorJson = computed(() => {
  if (!task.value?.doctorJson) return null
  return typeof task.value.doctorJson === 'string'
    ? JSON.parse(task.value.doctorJson)
    : task.value.doctorJson
})

// 解析检测框
const detectionBoxes = computed(() => {
  if (!aiData.value || !aiData.value.results) return []
  
  const imgW = aiData.value.image_width || 1
  const imgH = aiData.value.image_height || 1

  return aiData.value.results.map(item => {
    const [x1, y1, x2, y2] = item.box
    const score = item.score
    
    let severity = 'low'
    if (score > 0.6) severity = 'high'
    else if (score > 0.4) severity = 'medium'

    return {
      label: item.class_name,
      confidence: score,
      severity,
      x: (x1 / imgW) * 100,
      y: (y1 / imgH) * 100,
      w: ((x2 - x1) / imgW) * 100,
      h: ((y2 - y1) / imgH) * 100,
      rawBox:  `[${x1}, ${y1}, ${x2}, ${y2}]`
    }
  })
})

// 检测框样式
const getBoxStyle = (box) => ({
  left: box.x + '%',
  top: box.y + '%',
  width: box.w + '%',
  height: box.h + '%'
})

// ============ 交互方法 ============

// 图片加载完成
const onImageLoad = () => {
  // 保持默认 zoom=1，显示原始尺寸
}

// 重置视图
const resetView = () => {
  zoom.value = 1
  if (viewerContainer.value) {
    viewerContainer.value.scrollLeft = 0
    viewerContainer.value.scrollTop = 0
  }
}

// 鼠标滚轮缩放
const handleWheel = (e) => {
  e.preventDefault()

  const delta = e.deltaY > 0 ? -0.1 : 0.1
  zoom.value = Math.min(Math.max(zoom.value + delta, 0.1), 5)
}

// 放大
const zoomIn = () => {
  zoom.value = Math.min(zoom.value + 0.2, 5)
}

// 缩小
const zoomOut = () => {
  zoom.value = Math.max(zoom.value - 0.2, 0.1)
}

// 鼠标按下 - 开始拖拽
const handleMouseDown = (e) => {
  isDragging.value = true
  startX.value = e.clientX
  startY.value = e.clientY
  
  // 保存滚动位置
  if (viewerContainer.value) {
    scrollLeft.value = viewerContainer.value.scrollLeft
    scrollTop.value = viewerContainer.value.scrollTop
  }
}

// 鼠标移动 - 拖拽平移
const handleMouseMove = (e) => {
  if (!isDragging.value || !viewerContainer.value) return
  
  const deltaX = startX.value - e.clientX
  const deltaY = startY.value - e.clientY
  
  viewerContainer.value.scrollLeft = scrollLeft.value + deltaX
  viewerContainer.value.scrollTop = scrollTop.value + deltaY
}

// 鼠标抬起
const handleMouseUp = () => {
  isDragging.value = false
}

// ============ 业务方法 ============

// 加载最近任务列表
const loadRecentTasks = async () => {
  if (route.params.id) return
  
  recentTasksLoading.value = true
  try {
    const response = await taskApi.getPage({ current: 1, size: 5 })
    const data = response?.data || response
    recentTasks.value = (data?.records || []).slice(0, 5)
  } catch (e) {
    console.error('加载最近任务失败:', e)
    recentTasks.value = []
  } finally {
    recentTasksLoading.value = false
  }
}

// 跳转到任务队列
const goToQueue = () => {
  router.push('/dashboard/queue')
}

// 跳转到指定任务
const goToTask = (id) => {
  router.push(`/dashboard/diagnosis/${id}`)
}

// 加载任务数据
const loadTask = async () => {
  console.log('=== 开始加载任务详情 ===')
  console.log('任务ID:', route.params.id)
  
  const taskId = route.params.id
  if (!taskId) {
    loading.value = false
    return
  }
  
  loading.value = true
  error.value = null
  
  try {
    console.log('发送任务详情请求...')
    // 恢复真实API调用
    const response = await taskApi.getById(taskId)
    console.log('原始API响应:', response)
    
    // 兼容不同响应格式
    let taskData = response;
    if (response?.data) {
      taskData = response.data;
      console.log('提取data字段:', taskData)
    }
    
    console.log('解析后的任务数据:', taskData)
    console.log('任务字段检查:', {
      id: taskData?.id,
      taskNo: taskData?.taskNo,
      status: taskData?.status,
      fileId: taskData?.fileId,
      aiJson: taskData?.aiJson
    })
    
    task.value = taskData
    
    console.log('Task loaded:', taskData)
    console.log('任务状态:', taskData.status)
    console.log('aiJson:', taskData.aiJson)
    console.log('fileId:', taskData.fileId)
    
    if (taskData.doctorJson) {
      const dJson = typeof taskData.doctorJson === 'string' ? JSON.parse(taskData.doctorJson) : taskData.doctorJson
      doctorNotes.value = dJson.notes || ''
      console.log('医生备注已加载:', doctorNotes.value)
    } else {
      doctorNotes.value = ''
      console.log('无医生备注')
    }
    
    if (taskData.fileId) {
      console.log('开始获取文件信息，fileId:', taskData.fileId)
      const fileResponse = await fileStore.getFileById(taskData.fileId)
      console.log('文件信息响应:', fileResponse)
      
      if (!fileResponse) {
        ElMessage.warning('文件信息获取失败，可能文件已被删除')
      }
      
      // 兼容不同响应格式
      let fileData = fileResponse;
      if (fileResponse?.data) {
        fileData = fileResponse.data;
        console.log('提取文件data字段:', fileData)
      }
      
      fileInfo.value = fileData;
      console.log('最终文件信息:', fileInfo.value)
    } else {
      console.log('⚠️ 任务没有关联的fileId，当前fileId值:', taskData.fileId)
    }
    
    // 图片加载后保持原始尺寸
    if (fileInfo.value?.fileUrl) {
      console.log('图片URL:', fileInfo.value.fileUrl)
      await nextTick()
      console.log('DOM更新完成')
    } else {
      console.log('⚠️ 没有可用的图片URL')
    }

    console.log('=== 任务详情加载完成 ===')
  } catch (e) {
    error.value = e.message
    console.error('❌ Load task error:', e)
    console.error('错误详情:', {
      message: e.message,
      stack: e.stack,
      response: e.response?.data
    })
    
    // 显示加载失败的用户提示
    let errorMsg = '任务数据加载失败'
    if (e.response?.status === 404) {
      errorMsg = '任务不存在'
    } else if (e.response?.status === 500) {
      errorMsg = '服务器错误，请稍后重试'
    }
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

// 开始诊断
const startDiagnose = async () => {
  if (!fileInfo.value?.fileUrl) return
  
  diagnosing.value = true
  try {
    const result = await taskApi.diagnose({
      imageUrl: fileInfo.value.fileUrl,
      taskId: task.value.id
    })
    console.log('Diagnose result:', result)
    
    // 强制重新加载任务数据
    await loadTask()
    
    // 打印调试信息
    console.log('Updated task:', task.value)
    console.log('AI Data:', aiData.value)
    console.log('Detection boxes:', detectionBoxes.value)
    
    // 显示成功消息
    ElMessage.success('AI诊断完成')
  } catch (e) {
    console.error('Diagnosis failed:', e)
    
    // 根据错误类型显示不同的提示信息
    let errorMessage = 'AI诊断失败，请稍后重试'
    
    // 检查是否是AI服务不可用的错误
    if (e.response?.data?.code === 'AI_SERVICE_ERROR' || 
        e.response?.data?.message?.includes('AI服务不可用') ||
        e.message?.includes('Connection refused') ||
        e.message?.includes('connect ECONNREFUSED')) {
      errorMessage = 'AI服务暂时不可用，请联系管理员检查服务状态'
    } else if (e.response?.status === 500) {
      errorMessage = '服务器内部错误，请稍后重试'
    } else if (e.response?.status === 400) {
      errorMessage = '请求参数错误'
    }
    
    // 显示错误消息
    ElMessage.error(errorMessage)
  } finally {
    diagnosing.value = false
  }
}

// 确认诊断
const confirmDiagnosis = async () => {
  if (confirming.value) return

  // 验证是否已完成 AI 诊断
  if (!task.value?.aiJson) {
    ElMessage.error('请先进行 AI 诊断')
    return
  }

  // 验证是否输入了医生评论
  if (!doctorNotes.value || doctorNotes.value.trim() === '') {
    ElMessage.warning('请输入医生诊断意见')
    return
  }

  confirming.value = true
  try {
    const doctorJson = {
      notes: doctorNotes.value.trim(),
      finalizedAt: new Date().toISOString(),
      doctorId: null // 可以从用户信息中获取
    }
    await taskStore.confirmDiagnosis(task.value.id, doctorJson)
    task.value.status = 'CONFIRMED'
    task.value.doctorJson = doctorJson
    ElMessage.success('诊断报告已确认保存')
  } catch (e) {
    console.error('Finalize report failed:', e)
    const errorMsg = e.response?.data?.msg || '保存失败，请稍后重试'
    ElMessage.error(errorMsg)
  } finally {
    confirming.value = false
  }
}

// 下载 PDF 报告
const downloadPdf = async () => {
  if (!task.value?.id) return

  exportingPdf.value = true
  try {
    const response = await taskApi.exportPdf(task.value.id)

    // 创建 Blob URL 并下载
    const blob = new Blob([response.data], { type: 'application/pdf' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `诊断报告_${task.value.taskNo}.pdf`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    ElMessage.success('PDF 报告下载成功')
  } catch (e) {
    console.error('下载 PDF 失败:', e)
    ElMessage.error('下载 PDF 报告失败，请稍后重试')
  } finally {
    exportingPdf.value = false
  }
}

// 预览 PDF 报告（使用 KKFileView）
const previewPdf = async () => {
  if (!task.value?.id) return

  // 防止重复点击
  if (previewingPdf.value) {
    ElMessage.info('正在生成预览，请稍候...')
    return
  }

  previewingPdf.value = true
  try {
    // 调用后端接口生成并上传 PDF，获取 KKFileView 预览地址
    // 后端使用 Redis 缓存，30分钟内不会重复上传
    const response = await taskApi.getPreviewUrl(task.value.id)

    // 获取 KKFileView 预览地址（后端已生成并使用 Redis 缓存）
    let previewUrl = response.data?.url || response.data

    if (!previewUrl) {
      throw new Error('获取预览 URL 失败')
    }

    // 直接打开 KKFileView 预览
    window.open(previewUrl, '_blank')

  } catch (e) {
    console.error('预览 PDF 失败:', e)
    ElMessage.error('预览 PDF 报告失败，请稍后重试')
  } finally {
    previewingPdf.value = false
  }
}

// AI 一键分析
const aiAnalyze = async () => {
  if (!task.value?.aiJson) {
    ElMessage.warning('请先完成 AI 诊断')
    return
  }

  if (aiAnalyzing.value) return

  aiAnalyzing.value = true
  try {
    const response = await taskApi.aiAnalyze(task.value.id)
    const result = response.data?.result || response.result

    if (result) {
      doctorNotes.value = result
      ElMessage.success('AI 分析完成')
    } else {
      ElMessage.warning('AI 分析无返回结果')
    }
  } catch (e) {
    console.error('AI 分析失败:', e)
    ElMessage.error('AI 分析失败，请稍后重试')
  } finally {
    aiAnalyzing.value = false
  }
}

// ============ 工具方法 ============

const getStatusBadgeClass = (s) => ({
  'WAITING': 'badge-warning',
  'COMPLETED': 'badge-success',
  'CONFIRMED': 'badge-primary'
}[s] || 'badge-info')

const formatStatus = (s) => ({
  'WAITING': '等待 AI',
  'COMPLETED': '分析完成',
  'CONFIRMED': '已确认'
}[s] || s)

const formatDateTime = (d) => d ? new Date(d).toLocaleString() : '-'

const getSeverityBorderClass = (s) => ({
  'high': 'border-status-danger/50',
  'medium': 'border-status-warning/50',
  'low': 'border-status-success/50'
}[s] || 'border-white/10')

const getSeverityBadgeClass = (s) => ({
  'high': 'bg-status-danger/20 text-status-danger',
  'medium': 'bg-status-warning/20 text-status-warning',
  'low': 'bg-status-success/20 text-status-success'
}[s] || 'bg-electric-blue/20 text-electric-blue')

// ============ 生命周期 ============

onMounted(() => {
  console.log('=== Diagnosis.vue 组件已挂载 ===')
  console.log('当前路由参数:', route.params)
  console.log('当前路由路径:', route.path)
  
  if (!route.params.id) {
    loadRecentTasks()
  }
})

watch(() => route.params.id, (id) => {
  console.log('路由参数变化，新的ID:', id)
  if (id) {
    loadTask()
  } else {
    loadRecentTasks()
  }
}, { immediate: true })
</script>
