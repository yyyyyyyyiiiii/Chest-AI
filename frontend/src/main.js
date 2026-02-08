import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import './styles/main.css'

console.log('=== Vue应用开始初始化 ===')

const app = createApp(App)

// 注册 Element Plus Icons
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

console.log('=== Vue应用初始化完成 ===')

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

app.mount('#app')
