<template>
  <div class="login-container">
    <!-- 深邃放射状背景 -->
    <div class="background-radial"></div>
    
    <!-- 登录卡片 -->
    <div class="login-card">
      <!-- Logo 区域 -->
      <div class="logo-section">
        <div class="logo-container">
          <!-- 呼吸灯效果圆环 -->
          <div class="breathing-ring">
            <div class="ring-inner"></div>
            <div class="ring-outer"></div>
          </div>
          
          <!-- 心跳波动SVG -->
          <div class="heartbeat-logo">
            <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
              <!-- 心电图波形 -->
              <path d="M8 32L16 32L20 20L24 44L28 32L36 32L40 18L44 46L48 32L56 32" 
                    stroke="#3b82f6" stroke-width="3" fill="none" stroke-linecap="round">
                <animate attributeName="stroke-dashoffset" values="0;100;0" dur="2s" repeatCount="indefinite"/>
              </path>
              
              <!-- 心脏脉冲效果 -->
              <circle cx="32" cy="32" r="8" fill="#3b82f6" opacity="0.3">
                <animate attributeName="r" values="8;12;8" dur="2s" repeatCount="indefinite"/>
                <animate attributeName="opacity" values="0.3;0.1;0.3" dur="2s" repeatCount="indefinite"/>
              </circle>
              
              <!-- 数据点 -->
              <circle cx="20" cy="20" r="2" fill="#3b82f6" opacity="0.8">
                <animate attributeName="opacity" values="0.8;0.3;0.8" dur="1s" repeatCount="indefinite"/>
              </circle>
              <circle cx="24" cy="44" r="2" fill="#3b82f6" opacity="0.8">
                <animate attributeName="opacity" values="0.8;0.3;0.8" dur="1s" begin="0.3s" repeatCount="indefinite"/>
              </circle>
              <circle cx="40" cy="18" r="2" fill="#3b82f6" opacity="0.8">
                <animate attributeName="opacity" values="0.8;0.3;0.8" dur="1s" begin="0.6s" repeatCount="indefinite"/>
              </circle>
              <circle cx="44" cy="46" r="2" fill="#3b82f6" opacity="0.8">
                <animate attributeName="opacity" values="0.8;0.3;0.8" dur="1s" begin="0.9s" repeatCount="indefinite"/>
              </circle>
            </svg>
          </div>
        </div>
        <h1 class="logo-title">胸片AI诊断系统</h1>
        <p class="logo-subtitle">{{ isRegister ? '新用户注册' : '智能影像分析平台' }}</p>
      </div>

      <!-- 登录表单 -->
      <el-form 
        v-if="!isRegister"
        class="login-form" 
        :model="loginForm" 
        @submit.prevent="handleLogin"
      >
        <!-- 用户名输入框 -->
        <el-form-item>
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            size="large"
            clearable
          >
            <template #prefix>
              <el-icon class="input-prefix-icon"><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 密码输入框 -->
        <el-form-item>
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
            clearable
          >
            <template #prefix>
              <el-icon class="input-prefix-icon"><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 登录按钮 -->
        <el-form-item class="button-item">
          <el-button
            type="primary"
            size="large"
            class="login-button"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登录系统' }}
          </el-button>
        </el-form-item>

        <!-- 切换到注册 -->
        <el-form-item class="switch-item">
          <span class="switch-text">
            还没有账号？<a @click="switchToRegister" class="switch-link">立即注册</a>
          </span>
        </el-form-item>
      </el-form>

      <!-- 注册表单 -->
      <el-form 
        v-else
        class="login-form" 
        :model="registerForm" 
        @submit.prevent="handleRegister"
      >
        <!-- 用户名输入框 -->
        <el-form-item>
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            size="large"
            clearable
          >
            <template #prefix>
              <el-icon class="input-prefix-icon"><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 真实姓名输入框 -->
        <el-form-item>
          <el-input
            v-model="registerForm.realName"
            placeholder="请输入真实姓名"
            size="large"
            clearable
          >
            <template #prefix>
              <el-icon class="input-prefix-icon"><UserFilled /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 密码输入框 -->
        <el-form-item>
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（6-20位）"
            size="large"
            show-password
            clearable
          >
            <template #prefix>
              <el-icon class="input-prefix-icon"><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 确认密码输入框 -->
        <el-form-item>
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            size="large"
            show-password
            clearable
          >
            <template #prefix>
              <el-icon class="input-prefix-icon"><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 验证码输入框 -->
        <el-form-item class="captcha-item">
          <div class="captcha-wrapper">
            <el-input
              v-model="registerForm.captchaCode"
              placeholder="请输入验证码"
              size="large"
              clearable
              class="captcha-input"
            >
              <template #prefix>
                <el-icon class="input-prefix-icon"><Key /></el-icon>
              </template>
            </el-input>
            <img 
              :src="captchaImage" 
              class="captcha-image" 
              @click="refreshCaptcha"
              title="点击刷新验证码"
              alt="验证码"
              v-if="captchaImage"
            />
            <div v-else class="captcha-loading" @click="refreshCaptcha">
              点击获取
            </div>
          </div>
        </el-form-item>

        <!-- 注册按钮 -->
        <el-form-item class="button-item">
          <el-button
            type="primary"
            size="large"
            class="login-button"
            :loading="loading"
            @click="handleRegister"
          >
            {{ loading ? '注册中...' : '立即注册' }}
          </el-button>
        </el-form-item>

        <!-- 切换到登录 -->
        <el-form-item class="switch-item">
          <span class="switch-text">
            已有账号？<a @click="switchToLogin" class="switch-link">立即登录</a>
          </span>
        </el-form-item>
      </el-form>

      <!-- 底部授权文本 -->
      <div class="footer-section">
        <p class="authorization-text">仅限授权医务人员使用</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Key } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/userStore'
