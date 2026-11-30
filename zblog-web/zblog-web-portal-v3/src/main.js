import { createApp } from 'vue'

import App from '@/App.vue'
import router from '@/router'
import vuetify from '@/plugins/vuetify'

// API
import api from '@/api'

// WS
import ws from '@/utils/websocket'

// Pinia
import pinia from '@/stores'

// 网站配置
import { useWebsiteStore } from '@/stores/website'
import { applyWebsiteConfig } from '@/utils/website'

// 页面配置
import { getPageRandomCover } from '@/utils/page'

// 访客头像
import { getAvatar } from '@/utils/avatar'

// 项目样式
import '@/assets/styles/main.css'

const app = createApp(App)

// 注册 Pinia，需要尽量靠前！
app.use(pinia)

// 注册路由
app.use(router)

// 注册 Vuetify
app.use(vuetify)

// 全局注入 API
app.config.globalProperties.$mapi = api
app.config.globalProperties.$ws = ws
app.config.globalProperties.$getAvatar = getAvatar
app.config.globalProperties.$page = getPageRandomCover

/**
 * 启动应用
 */
async function bootstrap() {
  try {
    // 加载网站配置
    const websiteStore = useWebsiteStore(pinia)
    const config = await websiteStore.init()

    // 更新浏览器网站信息
    applyWebsiteConfig(config)
  } catch (error) {
    console.error('加载网站配置失败：', error)
  }

  // 挂载应用
  app.mount('#app')
}

bootstrap().then(_ => {
  console.log('TODO 打印启动成功及项目信息等')
})
