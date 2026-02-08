<template>
  <div class="h-full flex flex-col gap-6">
    <!-- 页面标题 -->
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-electric-blue/10 flex items-center justify-center border border-electric-blue/20">
          <svg class="w-6 h-6 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
        </div>
        <div>
          <h1 class="text-2xl font-bold text-slate-50">系统日志</h1>
          <p class="text-slate-400 mt-1">
            共 <span class="text-electric-blue font-medium">{{ total }}</span> 条操作记录
          </p>
        </div>
      </div>

      <!-- 快捷统计 -->
      <div class="flex items-center gap-4">
        <div class="glass-card px-5 py-3 flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-status-success/20 flex items-center justify-center">
            <svg class="w-5 h-5 text-status-success" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </div>
          <div>
            <p class="text-xl font-bold text-slate-50">{{ todayCount }}</p>
            <p class="text-xs text-slate-500">今日操作</p>
          </div>
        </div>

        <div class="glass-card px-5 py-3 flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-status-warning/20 flex items-center justify-center">
            <svg class="w-5 h-5 text-status-warning" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
          </div>
          <div>
            <p class="text-xl font-bold text-slate-50">{{ dangerCount }}</p>
            <p class="text-xs text-slate-500">敏感操作</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="glass-card p-5">
      <div class="flex items-center gap-4 flex-wrap">
        <!-- 日期选择器 -->
        <div class="flex items-center gap-2">
          <span class="text-slate-400 text-sm">时间范围</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD HH:mm:ss"
            :default-time="['00:00:00', '23:59:59']"
            class="tech-date-picker"
            popper-class="tech-date-popper"
          />
        </div>

        <!-- 操作人搜索 -->
        <div class="flex items-center gap-2">
          <span class="text-slate-400 text-sm">操作人</span>
          <el-input
            v-model="searchForm.username"
            placeholder="搜索操作人..."
            class="tech-search-input"
            clearable
            @keyup.enter="handleSearch"
            style="width: 200px"
          >
            <template #prefix>
              <el-icon class="text-slate-500"><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <!-- 分隔线 -->
        <div class="h-8 w-px bg-white/10 mx-2"></div>

        <!-- 按钮组 -->
        <div class="flex items-center gap-3 ml-auto">
          <button class="btn-primary flex items-center gap-2" @click="handleSearch">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
            查询
          </button>
          <button class="btn-secondary flex items-center gap-2" @click="handleReset">
            <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
            </svg>
            重置
          </button>
        </div>
      </div>
    </div>

    <!-- 日志表格 -->
    <div class="glass-card flex-1 flex flex-col min-h-0">
      <!-- 表格头部 -->
      <div class="flex items-center justify-between px-6 py-4 border-b border-white/5">
        <div class="flex items-center gap-2">
          <div class="w-2 h-2 rounded-full bg-electric-blue animate-pulse"></div>
          <span class="text-slate-300 font-medium">操作日志列表</span>
        </div>
        <div class="flex items-center gap-2 text-xs text-slate-500">
          <span>实时更新</span>
          <span class="w-1.5 h-1.5 rounded-full bg-status-success"></span>
        </div>
      </div>

      <!-- 表格内容 -->
      <div class="flex-1 overflow-auto" v-loading="loading" element-loading-text="数据加载中..." element-loading-background="rgba(15, 23, 42, 0.9)">
        <table class="w-full log-table">
          <thead class="sticky top-0 z-10 bg-[#0f172a]/80 backdrop-blur-sm">
            <tr class="text-left border-b border-white/10">
              <th class="px-4 py-3 text-xs font-medium text-slate-400 uppercase tracking-wider w-16">ID</th>
              <th class="px-4 py-3 text-xs font-medium text-slate-400 uppercase tracking-wider w-32">操作人</th>
              <th class="px-4 py-3 text-xs font-medium text-slate-400 uppercase tracking-wider w-28">模块</th>
              <th class="px-4 py-3 text-xs font-medium text-slate-400 uppercase tracking-wider min-w-[200px]">操作</th>
              <th class="px-4 py-3 text-xs font-medium text-slate-400 uppercase tracking-wider w-36">IP地址</th>
              <th class="px-4 py-3 text-xs font-medium text-slate-400 uppercase tracking-wider w-44 text-right">时间</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr
              v-for="row in tableData"
              :key="row.id"
              class="hover:bg-white/5 transition-colors group"
            >
              <!-- ID -->
              <td class="px-4 py-4">
                <span class="text-slate-500 font-mono text-sm">#{{ row.id }}</span>
              </td>

              <!-- 操作人 -->
              <td class="px-4 py-4">
                <div class="flex items-center gap-2">
                  <div class="w-7 h-7 rounded-lg bg-electric-blue/10 flex items-center justify-center border border-electric-blue/20 shrink-0">
                    <span class="text-electric-blue text-xs font-bold">{{ getInitials(row.username) }}</span>
                  </div>
                  <span class="text-slate-50 font-medium truncate">{{ row.username }}</span>
                </div>
              </td>

              <!-- 模块 -->
              <td class="px-4 py-4">
                <span class="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-electric-blue/10 text-electric-blue border border-electric-blue/20 whitespace-nowrap">
                  {{ row.module || '系统' }}
                </span>
              </td>

              <!-- 动作 -->
              <td class="px-4 py-4">
                <div class="flex items-center gap-2 min-w-0">
                  <span :class="['w-2 h-2 rounded-full shrink-0', getActionDotClass(row.action)]"></span>
                  <span :class="['text-sm font-medium truncate', getActionClass(row.action)]" :title="row.action">
                    {{ row.action }}
                  </span>
                </div>
              </td>

              <!-- IP -->
              <td class="px-4 py-4">
                <span class="text-slate-500 font-mono text-sm whitespace-nowrap">{{ row.ip || '-' }}</span>
              </td>

              <!-- 时间 -->
              <td class="px-4 py-4 text-right">
                <span class="text-slate-400 text-sm whitespace-nowrap">{{ formatTime(row.createTime) }}</span>
              </td>
            </tr>
          </tbody>
        </table>

        <!-- 空状态 -->
        <div v-if="!loading && tableData.length === 0" class="flex flex-col items-center justify-center py-20">
          <div class="w-16 h-16 rounded-2xl bg-slate-800/50 flex items-center justify-center mb-4">
            <svg class="w-8 h-8 text-slate-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5">
              <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
          </div>
          <p class="text-slate-500">暂无日志记录</p>
        </div>
      </div>

      <!-- 分页器 -->
      <div class="px-6 py-4 border-t border-white/5 flex items-center justify-between">
        <span class="text-sm text-slate-500">
          显示第 <span class="text-slate-300">{{ (pagination.page - 1) * pagination.size + 1 }}</span> 到 <span class="text-slate-300">{{ Math.min(pagination.page * pagination.size, total) }}</span> 条，共 <span class="text-slate-300">{{ total }}</span> 条
        </span>
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="sizes, prev, pager, next"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
          class="tech-pagination"
          popper-class="tech-pagination-popper"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { logApi } from '@/api/modules'

