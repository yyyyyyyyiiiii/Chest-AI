<template>
  <div class="p-8">
    <!-- 页面标题 -->
    <div class="mb-8">
      <h1 class="text-3xl font-bold text-slate-50 mb-2">用户管理</h1>
      <p class="text-slate-400">管理系统用户、查看在线状态及权限配置</p>
    </div>

    <!-- 统计卡片 -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <div class="bg-slate-800/50 backdrop-blur-sm rounded-2xl p-6 border border-white/10">
        <div class="flex items-center gap-4">
          <div class="w-12 h-12 rounded-xl bg-electric-blue/20 flex items-center justify-center">
            <svg class="w-6 h-6 text-electric-blue" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
            </svg>
          </div>
          <div>
            <p class="text-sm text-slate-400">总用户数</p>
            <p class="text-2xl font-bold text-slate-50">{{ totalUsers }}</p>
          </div>
        </div>
      </div>

      <div class="bg-slate-800/50 backdrop-blur-sm rounded-2xl p-6 border border-white/10">
        <div class="flex items-center gap-4">
          <div class="w-12 h-12 rounded-xl bg-status-success/20 flex items-center justify-center">
            <svg class="w-6 h-6 text-status-success" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5.636 18.364a9 9 0 010-12.728m12.728 0a9 9 0 010 12.728m-9.9-2.829a5 5 0 010-7.07m7.072 0a5 5 0 010 7.07M13 12a1 1 0 11-2 0 1 1 0 012 0z" />
            </svg>
          </div>
          <div>
            <p class="text-sm text-slate-400">在线用户</p>
            <p class="text-2xl font-bold text-slate-50">{{ onlineUsers.length }}</p>
          </div>
        </div>
      </div>

      <div class="bg-slate-800/50 backdrop-blur-sm rounded-2xl p-6 border border-white/10">
        <div class="flex items-center gap-4">
          <div class="w-12 h-12 rounded-xl bg-status-warning/20 flex items-center justify-center">
            <svg class="w-6 h-6 text-status-warning" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
            </svg>
          </div>
          <div>
            <p class="text-sm text-slate-400">管理员</p>
            <p class="text-2xl font-bold text-slate-50">{{ adminCount }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 标签页切换 -->
    <div class="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-white/10 overflow-hidden">
      <div class="border-b border-white/10">
        <div class="flex">
          <button
            @click="activeTab = 'all'"
            :class="[
              'px-6 py-4 text-sm font-medium transition-colors relative',
              activeTab === 'all' ? 'text-electric-blue' : 'text-slate-400 hover:text-slate-200'
            ]"
          >
            所有用户
            <span v-if="activeTab === 'all'" class="absolute bottom-0 left-0 right-0 h-0.5 bg-electric-blue"></span>
          </button>
          <button
            @click="activeTab = 'online'"
            :class="[
              'px-6 py-4 text-sm font-medium transition-colors relative',
              activeTab === 'online' ? 'text-electric-blue' : 'text-slate-400 hover:text-slate-200'
            ]"
          >
            在线用户
            <span v-if="onlineUsers.length > 0" class="ml-2 px-2 py-0.5 text-xs bg-status-success/20 text-status-success rounded-full">
              {{ onlineUsers.length }}
            </span>
            <span v-if="activeTab === 'online'" class="absolute bottom-0 left-0 right-0 h-0.5 bg-electric-blue"></span>
          </button>
        </div>
      </div>

      <!-- 所有用户列表 -->
      <div v-if="activeTab === 'all'" class="p-6">
        <!-- 搜索和筛选 -->
        <div class="flex gap-4 mb-6">
          <div class="flex-1 relative">
            <input
              v-model="searchQuery"
              type="text"
              placeholder="搜索用户名或真实姓名..."
              class="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-2.5 pl-10 text-slate-200 placeholder-slate-500 focus:outline-none focus:border-electric-blue/50"
            />
            <svg class="w-5 h-5 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
          </div>
          <select
            v-model="roleFilter"
            class="bg-slate-900/50 border border-white/10 rounded-xl px-4 py-2.5 text-slate-200 focus:outline-none focus:border-electric-blue/50"
          >
            <option value="">所有角色</option>
            <option value="ADMIN">管理员</option>
            <option value="DOCTOR">医生</option>
            <option value="USER">普通用户</option>
          </select>
          <button
            @click="refreshUsers"
            :disabled="loading"
            class="px-4 py-2.5 bg-slate-700/50 hover:bg-slate-700 text-slate-200 rounded-xl transition-colors flex items-center gap-2"
          >
            <svg :class="['w-5 h-5', loading && 'animate-spin']" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
            </svg>
            刷新
          </button>
        </div>

        <!-- 用户表格 -->
        <div class="overflow-x-auto">
          <table class="w-full">
            <thead>
              <tr class="border-b border-white/10">
                <th class="text-left py-3 px-4 text-sm font-medium text-slate-400">用户ID</th>
                <th class="text-left py-3 px-4 text-sm font-medium text-slate-400">用户名</th>
                <th class="text-left py-3 px-4 text-sm font-medium text-slate-400">真实姓名</th>
                <th class="text-left py-3 px-4 text-sm font-medium text-slate-400">角色</th>
                <th class="text-left py-3 px-4 text-sm font-medium text-slate-400">状态</th>
                <th class="text-left py-3 px-4 text-sm font-medium text-slate-400">创建时间</th>
                <th class="text-left py-3 px-4 text-sm font-medium text-slate-400">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in filteredUsers" :key="user.id" class="border-b border-white/5 hover:bg-white/5 transition-colors">
                <td class="py-3 px-4 text-sm text-slate-300">{{ user.id }}</td>
                <td class="py-3 px-4 text-sm text-slate-200 font-medium">{{ user.username }}</td>
                <td class="py-3 px-4 text-sm text-slate-300">{{ user.realName || '-' }}</td>
                <td class="py-3 px-4">
                  <span :class="[
                    'px-2 py-1 text-xs font-medium rounded-full',
                    user.role === 'ADMIN' ? 'bg-status-warning/20 text-status-warning' : 
                    user.role === 'DOCTOR' ? 'bg-electric-blue/20 text-electric-blue' : 
                    'bg-slate-600/20 text-slate-400'
                  ]">
                    {{ getRoleLabel(user.role) }}
                  </span>
                </td>
                <td class="py-3 px-4">
                  <span :class="[
                    'px-2 py-1 text-xs font-medium rounded-full flex items-center gap-1 w-fit',
                    isUserOnline(user.id) ? 'bg-status-success/20 text-status-success' : 'bg-slate-600/20 text-slate-400'
                  ]">
                    <span :class="['w-1.5 h-1.5 rounded-full', isUserOnline(user.id) ? 'bg-status-success animate-pulse' : 'bg-slate-500']"></span>
                    {{ isUserOnline(user.id) ? '在线' : '离线' }}
                  </span>
                </td>
                <td class="py-3 px-4 text-sm text-slate-400">{{ formatDate(user.createTime) }}</td>
                <td class="py-3 px-4">
                  <div class="flex gap-2">
                    <button
                      @click="handleEditRole(user)"
                      :disabled="user.id === currentUserId"
                      class="px-3 py-1.5 text-xs bg-electric-blue/20 text-electric-blue hover:bg-electric-blue/30 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                      title="修改权限"
                    >
                      修改权限
                    </button>
                    <button
                      v-if="isUserOnline(user.id) && user.id !== currentUserId"
                      @click="handleKickout(user)"
                      class="px-3 py-1.5 text-xs bg-status-danger/20 text-status-danger hover:bg-status-danger/30 rounded-lg transition-colors"
                    >
                      踢下线
                    </button>
                    <button
                      v-if="user.id !== currentUserId"
                      @click="handleDelete(user)"
                      class="px-3 py-1.5 text-xs bg-slate-600/20 text-slate-400 hover:bg-slate-600/30 rounded-lg transition-colors"
                    >
                      删除
                    </button>
                  </div>
                </td>
              </tr>
              <tr v-if="filteredUsers.length === 0">
                <td colspan="7" class="py-8 text-center text-slate-500">
                  暂无用户数据
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 分页 -->
        <div class="flex items-center justify-between mt-6 pt-6 border-t border-white/10">
          <p class="text-sm text-slate-400">
            显示 {{ filteredUsers.length }} 条，共 {{ totalUsers }} 条
          </p>
          <div class="flex gap-2">
            <button
              @click="currentPage--"
              :disabled="currentPage <= 1"
              class="px-4 py-2 bg-slate-700/50 hover:bg-slate-700 disabled:opacity-50 disabled:cursor-not-allowed text-slate-200 rounded-lg transition-colors"
            >
              上一页
            </button>
            <span class="px-4 py-2 text-slate-300">{{ currentPage }} / {{ totalPages }}</span>
            <button
              @click="currentPage++"
              :disabled="currentPage >= totalPages"
              class="px-4 py-2 bg-slate-700/50 hover:bg-slate-700 disabled:opacity-50 disabled:cursor-not-allowed text-slate-200 rounded-lg transition-colors"
            >
              下一页
            </button>
          </div>
        </div>
      </div>

      <!-- 在线用户列表 -->
      <div v-else class="p-6">
        <div class="flex items-center justify-between mb-6">
          <p class="text-slate-400">
            当前共有 <span class="text-status-success font-bold">{{ onlineUsers.length }}</span> 位用户在线
          </p>
          <button
            @click="refreshOnlineUsers"
            :disabled="loading"
            class="px-4 py-2 bg-slate-700/50 hover:bg-slate-700 text-slate-200 rounded-lg transition-colors flex items-center gap-2"
          >
            <svg :class="['w-4 h-4', loading && 'animate-spin']" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
            </svg>
            刷新
          </button>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          <div
            v-for="userId in onlineUserIds"
            :key="userId"
            class="bg-slate-900/50 rounded-xl p-4 border border-white/10 flex items-center justify-between"
          >
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-full bg-gradient-to-br from-electric-blue to-status-success flex items-center justify-center text-white font-bold text-sm">
                {{ getUserInitials(userId) }}
              </div>
              <div>
                <p class="text-sm font-medium text-slate-200">{{ getUserDisplayName(userId) }}</p>
                <p class="text-xs text-slate-500">ID: {{ userId }}</p>
              </div>
            </div>
            <div class="flex items-center gap-3">
              <span class="w-2 h-2 bg-status-success rounded-full animate-pulse"></span>
              <button
                v-if="String(userId) !== String(currentUserId)"
                @click="handleKickoutById(userId)"
                class="px-3 py-1.5 text-xs bg-status-danger/20 text-status-danger hover:bg-status-danger/30 rounded-lg transition-colors"
              >
                踢下线
              </button>
            </div>
          </div>
          <div v-if="onlineUsers.length === 0" class="col-span-full py-8 text-center text-slate-500">
            暂无在线用户
          </div>
        </div>
      </div>
    </div>

    <!-- 修改权限弹窗 -->
    <div v-if="showRoleModal" class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50" @click.self="showRoleModal = false">
      <div class="bg-slate-800 rounded-2xl p-6 border border-white/10 w-full max-w-md">
        <h3 class="text-xl font-bold text-slate-50 mb-4">修改用户权限</h3>
        <p class="text-slate-400 mb-6">
          用户：{{ editingUser?.realName || editingUser?.username }} (ID: {{ editingUser?.id }})
        </p>
        <div class="mb-6">
          <label class="block text-sm font-medium text-slate-400 mb-2">选择角色</label>
          <select
            v-model="selectedRole"
            class="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-slate-200 focus:outline-none focus:border-electric-blue/50"
          >
            <option value="ADMIN">管理员</option>
            <option value="DOCTOR">医生</option>
            <option value="USER">普通用户</option>
          </select>
        </div>
        <div class="flex gap-3 justify-end">
          <button
            @click="showRoleModal = false"
            class="px-4 py-2 bg-slate-700/50 hover:bg-slate-700 text-slate-200 rounded-lg transition-colors"
          >
            取消
          </button>
          <button
            @click="confirmEditRole"
            :disabled="updatingRole"
            class="px-4 py-2 bg-electric-blue hover:bg-electric-blue/80 text-white rounded-lg transition-colors disabled:opacity-50"
          >
            <svg v-if="updatingRole" class="animate-spin -ml-1 mr-2 h-4 w-4 text-white inline" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            确认修改
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores'
import { userApi } from '@/api/modules'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()

