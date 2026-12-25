import adminPages from './tooling/pages.js'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import AutoImport from 'unplugin-auto-import/vite'
import imports from './tooling/imports.js'
import permissions from './tooling/permissions.js'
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
    plugins: [
      adminPages(),
      permissions(),
      vue(),
      Components({
        dirs: [],
        resolvers: [ElementPlusResolver({ importStyle: false })],
        dts: 'src/types/components.d.ts'
      }),
      AutoImport({ imports: [imports], dts: 'src/types/auto-imports.d.ts' })
    ],

    base: env.VITE_BASE_URL,

    resolve: {
      dedupe: ['vue', 'vue-router'],
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },

    ...(mode === 'development'
      ? {
          server: {
            fs: { allow: ['.', fileURLToPath(new URL('../zblog-web-ai/shared', import.meta.url)), fileURLToPath(new URL('../zblog-web-ai/xiaoyu-96.png', import.meta.url))] },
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
