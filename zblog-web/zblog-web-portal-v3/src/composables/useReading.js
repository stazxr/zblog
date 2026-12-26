import { ref, watch } from 'vue'
import { useUserStore } from '@/stores/user'

/**
 * 切换路由或读者时清除旧内容，迟到的请求不得覆盖当前页面。
 */
export function useReading(params, request) {
  const user = useUserStore()
  const data = ref(null)
  const loading = ref(false)
  const error = ref('')
  const revision = ref(0)

  watch([params, () => user.authenticated ? user.user?.id : null, revision], async([value], previous, cleanup) => {
    let active = true
    cleanup(() => { active = false })
    data.value = null
    error.value = ''
    loading.value = value != null
    if (value == null) return
    try {
      const result = await request(value)
      if (active) data.value = result?.data ?? null
    } catch (e) {
      if (active) error.value = e.message || '读取失败，请稍后重试'
    } finally {
      if (active) loading.value = false
    }
  }, { immediate: true })

  return { data, loading, error, retry: () => revision.value++ }
}

/** 按每分钟 400 字估算阅读时间。 */
export function readingTime(words) {
  return Math.max(1, Math.ceil(Number(words || 0) / 400)) + ' 分钟'
}

export function dateText(value) {
  return String(value || '').slice(0, 10).replaceAll('/', '-')
}