import { userApi } from '@/api/modules'

const router = useRouter()
const userStore = useUserStore()

// 登录/注册切换状态
const isRegister = ref(false)

// 登录表单数据
const loginForm = reactive({
  username: 'admin',
  password: 'admin123'
})

// 注册表单数据
const registerForm = reactive({
  username: '',
  realName: '',
  password: '',
  confirmPassword: '',
  captchaCode: '',
  captchaKey: ''
})

// 验证码图片 base64
const captchaImage = ref('')

// 登录/注册状态
const loading = ref(false)

// 切换到注册
const switchToRegister = () => {
  isRegister.value = true
  // 自动获取验证码
  refreshCaptcha()
}

// 切换到登录
const switchToLogin = () => {
  isRegister.value = false
  // 清空注册表单
  registerForm.username = ''
  registerForm.realName = ''
  registerForm.password = ''
  registerForm.confirmPassword = ''
  registerForm.captchaCode = ''
  registerForm.captchaKey = ''
  captchaImage.value = ''
}

// 刷新验证码
const refreshCaptcha = async () => {
  try {
    const response = await userApi.getCaptcha()
    registerForm.captchaKey = response.data.captchaKey
    captchaImage.value = response.data.captchaImage  // base64 图片数据
  } catch (error) {
    console.error('获取验证码失败:', error)
    ElMessage.error('获取验证码失败，请重试')
    captchaImage.value = ''
  }
}

