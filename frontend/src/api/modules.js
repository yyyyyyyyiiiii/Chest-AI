import api from './index'

/**
 * 诊断任务 API
 */
export const taskApi = {
  // 分页查询任务列表
  getPage(params) {
    return api.get('/task/page', { params })
  },

  // 根据 ID 获取任务详情
  getById(id) {
    return api.get(`/task/${id}`)
  },

  // 根据任务编号查询
  getByTaskNo(taskNo) {
    return api.get(`/task/no/${taskNo}`)
  },

  // 创建诊断任务
  create(data) {
    return api.post('/task', data)
  },

  // 更新任务
  update(data) {
    return api.put('/task', data)
  },

  // 更新任务状态
  updateStatus(id, status) {
    return api.put(`/task/${id}/status`, null, { params: { status } })
  },

  // 医生确认诊断
  confirm(id, doctorJson) {
    return api.post(`/task/${id}/confirm`, doctorJson)
  },

  // 发起 AI 诊断 (新逻辑)
  diagnose(qo) {
    return api.post('/task/diagnose', qo)
  },

  // 删除任务
  delete(id) {
    return api.delete(`/task/${id}`)
  },

  // 导出诊断报告 PDF（返回 blob 数据）
  exportPdf(id) {
    return api.get(`/task/${id}/export-pdf`, {
      responseType: 'blob'
    })
  },

  // 获取诊断报告 PDF 预览 URL（用于 KKFileView）
  getPreviewUrl(id) {
    return api.get(`/task/${id}/preview-pdf`)
  },

  // AI 一键分析（调用 Coze 工作流）
  aiAnalyze(id) {
    return api.post(`/task/${id}/ai-analyze`)
  }
}

/**
 * 文件 API
 */
export const fileApi = {
  // 分页查询
  getPage(params) {
    return api.get('/file/page', { params })
  },

  // 根据 ID 获取
  getById(id) {
    return api.get(`/file/${id}`)
  },

  // 上传文件（需要特殊处理）
  upload(file, onProgress) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress: (e) => {
        if (onProgress) {
          onProgress(Math.round((e.loaded * 100) / e.total))
        }
      }
    })
  }
}

/**
 * 用户 API
 */
export const userApi = {
  // 分页查询
  getPage(params) {
    return api.get('/user/page', { params })
  },

  // 根据 ID 获取
  getById(id) {
    return api.get(`/user/${id}`)
  },

  // 获取当前用户
  getCurrentUser() {
    return api.get('/user/current')
  },

  // 用户登录
  login(credentials) {
    return api.post('/user/login', credentials)
  },

  // 用户注册
  register(data) {
    return api.post('/user/register', data)
  },

  // 获取验证码
  getCaptcha() {
    return api.get('/user/captcha')
  },

  // 用户登出
  logout() {
    return api.post('/user/logout')
  },

  // 获取所有用户列表
  getAllUsers() {
    return api.get('/user/list')
  },

  // 获取在线用户列表
  getOnlineUsers() {
    return api.get('/user/online')
  },

  // 检查用户是否在线
  checkUserOnline(userId) {
    return api.get(`/user/online/${userId}`)
  },

  // 踢人下线（管理员）
  kickoutUser(userId) {
    return api.post(`/user/kickout/${userId}`)
  },

  // 更新用户权限（管理员）
  updateUserRole(userId, role) {
    return api.put(`/user/${userId}/role`, { role })
  },

  // 新增用户
  createUser(data) {
    return api.post('/user', data)
  },

  // 更新用户
  updateUser(data) {
    return api.put('/user', data)
  },

  // 删除用户
  deleteUser(id) {
    return api.delete(`/user/${id}`)
  },

  // 批量删除用户
  deleteUsers(ids) {
    return api.delete('/user/batch', { data: ids })
  }
}

/**
 * 字典 API
 */
export const dictApi = {
  // 根据类型获取字典列表
  getByType(typeCode) {
    return api.get(`/dict/type/${typeCode}`)
  }
}

/**
 * 日志 API
 */
export const logApi = {
  // 获取日志列表
  getList(params) {
    return api.get('/log/list', { params })
  }
}
