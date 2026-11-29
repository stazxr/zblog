import 'vuetify/styles'
import '@mdi/font/css/materialdesignicons.css'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'
import storage from '@/utils/storage'
import { STORAGE_KEYS } from '@/constants/storage'

const savedTheme = storage.get(STORAGE_KEYS.THEME, 'light')

/**
 * Vuetify 配置
 *
 * @author Sun Tao
 */
const vuetify = createVuetify({
  // 注册 Vuetify 组件
  components,

  // 注册 Vuetify 指令
  directives,

  // 组件默认属性
  defaults: {
    VBtn: {
      rounded: 'lg',
      elevation: 0,
      style: 'text-transform: none; letter-spacing: normal;'
    },
    VCard: {
      rounded: 'xl',
      elevation: 0
    },
    VTextField: {
      variant: 'outlined',
      density: 'comfortable',
      hideDetails: 'auto'
    }
  },

  // 图标配置
  icons: {
    defaultSet: 'mdi'
  },

  // 主题配置
  theme: {
    defaultTheme: savedTheme === 'dark' ? 'dark' : 'light',
    themes: {
      light: {
        dark: false,
        colors: {
          background: '#f8fafb',
          surface: '#ffffff',
          primary: '#ef765e',
          secondary: '#63aeb2',
          accent: '#f4b8a9',
          error: '#d9534f',
          info: '#4c9ca7',
          success: '#68a88a',
          warning: '#e9b45e'
        }
      },
      dark: {
        dark: true,
        colors: {
          background: '#121a20',
          surface: '#1d2931',
          primary: '#ef806b',
          secondary: '#72bdc0',
          accent: '#f4b8a9',
          error: '#ef7772',
          info: '#69b8c2',
          success: '#79bd9b',
          warning: '#edc16e'
        }
      }
    }
  }
})

export default vuetify
