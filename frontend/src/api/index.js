import axios from 'axios'

// 创建 axios 实例
const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    console.log('API请求:', config.method?.toUpperCase(), config.url, config.data || config.params);
    // 添加 Token
    const token = localStorage.getItem('chestai_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('请求拦截器错误:', error);
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  (response) => {
    console.log('API响应:', response.config.url, response.data);
    
    // 如果是 blob 类型的响应（如下载 PDF），直接返回 response 对象
    if (response.config.responseType === 'blob') {
      return response
    }
    
    const res = response.data
    // 后端统一返回 Result 格式
    if (res.code === 200) {
      return res
    }
    // 业务错误
    console.error('API Error:', res.msg)
    return Promise.reject(new Error(res.msg || 'Error'))
  },
  (error) => {
    console.error('响应拦截器错误:', error.response?.status, error.response?.data || error.message);
    
    // 401 未认证，清除登录状态
    if (error.response?.status === 401) {
      localStorage.removeItem('chestai_token')
      window.location.href = '/login'
    }
    
    return Promise.reject(error)
  }
)

export default api
