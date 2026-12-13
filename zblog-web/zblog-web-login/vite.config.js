import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  return {
    plugins: [vue()],
    base: mode === 'production' ? '/login/' : '/',
    server: {
      port: 31945,
      strictPort: true,
      proxy: { '/api': { target: env.API_TARGET || 'http://localhost:8081', changeOrigin: true } }
    }
  }
})