// 加载状态
const loading = ref(false)

// 表格数据
const tableData = ref([])
const total = ref(0)

// 日期范围
const dateRange = ref([])

// 搜索表单
const searchForm = reactive({
  username: ''
})

// 分页参数
const pagination = reactive({
  page: 1,
  size: 10
})

// 计算今日操作数
const todayCount = computed(() => {
  const today = new Date().toDateString()
  return tableData.value.filter(log => {
    if (!log.createTime) return false
    return new Date(log.createTime).toDateString() === today
  }).length
})

// 计算敏感操作数
const dangerCount = computed(() => {
  const dangerKeywords = ['删除', '重置', '清空', '注销']
  return tableData.value.filter(log => {
    if (!log.action) return false
    return dangerKeywords.some(keyword => log.action.includes(keyword))
  }).length
})

// 获取姓名首字母
const getInitials = (username) => {
  if (!username) return '?'
  return username.charAt(0).toUpperCase()
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 获取动作样式类
const getActionClass = (action) => {
  if (!action) return 'text-slate-400'
  const dangerKeywords = ['删除', '重置', '清空', '注销']
  const warningKeywords = ['修改', '更新', '编辑']

  if (dangerKeywords.some(keyword => action.includes(keyword))) {
    return 'text-status-danger'
  } else if (warningKeywords.some(keyword => action.includes(keyword))) {
    return 'text-status-warning'
  }
  return 'text-status-success'
}

// 获取动作圆点样式类
const getActionDotClass = (action) => {
  if (!action) return 'bg-slate-600'
  const dangerKeywords = ['删除', '重置', '清空', '注销']
  const warningKeywords = ['修改', '更新', '编辑']

  if (dangerKeywords.some(keyword => action.includes(keyword))) {
    return 'bg-status-danger'
  } else if (warningKeywords.some(keyword => action.includes(keyword))) {
    return 'bg-status-warning'
  }
  return 'bg-status-success'
}

// 获取日志列表
const fetchLogList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      username: searchForm.username || undefined
    }

    // 添加日期范围参数
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }

    const res = await logApi.getList(params)

    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取日志列表失败:', error)
    ElMessage.error('获取日志列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchLogList()
}

