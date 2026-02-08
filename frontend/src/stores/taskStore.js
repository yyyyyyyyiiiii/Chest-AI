import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { taskApi, fileApi } from '@/api/modules'

/**
 * 诊断任务 Store
 */
export const useTaskStore = defineStore('task', () => {
  // ============ State ============
  const taskList = ref([])
  const currentTask = ref(null)
  const pagination = ref({
    current: 1,
    size: 10,
    total: 0
  })
  const loading = ref(false)
  const filters = ref({
    taskNo: '',
    status: ''
  })

  // ============ Getters ============
  // 待处理任务数量
  const pendingCount = computed(() => {
    return taskList.value.filter(t => t.status === 'WAITING' || t.status === 'PROCESSING').length
  })

  // 各状态统计
  const statusStats = computed(() => {
    const stats = {
      waiting: 0,
      processing: 0,
      completed: 0,
      confirmed: 0
    }
    taskList.value.forEach(task => {
      const key = task.status?.toLowerCase()
      if (stats.hasOwnProperty(key)) {
        stats[key]++
      }
    })
    return stats
  })

  // ============ Actions ============
  
  /**
   * 获取任务分页列表
   */
  async function fetchTaskPage(params = {}) {
    console.log('=== 开始获取任务列表 ===')
    console.log('传入参数:', params)
    
    loading.value = true
    try {
      const queryParams = {
        current: params.current || pagination.value.current,
        size: params.size || pagination.value.size,
        taskNo: params.taskNo ?? filters.value.taskNo,
        status: params.status ?? filters.value.status
      }
      
      // 清理空参数
      Object.keys(queryParams).forEach(key => {
        if (queryParams[key] === '' || queryParams[key] === null) {
          delete queryParams[key]
        }
      })
      
      console.log('实际查询参数:', queryParams)
      console.log('发送任务列表请求...')
      
      const response = await taskApi.getPage(queryParams)
      console.log('原始响应:', response)
      
      // 兼容不同响应格式
      let data = response;
      if (response?.data) {
        data = response.data;
        console.log('提取data字段:', data)
      }
      
      // MyBatis-Plus 分页格式: { records, total, size, current, pages }
      if (data?.records) {
        console.log('检测到MyBatis-Plus分页格式')
        console.log('records数量:', data.records.length)
        console.log('前3个任务示例:', data.records.slice(0, 3))
        taskList.value = data.records
        pagination.value = {
          current: data.current || 1,
          size: data.size || 10,
          total: data.total || 0
        }
      } else if (Array.isArray(data)) {
        console.log('检测到数组格式，长度:', data.length)
        taskList.value = data
        pagination.value = { 
          current: 1, 
          size: data.length, 
          total: data.length 
        }
      } else {
        console.log('未识别的数据格式:')
        console.log('- data类型:', typeof data)
        console.log('- data内容:', data)
        taskList.value = []
        pagination.value = { current: 1, size: 10, total: 0 }
      }
      
      console.log('最终任务列表长度:', taskList.value.length)
      console.log('分页信息:', pagination.value)
      console.log('统计信息:', statusStats.value)
      console.log('=== 任务列表获取完成 ===')
      
      return data
    } catch (error) {
      console.error('❌ 获取任务列表失败:', error)
      console.error('错误详情:', {
        message: error.message,
        response: error.response?.data,
        status: error.response?.status,
        stack: error.stack
      })
      taskList.value = []
      pagination.value = { current: 1, size: 10, total: 0 }
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 根据ID获取任务详情
   */
  async function fetchTaskById(id) {
    loading.value = true
    try {
      const data = await taskApi.getById(id)
      currentTask.value = data
      return data
    } catch (error) {
      console.error('获取任务详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建诊断任务
   */
  async function createTask(fileId) {
    console.log('=== 开始创建任务 ===')
    console.log('传入的fileId:', fileId)
    console.log('fileId类型:', typeof fileId)
    
    try {
      console.log('发送创建任务请求...')
      const requestData = { fileId: fileId }
      console.log('请求数据:', requestData)
      
      const data = await taskApi.create(requestData)
      console.log('任务创建API响应:', data)
      console.log('创建的任务ID:', data?.id)
      console.log('创建的任务编号:', data?.taskNo)
      
      // 刷新列表
      console.log('刷新任务列表...')
      await fetchTaskPage()
      console.log('=== 任务创建完成 ===')
      return data
    } catch (error) {
      console.error('❌ 创建任务失败:', error)
      console.error('错误详情:', {
        message: error.message,
        response: error.response?.data,
        status: error.response?.status
      })
      throw error
    }
  }

  /**
   * 更新任务状态
   */
  async function updateTaskStatus(id, status) {
    try {
      await taskApi.updateStatus(id, status)
      // 更新本地状态
      const task = taskList.value.find(t => t.id === id)
      if (task) {
        task.status = status
      }
      if (currentTask.value?.id === id) {
        currentTask.value.status = status
      }
    } catch (error) {
      console.error('更新任务状态失败:', error)
      throw error
    }
  }

  /**
   * 医生确认诊断结果
   */
  async function confirmDiagnosis(id, doctorJson = null) {
    try {
      await taskApi.confirm(id, doctorJson)
      // 更新本地状态
      if (currentTask.value?.id === id) {
        currentTask.value.status = 'CONFIRMED'
        currentTask.value.doctorJson = doctorJson
      }
      // 刷新列表
      await fetchTaskPage()
      return true
    } catch (error) {
      console.error('确认诊断失败:', error)
      throw error
    }
  }

  /**
   * 设置筛选条件
   */
  function setFilters(newFilters) {
    filters.value = { ...filters.value, ...newFilters }
  }

  /**
   * 重置状态
   */
  function reset() {
    taskList.value = []
    currentTask.value = null
    pagination.value = { current: 1, size: 10, total: 0 }
    filters.value = { taskNo: '', status: '' }
  }

  return {
    // State
    taskList,
    currentTask,
    pagination,
    loading,
    filters,
    // Getters
    pendingCount,
    statusStats,
    // Actions
    fetchTaskPage,
    fetchTaskById,
    createTask,
    updateTaskStatus,
    confirmDiagnosis,
    setFilters,
    reset
  }
})
