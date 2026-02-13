import { defineStore } from 'pinia'
import { ref } from 'vue'
import { userApi } from '@/api/modules'

// Token 存储键名
const TOKEN_KEY = 'chestai_token'

/**
 * 用户 Store
 */
export const useUserStore = defineStore('user', () => {
  // ============ State ============
  const currentUser = ref(null)
  const loading = ref(false)
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')

  // ============ Actions ============
  
  /**
   * 用户登录
   */
  async function login(credentials) {
    loading.value = true
    try {
      const response = await userApi.login(credentials)
      const { token: jwtToken, userInfo } = response.data
      
      // 保存 token
      token.value = jwtToken
      localStorage.setItem(TOKEN_KEY, jwtToken)
      
      // 设置用户信息
      currentUser.value = userInfo
      
      return response
    } catch (error) {
      console.error('登录失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  /**
   * 用户登出
   */
  function logout() {
    token.value = ''
    currentUser.value = null
    localStorage.removeItem(TOKEN_KEY)
  }
  
  /**
   * 检查是否已登录
   */
  function isLoggedIn() {
    return !!token.value
  }
  
  /**
   * 获取当前用户信息
   */
  async function fetchCurrentUser() {
    if (!isLoggedIn()) {
      return null
    }
    
    loading.value = true
    try {
      const response = await userApi.getCurrentUser()
      currentUser.value = response.data
      return currentUser.value
    } catch (error) {
      console.error('获取用户信息失败:', error)
      // Token可能已过期，清除登录状态
      logout()
      return null
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取用户显示名称
   */
  function getDisplayName() {
    return currentUser.value?.realName || currentUser.value?.username || 'Unknown'
  }

  /**
   * 获取用户名首字母缩写
   */
  function getInitials() {
    const name = currentUser.value?.realName || currentUser.value?.username || 'U'
    return name.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2)
  }

  /**
   * 获取角色显示名称
   */
  function getRoleLabel() {
    const roleMap = {
      'ADMIN': 'Administrator',
      'DOCTOR': 'Radiologist'
    }
    return roleMap[currentUser.value?.role] || currentUser.value?.role || 'User'
  }

  /**
   * 检查是否为管理员
   */
  function isAdmin() {
    return currentUser.value?.role === 'ADMIN'
  }

  /**
   * 检查是否有指定角色
   */
  function hasRole(role) {
    return currentUser.value?.role === role
  }

  return {
    // State
    currentUser,
    loading,
    token,
    // Actions
    login,
    logout,
    isLoggedIn,
    fetchCurrentUser,
    getDisplayName,
    getInitials,
    getRoleLabel,
    isAdmin,
    hasRole
  }
})