// 重置
const handleReset = () => {
  searchForm.username = ''
  dateRange.value = []
  pagination.page = 1
  fetchLogList()
}

// 页码改变
const handlePageChange = (page) => {
  pagination.page = page
  fetchLogList()
}

// 每页条数改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchLogList()
}

// 页面加载时获取数据
onMounted(() => {
  fetchLogList()
})
</script>

<style scoped>
/* 表格样式 */
.log-table {
  table-layout: fixed;
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
}

.log-table th,
.log-table td {
  overflow: hidden;
  text-overflow: ellipsis;
}

.log-table tbody tr {
  height: 56px;
}

/* 按钮样式 */
.btn-primary {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: 1px solid rgba(59, 130, 246, 0.3);
  border-radius: 8px;
  padding: 8px 16px;
  color: #ffffff;
  font-weight: 500;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.btn-secondary {
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 8px 16px;
  color: #94a3b8;
  font-weight: 500;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-secondary:hover {
  background: rgba(51, 65, 85, 0.8);
  color: #f1f5f9;
  border-color: rgba(255, 255, 255, 0.2);
}

/* 日期选择器样式 */
:deep(.tech-date-picker) {
  background: transparent;
}

:deep(.tech-date-picker .el-input__wrapper) {
  background: rgba(15, 23, 42, 0.6) !important;
  border: 1px solid rgba(59, 130, 246, 0.2) !important;
  border-radius: 8px !important;
  box-shadow: none !important;
  padding: 4px 12px !important;
}

:deep(.tech-date-picker .el-range-input) {
  color: #f1f5f9 !important;
  background: transparent !important;
  font-size: 14px;
}

:deep(.tech-date-picker .el-range-separator) {
  color: #64748b !important;
}

:deep(.tech-date-picker .el-range__close-icon) {
  color: #64748b !important;
}

:deep(.tech-date-picker .el-range__icon) {
  color: #3b82f6 !important;
}

/* 搜索输入框样式 */
:deep(.tech-search-input .el-input__wrapper) {
  background: rgba(15, 23, 42, 0.6) !important;
  border: 1px solid rgba(59, 130, 246, 0.2) !important;
  border-radius: 8px !important;
  box-shadow: none !important;
}

:deep(.tech-search-input .el-input__inner) {
  color: #f1f5f9 !important;
  font-size: 14px;
}

:deep(.tech-search-input .el-input__inner::placeholder) {
  color: #64748b !important;
}

/* 表格样式 */
:deep(.el-loading-mask) {
  background: rgba(15, 23, 42, 0.9) !important;
}

:deep(.el-loading-text) {
  color: #94a3b8 !important;
}

/* 分页器样式 */
:deep(.tech-pagination) {
  background: transparent;
}

:deep(.tech-pagination .el-pagination__total) {
  color: #64748b !important;
}

:deep(.tech-pagination .btn-prev),
:deep(.tech-pagination .btn-next) {
  background: rgba(15, 23, 42, 0.6) !important;
  border: 1px solid rgba(59, 130, 246, 0.2) !important;
  color: #94a3b8 !important;
  border-radius: 6px !important;
}

:deep(.tech-pagination .btn-prev:hover),
:deep(.tech-pagination .btn-next:hover) {
  color: #3b82f6 !important;
  border-color: rgba(59, 130, 246, 0.4) !important;
}

:deep(.tech-pagination .el-pager li) {
  background: rgba(15, 23, 42, 0.6) !important;
  border: 1px solid rgba(59, 130, 246, 0.2) !important;
  color: #94a3b8 !important;
  border-radius: 6px !important;
  margin: 0 4px;
}

:deep(.tech-pagination .el-pager li:hover) {
  color: #3b82f6 !important;
  border-color: rgba(59, 130, 246, 0.4) !important;
}

:deep(.tech-pagination .el-pager li.active) {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%) !important;
  color: #ffffff !important;
  border-color: #3b82f6 !important;
}

:deep(.tech-pagination .el-pagination__sizes .el-select .el-input__wrapper) {
  background: rgba(15, 23, 42, 0.6) !important;
  border: 1px solid rgba(59, 130, 246, 0.2) !important;
  border-radius: 6px !important;
}

:deep(.tech-pagination .el-pagination__sizes .el-select .el-input__inner) {
  color: #94a3b8 !important;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: rgba(15, 23, 42, 0.3);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: rgba(59, 130, 246, 0.3);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(59, 130, 246, 0.5);
}
</style>
