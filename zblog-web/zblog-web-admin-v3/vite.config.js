import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath } from 'node:url'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const backend = { target: env.API_TARGET || 'http://localhost:8081', changeOrigin: true }
  return {
    plugins: [vue()],

    // 路径别名
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },

    base: mode === 'production' ? '/admin/' : '/',
    server: {
      port: 31944,
      strictPort: true,
      proxy: {
        '/api': backend,
        '/doc.html': backend,
        '/webjars/': backend,
        '/swagger-resources': backend,
        '/v2/api-docs': backend,
        '/v3/api-docs': backend,
        '/druid/': { target: env.API_TARGET || 'http://localhost:8081', changeOrigin: true, autoRewrite: true }
      }
    }
  }
})
