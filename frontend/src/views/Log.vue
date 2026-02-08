<template>
  <div class="log-container">
    <!-- 搜索栏 -->
    <div class="search-section">
      <div class="search-wrapper">
        <!-- 日期选择器 -->
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="['00:00:00', '23:59:59']"
          class="dark-date-picker"
          popper-class="dark-date-popper"
        />

        <!-- 操作人搜索 -->
        <el-input
          v-model="searchForm.username"
          placeholder="搜索操作人..."
          class="dark-search-input"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <!-- 按钮组 -->
        <div class="button-group">
          <el-button type="primary" class="search-btn" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button class="reset-btn" @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </div>
      </div>
    </div>

    <!-- 日志表格 -->
    <div class="table-section" v-loading="loading" element-loading-text="加载中..." element-loading-background="rgba(15, 23, 42, 0.8)">
      <el-table
        :data="tableData"
        class="dark-table"
        :header-cell-class-name="'dark-header'"
        stripe
      >
        <!-- ID -->
        <el-table-column label="ID" width="100" align="center">
          <template #default="{ row }">
            <span class="log-id">#{{ row.id }}</span>
          </template>
        </el-table-column>

        <!-- 操作人 -->
        <el-table-column label="操作人" width="150" align="center">
          <template #default="{ row }">
            <span class="log-username">{{ row.username }}</span>
          </template>
        </el-table-column>

        <!-- 模块 -->
        <el-table-column label="模块" width="180" align="center">
          <template #default="{ row }">
            <el-tag class="module-tag" effect="dark">
              {{ row.module || '未知模块' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 动作 -->
        <el-table-column label="动作" min-width="200">
          <template #default="{ row }">
            <span :class="['log-action', getActionClass(row.action)]">
              {{ row.action }}
            </span>
          </template>
        </el-table-column>

        <!-- IP地址 -->
        <el-table-column label="IP地址" width="150" align="center">
          <template #default="{ row }">
            <span class="log-ip">{{ row.ip || '-' }}</span>
          </template>
        </el-table-column>

        <!-- 操作时间 -->
        <el-table-column label="操作时间" width="180" align="center">
          <template #default="{ row }">
            <span class="log-time">{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空数据提示 -->
      <el-empty v-if="!loading && tableData.length === 0" description="暂无日志数据" class="dark-empty" />

      <!-- 分页器 -->
      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
          class="dark-pagination"
          popper-class="dark-pagination-popper"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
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
  if (!action) return ''
  const dangerKeywords = ['删除', '重置', '清空', '注销']
  const warningKeywords = ['修改', '更新', '编辑']
  
  if (dangerKeywords.some(keyword => action.includes(keyword))) {
    return 'action-danger'
  } else if (warningKeywords.some(keyword => action.includes(keyword))) {
    return 'action-warning'
  }
  return 'action-success'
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
/* 容器 */
.log-container {
  padding: 24px;
  min-height: 100vh;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
}

/* 搜索栏 */
.search-section {
  margin-bottom: 24px;
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

/* 深色日期选择器 */
:deep(.dark-date-picker) {
  background: transparent !important;
}

:deep(.dark-date-picker .el-input__wrapper) {
  background: rgba(30, 41, 59, 0.8) !important;
  border: 1px solid rgba(59, 130, 246, 0.3) !important;
  border-radius: 8px !important;
  box-shadow: none !important;
}

:deep(.dark-date-picker .el-range-input) {
  color: #f1f5f9 !important;
  background: transparent !important;
}

:deep(.dark-date-picker .el-range-separator) {
  color: #64748b !important;
}

/* 深色搜索输入框 */
.dark-search-input {
  width: 240px;
}

:deep(.dark-search-input .el-input__wrapper) {
  background: rgba(30, 41, 59, 0.8) !important;
  border: 1px solid rgba(59, 130, 246, 0.3) !important;
  border-radius: 8px !important;
  box-shadow: none !important;
}

:deep(.dark-search-input .el-input__inner) {
  color: #f1f5f9 !important;
}

:deep(.dark-search-input .el-input__inner::placeholder) {
  color: #64748b !important;
}

:deep(.dark-search-input .el-icon) {
  color: #64748b !important;
}

/* 按钮组 */
.button-group {
  display: flex;
  gap: 12px;
}

.search-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%) !important;
  border: none !important;
  border-radius: 8px !important;
  padding: 12px 24px !important;
  font-weight: 500;
  transition: all 0.3s ease;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4) !important;
}

.reset-btn {
  background: rgba(30, 41, 59, 0.8) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 8px !important;
  padding: 12px 24px !important;
  color: #94a3b8 !important;
  transition: all 0.3s ease;
}

.reset-btn:hover {
  background: rgba(51, 65, 85, 0.8) !important;
  color: #f1f5f9 !important;
}

/* 表格区域 */
.table-section {
  background: rgba(30, 41, 59, 0.5);
  border: 1px solid rgba(59, 130, 246, 0.1);
  border-radius: 12px;
  padding: 24px;
  backdrop-filter: blur(10px);
}

/* 深色表格 */
:deep(.dark-table) {
  background: transparent !important;
  border: none !important;
}

:deep(.dark-table .el-table__header) {
  background: transparent !important;
}

:deep(.dark-header) {
  background: rgba(59, 130, 246, 0.1) !important;
  color: #94a3b8 !important;
  font-weight: 500;
  font-size: 13px;
  border-bottom: 1px solid rgba(59, 130, 246, 0.2) !important;
}

:deep(.dark-table .el-table__row) {
  background: transparent !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05) !important;
}

