import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'
import defaultSettings from './src/settings.js'

export default defineConfig({
  // 插件配置
  plugins: [
    vue()
  ],

  define: {
    global: 'globalThis'
  },

  // 路径别名
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },

  // 开发服务器配置
  server: {
    host: defaultSettings.devHost,
    port: defaultSettings.devPort,
    open: false, // 启动自动打开浏览器

    // 接口代理
    proxy: {
      '/api': {
        target: defaultSettings.devBaseApiUrl,
        changeOrigin: true,
        secure: false,
        pathRewrite: {
          '^/api': '/api'
        }
      },

      // WebSocket 代理
      '/ws': {
        target: defaultSettings.devBaseApiUrl,
        changeOrigin: true,
        secure: false,
        ws: true
      }
    }
  },

  // 生产构建配置
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    emptyOutDir: true
  }
})
