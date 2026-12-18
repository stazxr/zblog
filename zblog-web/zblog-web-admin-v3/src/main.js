import './assets/styles/index.css'
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import Muses from './plugins/muses'

import api from './api'

const app = createApp(App)

// 注册全局 API
app.config.globalProperties.$mapi = api

// 注册全局环境配置
app.config.globalProperties.$config = Object.freeze({
  baseUrl: import.meta.env.BASE_URL,
  portalUrl: import.meta.env.VITE_PORTAL_URL,
  loginUrl: import.meta.env.VITE_LOGIN_URL,
  docUrl: import.meta.env.VITE_DOC_URL,
  druidUrl: import.meta.env.VITE_DRUID_URL
})

// 注册插件并挂载应用
app.use(createPinia()).use(Muses).use(router).mount('#app')