:deep(.dark-table .el-table__row:hover) td {
  background: rgba(59, 130, 246, 0.1) !important;
}

:deep(.dark-table td) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.05) !important;
}

/* 表格内容样式 */
.log-id {
  color: #64748b;
  font-size: 13px;
  font-family: 'Courier New', monospace;
}

.log-username {
  color: #f1f5f9;
  font-weight: 600;
  font-size: 14px;
}

.module-tag {
  background: rgba(59, 130, 246, 0.2) !important;
  border: 1px solid rgba(59, 130, 246, 0.4) !important;
  color: #60a5fa !important;
  font-weight: 500;
}

.log-action {
  font-size: 14px;
  font-weight: 500;
}

.action-danger {
  color: #f87171;
}

.action-warning {
  color: #fbbf24;
}

.action-success {
  color: #4ade80;
}

.log-ip {
  color: #64748b;
  font-size: 13px;
  font-family: 'Courier New', monospace;
}

.log-time {
  color: #94a3b8;
  font-size: 13px;
}

/* 空数据 */
.dark-empty :deep(.el-empty__description) {
  color: #64748b !important;
}

/* 分页器 */
.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

:deep(.dark-pagination) {
  background: transparent !important;
}

:deep(.dark-pagination .el-pagination__total) {
  color: #64748b !important;
}

:deep(.dark-pagination .el-pagination__jump) {
  color: #64748b !important;
}

:deep(.dark-pagination .el-input__wrapper) {
  background: rgba(30, 41, 59, 0.8) !important;
  border: 1px solid rgba(59, 130, 246, 0.3) !important;
}

:deep(.dark-pagination .el-input__inner) {
  color: #f1f5f9 !important;
}

:deep(.dark-pagination .btn-prev),
:deep(.dark-pagination .btn-next) {
  background: rgba(30, 41, 59, 0.8) !important;
  border: 1px solid rgba(59, 130, 246, 0.3) !important;
  color: #94a3b8 !important;
}

:deep(.dark-pagination .el-pager li) {
  background: rgba(30, 41, 59, 0.8) !important;
  border: 1px solid rgba(59, 130, 246, 0.3) !important;
  color: #94a3b8 !important;
}

:deep(.dark-pagination .el-pager li.active) {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%) !important;
  color: #ffffff !important;
  border-color: #3b82f6 !important;
}

/* Loading 样式 */
:deep(.el-loading-mask) {
  background: rgba(15, 23, 42, 0.8) !important;
}

:deep(.el-loading-text) {
  color: #94a3b8 !important;
}

/* 响应式 */
@media (max-width: 768px) {
  .search-wrapper {
    flex-direction: column;
    align-items: stretch;
  }

  .dark-search-input {
    width: 100%;
  }

  .button-group {
    justify-content: flex-end;
  }

  .table-section {
    padding: 16px;
    overflow-x: auto;
  }
}
</style>
