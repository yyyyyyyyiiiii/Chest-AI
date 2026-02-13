import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/userStore'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: 'Login' }
  },
  {
    path: '/dashboard',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'dashboard' }
      },
      {
        path: 'queue',
        name: 'Queue',
        component: () => import('@/views/Queue.vue'),
        meta: { title: '任务队列', icon: 'queue' }
      },
      {
        path: 'diagnosis/:id?',
        name: 'Diagnosis',
        component: () => import('@/views/Diagnosis.vue'),
        meta: { title: '诊断报告', icon: 'report' }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/Settings.vue'),
        meta: { title: '系统设置', icon: 'settings' }
      },
      {
        path: 'test',
        name: 'Test',
        component: () => import('@/views/Test.vue'),
        meta: { title: '测试页面' }
      },
      {
        path: 'log',
        name: 'Log',
        component: () => import('@/views/Log.vue'),
        meta: { title: '系统日志', icon: 'document', requiredRole: 'ADMIN' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/UserManagement.vue'),
        meta: { title: '用户管理', icon: 'users', requiredRole: 'ADMIN' }
      }
    ]
  },
  // 全局诊断路由（方便直接访问）
  {
    path: '/diagnosis/:id',
    name: 'GlobalDiagnosis',
    component: () => import('@/views/Diagnosis.vue')
  },
  // 紧急诊断路由（用于故障排查）
  {
    path: '/emergency/:id',
    name: 'EmergencyDiagnosis',
    component: () => import('@/views/EmergencyDiagnosis.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  // 不需要登录的页面
  const publicPages = ['/login']
  const authRequired = !publicPages.includes(to.path)

  if (authRequired && !userStore.isLoggedIn()) {
    // 需要登录但未登录，重定向到登录页
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn()) {
    // 已登录用户访问登录页，重定向到仪表盘
    next('/dashboard')
  } else if (to.meta.requiredRole && !userStore.hasRole(to.meta.requiredRole)) {
    // 需要特定角色但没有该角色，重定向到仪表盘
    console.warn(`权限不足: 需要 ${to.meta.requiredRole} 角色`)
    next('/dashboard')
  } else {
    next()
  }
})

export default router
