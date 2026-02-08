import { defineStore } from 'pinia'
import { ref } from 'vue'
import { fileApi } from '@/api/modules'
import api from '@/api'

/**
 * 文件 Store
 */
export const useFileStore = defineStore('file', () => {
  // ============ State ============
  const fileCache = ref({}) // 文件ID -> 文件信息的缓存
  const uploading = ref(false)
  const uploadProgress = ref(0)

  // ============ Actions ============
  
  /**
   * 根据ID获取文件信息（带缓存）
   */
  async function getFileById(id) {
    console.log('=== 开始获取文件信息 ===')
    console.log('文件ID:', id)
    
    if (!id) {
      console.log('⚠️ 文件ID为空')
      return null
    }
    
    // 检查缓存
    if (fileCache.value[id]) {
      console.log('从缓存获取文件信息:', fileCache.value[id])
      return fileCache.value[id]
    }
    
    try {
      console.log('发送文件详情请求...')
      const response = await fileApi.getById(id)
      console.log('文件详情响应:', response)
      
      // 兼容不同响应格式
      let data = response;
      if (response?.data) {
        data = response.data;
        console.log('提取data字段:', data)
      }
      
      // 存入缓存
      fileCache.value[id] = data
      console.log('=== 文件信息获取完成 ===')
      return data
    } catch (error) {
      console.error('❌ 获取文件信息失败:', error)
      console.error('错误详情:', {
        message: error.message,
        response: error.response?.data,
        status: error.response?.status
      })
      return null
    }
  }

  /**
   * 上传文件
   */
  async function uploadFile(file) {
    console.log('=== 开始文件上传 ===')
    console.log('文件信息:', {
      name: file.name,
      size: file.size,
      type: file.type
    })
    
    uploading.value = true
    uploadProgress.value = 0
    
    try {
      const formData = new FormData()
      formData.append('file', file)
      
      console.log('发送上传请求...')
      const response = await api.post('/file/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
        onUploadProgress: (progressEvent) => {
          const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total)
          uploadProgress.value = progress
          console.log(`上传进度: ${progress}%`)
        }
      })
      
      console.log('上传响应:', response)
      console.log('=== 文件上传完成 ===')
      return response
    } catch (error) {
      console.error('❌ 文件上传失败:', error)
      console.error('错误详情:', {
        message: error.message,
        response: error.response?.data,
        status: error.response?.status
      })
      throw error
    } finally {
      uploading.value = false
      uploadProgress.value = 0
    }
  }

  /**
   * 清除缓存
   */
  function clearCache() {
    fileCache.value = {}
  }

  return {
    // State
    fileCache,
    uploading,
    uploadProgress,
    // Actions
    getFileById,
    uploadFile,
    clearCache
  }
})
