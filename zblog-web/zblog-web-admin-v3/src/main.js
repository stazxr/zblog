import './assets/styles/index.css'
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import Muses from './plugins/muses'

import api from './api'

const app = createApp(App)
app.config.globalProperties.$mapi = api
app.use(createPinia()).use(Muses).use(router).mount('#app')