// 处理登录
const handleLogin = async () => {
  if (!loginForm.username.trim() || !loginForm.password.trim()) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  
  loading.value = true
  try {
    await userStore.login({
      username: loginForm.username,
      password: loginForm.password
    })
    
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (error: any) {
    console.error('登录失败:', error)
    
    if (!error.response) {
      if (error.code === 'ERR_NETWORK' || 
          error.message?.includes('Network Error') || 
          error.message?.includes('ECONNREFUSED')) {
        ElMessage.error('无法连接到服务器，请检查后端服务是否启动')
      } else {
        ElMessage.error(`网络错误: ${error.message || '未知网络问题'}`)
      }
    } else if (error.response.status === 401) {
      ElMessage.error('用户名或密码错误')
    } else if (error.response.data?.msg) {
      ElMessage.error(error.response.data.msg)
    } else {
      ElMessage.error(`请求失败: ${error.response.status} ${error.response.statusText}`)
    }
  } finally {
    loading.value = false
  }
}

// 处理注册
const handleRegister = async () => {
  // 表单验证
  if (!registerForm.username.trim()) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (registerForm.username.length < 3 || registerForm.username.length > 20) {
    ElMessage.warning('用户名长度必须在3-20个字符之间')
    return
  }
  if (!registerForm.realName.trim()) {
    ElMessage.warning('请输入真实姓名')
    return
  }
  if (!registerForm.password) {
    ElMessage.warning('请输入密码')
    return
  }
  if (registerForm.password.length < 6 || registerForm.password.length > 20) {
    ElMessage.warning('密码长度必须在6-20个字符之间')
    return
  }
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  if (!registerForm.captchaCode) {
    ElMessage.warning('请输入验证码')
    return
  }
  
  loading.value = true
  try {
    await userApi.register({
      username: registerForm.username,
      realName: registerForm.realName,
      password: registerForm.password,
      confirmPassword: registerForm.confirmPassword,
      captchaCode: registerForm.captchaCode,
      captchaKey: registerForm.captchaKey
    })
    
    ElMessage.success('注册成功，请使用新账号登录')
    // 切换到登录页
    switchToLogin()
  } catch (error: any) {
    console.error('注册失败:', error)
    
    if (error.response?.data?.msg) {
      ElMessage.error(error.response.data.msg)
    } else if (error.message) {
      ElMessage.error(error.message)
    } else {
      ElMessage.error('注册失败，请重试')
    }
    // 刷新验证码
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

// 页面加载时获取验证码（如果在注册页）
onMounted(() => {
  if (isRegister.value) {
    refreshCaptcha()
  }
})
</script>

<style scoped>
/* ======================================== */
/* 登录页面主容器 */
/* ======================================== */
.login-container {
  min-height: 100vh;
  width: 100vw;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: #0f172a; /* 深邃蓝黑色背景 */
}

/* ======================================== */
/* 放射状背景渐变 */
/* ======================================== */
.background-radial {
  position: absolute;
  inset: 0;
  background: radial-gradient(
    circle at center,
    rgba(59, 130, 246, 0.12) 0%,
    rgba(30, 41, 59, 0.06) 30%,
    #0f172a 70%
  );
}

/* ======================================== */
/* 登录卡片 */
/* ======================================== */
.login-card {
  position: relative;
  width: 400px;
  padding: 48px 40px;
  background: rgba(30, 41, 59, 0.7); /* 半透明深蓝卡片背景 */
  backdrop-filter: blur(10px); /* Backdrop Blur 磨砂效果 */
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.1); /* 极细边框 */
  box-shadow: 
    0 20px 40px rgba(0, 0, 0, 0.4),
    0 0 0 1px rgba(255, 255, 255, 0.05) inset;
  z-index: 10;
}

/* ======================================== */
/* Logo 区域 */
/* ======================================== */
.logo-section {
  text-align: center;
  margin-bottom: 40px;
}

/* ======================================== */
/* 动态Logo容器 */
/* ======================================== */
.logo-container {
  position: relative;
  width: 100px;
  height: 100px;
  margin: 0 auto 20px;
}

/* 呼吸灯圆环效果 */
.breathing-ring {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.ring-inner {
  position: absolute;
  top: 10px;
  left: 10px;
  width: 80px;
  height: 80px;
  border: 2px solid #3b82f6;
  border-radius: 50%;
  animation: pulse-ring 3s ease-in-out infinite;
}

.ring-outer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100px;
  height: 100px;
  border: 1px solid rgba(59, 130, 246, 0.3);
  border-radius: 50%;
  animation: pulse-ring 3s ease-in-out infinite reverse;
}

@keyframes pulse-ring {
  0% {
    transform: scale(0.8);
    opacity: 0.7;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.4;
  }
  100% {
    transform: scale(0.8);
    opacity: 0.7;
  }
}

/* 心跳SVG Logo */
.heartbeat-logo {
  position: absolute;
  top: 18px;
  left: 18px;
  width: 64px;
  height: 64px;
  z-index: 10;
}

.logo-title {
  font-size: 28px;
  font-weight: 700;
  color: #f8fafc; /* 纯白色文字 */
  margin: 0 0 8px;
  letter-spacing: -0.5px;
}

.logo-subtitle {
  font-size: 14px;
  color: #94a3b8; /* 灰蓝色副标题 */
  margin: 0;
  font-weight: 500;
}

/* ======================================== */
/* 表单区域 */
/* ======================================== */
.login-form {
  margin-bottom: 24px;
}

/* ======================================== */
/* 强制覆盖 Element Plus 默认样式 */
/* ======================================== */
:deep(.el-input__wrapper),
:deep(.el-input__wrapper.is-focus),
:deep(.el-input__wrapper:hover) {
  background-color: #334155 !important;
  background: #334155 !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 12px !important;
  box-shadow: none !important;
  height: 50px !important;
  padding: 0 16px !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

:deep(.el-input__wrapper:hover) {
  border-color: rgba(59, 130, 246, 0.5) !important;
  background-color: #3d4f66 !important;
  background: #3d4f66 !important;
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #3b82f6 !important;
  background-color: #475a70 !important;
  background: #475a70 !important;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2) !important;
}

:deep(.el-input__inner) {
  height: 100% !important;
  color: #f8fafc !important;
  font-size: 15px !important;
  background: transparent !important;
  caret-color: #3b82f6 !important;
}

:deep(.el-input__inner::placeholder) {
  color: #94a3b8 !important;
  font-style: italic;
}

/* 输入框前缀图标 */
:deep(.el-input__prefix) {
  margin-right: 12px !important;
  background: transparent !important;
}

:deep(.el-input__prefix-inner) {
  background: transparent !important;
}

:deep(.el-input__suffix) {
  background: transparent !important;
}

:deep(.el-input__suffix-inner) {
  background: transparent !important;
}

.input-prefix-icon {
  color: #94a3b8 !important;
  font-size: 18px !important;
}

/* 密码可见性切换图标 */
:deep(.el-input__suffix) {
  color: #94a3b8 !important;
}

/* 清除按钮 */
:deep(.el-input__clear) {
  color: #94a3b8 !important;
  background: transparent !important;
}

:deep(.el-input__clear:hover) {
  color: #3b82f6 !important;
}

/* 确保所有子元素都没有背景色 */
:deep(.el-input__wrapper *) {
  background-color: transparent !important;
}

/* 密码可见性切换图标 */
:deep(.el-input__suffix) {
  color: #94a3b8 !important;
}

/* 清除按钮 */
:deep(.el-input__clear) {
  color: #94a3b8 !important;
}

:deep(.el-input__clear:hover) {
  color: #3b82f6 !important;
}

/* ======================================== */
/* 验证码样式 */
/* ======================================== */
.captcha-item {
  margin-bottom: 12px;
}

.captcha-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
}

.captcha-input {
  flex: 1;
}

.captcha-image {
  width: 120px;
  height: 50px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
  object-fit: cover;
}

.captcha-image:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(59, 130, 246, 0.4);
}

.captcha-image:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.25);
}

