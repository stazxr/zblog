import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { usePermission } from '@/utils/usePermission'
import { prefs } from '@/stores/preferences'
import { articleReview, pendingComments } from '@/services/dashboard'

const rules = [
  ['admin/audit/article/index', 'ARTIQ011', articleReview, 'pendingAuditCount'],
  ['admin/audit/comment/index', 'COMNQ001', pendingComments, 'total']
]

export function useMenuBadges(menu, route) {
  const has = usePermission()
  const counts = ref({})
  function visible(entries) {
    return entries.filter((entry) => !entry.hidden).flatMap((entry) => [entry, ...visible(entry.children)])
  }
  const targets = computed(() => {
    const entries = visible(menu.value)
    return prefs.menuBadges
      ? rules.flatMap(([view, permission, load, field]) => {
          const entry = entries.find((item) => item.viewKey === view && item.component)
          return entry && has(permission) ? [{ path: entry.path, load, field }] : []
        })
      : []
  })
  let version = 0
  let timer
  async function refresh() {
    if (document.hidden || !targets.value.length) return
    const current = ++version
    const results = await Promise.allSettled(
      targets.value.map(async ({ path, load, field }) => {
        const data = await load()
        const count = Number(data?.[field])
        return [path, Number.isSafeInteger(count) && count > 0 ? count : 0]
      })
    )
    if (current === version)
      counts.value = Object.fromEntries(
        results.flatMap((result) => (result.status === 'fulfilled' ? [result.value] : []))
      )
  }
  watch(
    targets,
    () => {
      version++
      counts.value = {}
      clearInterval(timer)
      if (targets.value.length) {
        refresh()
        timer = setInterval(refresh, 60000)
      }
    },
    { immediate: true }
  )
  watch(
    () => route.path,
    (path, previous) => {
      if (targets.value.some((target) => target.path === previous)) refresh()
    }
  )
  document.addEventListener('visibilitychange', refresh)
  onBeforeUnmount(() => {
    version++
    clearInterval(timer)
    document.removeEventListener('visibilitychange', refresh)
  })
  function badge(entry) {
    return (
      (counts.value[entry.path] || 0) +
      entry.children.reduce((sum, child) => sum + (child.hidden ? 0 : badge(child)), 0)
    )
  }
  return badge
}
