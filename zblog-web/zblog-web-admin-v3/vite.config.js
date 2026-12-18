import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath } from 'node:url'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')

  const backend = {
    target: env.API_TARGET,
    changeOrigin: true
  }

  return {
    plugins: [vue()],

    base: env.VITE_BASE_URL,

    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },

    ...(mode === 'development'
      ? {
        server: {
          port: Number(env.DEV_PORT),
          strictPort: true,
          proxy: {
            '/api': backend,
            '/doc.html': backend,
            '/webjars/': backend,
            '/swagger-resources': backend,
            '/v2/api-docs': backend,
            '/v3/api-docs': backend,
            '/druid/': {
              ...backend,
              autoRewrite: true
            }
          }
        }
      }
      : {})
  }
})
