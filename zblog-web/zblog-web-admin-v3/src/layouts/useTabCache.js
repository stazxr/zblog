import { computed, nextTick, ref, watch } from 'vue'
import { hasChanges } from '@/router/pageChanges'
import { prefs } from '@/stores/preferences'

// 仅跟踪已经访问的实例。恢复标签列表不会提前创建页面。
export function useTabCache(tabs, activeTab) {
  const content = ref()
  const resident = ref([])
  const positions = new Map()
  const key = (tab) => tab && [tab.url, tab.revision].join(':')
  const cachedTabs = computed(() => tabs.value.filter((tab) => tab.cache && resident.value.includes(key(tab))))

  watch(
    [
      () => key(activeTab.value),
      () => tabs.value.map((tab) => [key(tab), tab.cache, tab.pinned]),
      () => prefs.cacheLimit
    ],
    ([current], previous) => {
      const old = previous?.[0]
      const available = new Map(tabs.value.filter((tab) => tab.cache).map((tab) => [key(tab), tab]))
      if (old !== current && available.has(old) && content.value) {
        positions.set(old, [content.value.scrollLeft, content.value.scrollTop])
      }
      const order = resident.value.filter((id) => available.has(id) && id !== current)
      if (available.has(current)) order.push(current)

      // 优先回收未固定且最久未访问的页面，编辑中的页面允许暂时超出上限。
      for (const pinned of [false, true]) {
        for (const id of [...order]) {
          if (order.length <= prefs.cacheLimit) break
          const tab = available.get(id)
          if (id === current || !!tab.pinned !== pinned || hasChanges(tab.path)) continue
          order.splice(order.indexOf(id), 1)
        }
      }
      resident.value = order
      for (const id of positions.keys()) {
        if (!order.includes(id)) positions.delete(id)
      }
      if (old !== current)
        nextTick(() => {
          if (key(activeTab.value) !== current) return
          const [left, top] = positions.get(current) || [0, 0]
          content.value?.scrollTo({ left, top, behavior: 'instant' })
        })
    },
    { immediate: true }
  )

  return { content, cachedTabs }
}