// 状态
const activeTab = ref('all')
const loading = ref(false)
const users = ref([])
const onlineUsers = ref([])
const searchQuery = ref('')
const roleFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

// 弹窗状态
const showRoleModal = ref(false)
const editingUser = ref(null)
const selectedRole = ref('')
const updatingRole = ref(false)

// 当前用户ID
const currentUserId = computed(() => userStore.currentUser?.id)

// 计算属性
const totalUsers = computed(() => users.value.length)

const adminCount = computed(() => {
  return users.value.filter(u => u.role === 'ADMIN').length
})

const onlineUserIds = computed(() => {
  return onlineUsers.value.map(u => u.userId)
})

const filteredUsers = computed(() => {
  let result = users.value

  // 搜索筛选
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(u =>
      u.username?.toLowerCase().includes(query) ||
      u.realName?.toLowerCase().includes(query)
    )
  }

  // 角色筛选
  if (roleFilter.value) {
    result = result.filter(u => u.role === roleFilter.value)
  }

  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

const totalPages = computed(() => {
  let count = users.value.length
  if (searchQuery.value || roleFilter.value) {
    count = filteredUsers.value.length
  }
  return Math.ceil(count / pageSize.value) || 1
})

// 方法
const getRoleLabel = (role) => {
  const roleMap = {
    'ADMIN': '管理员',
    'DOCTOR': '医生',
    'USER': '用户'
  }
  return roleMap[role] || role
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const isUserOnline = (userId) => {
  return onlineUserIds.value.some(id => String(id) === String(userId))
}

const getUserDisplayName = (userId) => {
  const user = users.value.find(u => String(u.id) === String(userId))
  return user?.realName || user?.username || `用户${userId}`
}

const getUserInitials = (userId) => {
  const name = getUserDisplayName(userId)
  return name.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2)
}

const refreshUsers = async () => {
  loading.value = true
  try {
    const response = await userApi.getAllUsers()
    users.value = response.data || []
    ElMessage.success('用户列表已刷新')
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const refreshOnlineUsers = async () => {
  loading.value = true
  try {
    const response = await userApi.getOnlineUsers()
    onlineUsers.value = response.data || []
    console.log('在线用户:', onlineUsers.value)
    ElMessage.success('在线用户列表已刷新')
  } catch (error) {
    console.error('获取在线用户失败:', error)
    ElMessage.error('获取在线用户失败')
  } finally {
    loading.value = false
  }
}

const handleEditRole = (user) => {
  editingUser.value = user
  selectedRole.value = user.role
  showRoleModal.value = true
}

const confirmEditRole = async () => {
  if (!editingUser.value) return
  
  updatingRole.value = true
  try {
    await userApi.updateUserRole(editingUser.value.id, selectedRole.value)
    ElMessage.success('用户权限已更新')
    showRoleModal.value = false
    await refreshUsers()
    await refreshOnlineUsers()
  } catch (error) {
    console.error('更新权限失败:', error)
    ElMessage.error(error.message || '更新权限失败')
  } finally {
    updatingRole.value = false
  }
}

const handleKickout = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定要将用户 "${user.realName || user.username}" 踢下线吗？`,
      '确认踢人',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await userApi.kickoutUser(user.id)
    ElMessage.success('用户已被踢下线')
    await refreshOnlineUsers()
    await refreshUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('踢人失败:', error)
      ElMessage.error(error.message || '踢人失败')
    }
  }
}

const handleKickoutById = async (userId) => {
  try {
    const userName = getUserDisplayName(userId)
    await ElMessageBox.confirm(
      `确定要将用户 "${userName}" 踢下线吗？`,
      '确认踢人',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await userApi.kickoutUser(userId)
    ElMessage.success('用户已被踢下线')
    await refreshOnlineUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('踢人失败:', error)
      ElMessage.error(error.message || '踢人失败')
    }
  }
}

const handleDelete = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 "${user.realName || user.username}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'danger'
      }
    )

    await userApi.deleteUser(user.id)
    ElMessage.success('用户已删除')
    await refreshUsers()
    await refreshOnlineUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 初始化
onMounted(() => {
  refreshUsers()
  refreshOnlineUsers()
})
</script>