.captcha-loading {
  width: 120px;
  height: 50px;
  background: linear-gradient(135deg, #475569 0%, #64748b 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.captcha-loading:hover {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  color: #ffffff;
}

/* ======================================== */
/* 登录按钮 */
/* ======================================== */
.button-item {
  margin-top: 24px;
  margin-bottom: 0;
}

.login-button {
  width: 100%;
  height: 50px;
  background: #3b82f6; /* 电光蓝主色 */
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 
    0 4px 12px rgba(59, 130, 246, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.1) inset;
  letter-spacing: 0.5px;
}

.login-button:hover {
  background: #60a5fa;
  box-shadow: 
    0 6px 16px rgba(59, 130, 246, 0.4),
    0 0 0 1px rgba(255, 255, 255, 0.15) inset;
  transform: translateY(-2px);
}

.login-button:active {
  background: #2563eb;
  box-shadow: 
    0 2px 8px rgba(59, 130, 246, 0.25),
    0 0 0 1px rgba(255, 255, 255, 0.05) inset;
  transform: translateY(0);
}

/* ======================================== */
/* 切换登录/注册 */
/* ======================================== */
.switch-item {
  margin-top: 16px;
  margin-bottom: 0;
}

.switch-text {
  display: block;
  text-align: center;
  color: #94a3b8;
  font-size: 14px;
}

.switch-link {
  color: #3b82f6;
  cursor: pointer;
  font-weight: 500;
  transition: color 0.3s ease;
}

.switch-link:hover {
  color: #60a5fa;
  text-decoration: underline;
}

/* ======================================== */
/* 底部授权区域 */
/* ======================================== */
.footer-section {
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.authorization-text {
  font-size: 12px;
  color: #64748b; /* 灰暗文字 */
  margin: 0;
  letter-spacing: 0.3px;
}

/* ======================================== */
/* 响应式设计 */
/* ======================================== */
@media (max-width: 480px) {
  .login-card {
    width: calc(100vw - 32px);
    padding: 36px 24px;
    margin: 16px;
  }
  
  .logo-container {
    width: 80px;
    height: 80px;
  }
  
  .ring-inner {
    top: 8px;
    left: 8px;
    width: 64px;
    height: 64px;
  }
  
  .ring-outer {
    width: 80px;
    height: 80px;
  }
  
  .heartbeat-logo {
    top: 14px;
    left: 14px;
    width: 52px;
    height: 52px;
  }
  
  .heartbeat-logo svg {
    width: 52px;
    height: 52px;
  }
  
  .logo-title {
    font-size: 24px;
  }
  
  .logo-subtitle {
    font-size: 12px;
  }
  
  .captcha-wrapper {
    flex-direction: column;
    gap: 8px;
  }
  
  .captcha-input {
    width: 100%;
  }
  
  .captcha-code {
    width: 100%;
  }
}

/* 平板设备适配 */
@media (min-width: 481px) and (max-width: 768px) {
  .login-card {
    width: 420px;
    padding: 40px 32px;
  }
  
  .logo-container {
    width: 90px;
    height: 90px;
  }
  
  .ring-inner {
    top: 9px;
    left: 9px;
    width: 72px;
    height: 72px;
  }
  
  .ring-outer {
    width: 90px;
    height: 90px;
  }
  
  .heartbeat-logo {
    top: 16px;
    left: 16px;
    width: 58px;
    height: 58px;
  }
}
</style>
