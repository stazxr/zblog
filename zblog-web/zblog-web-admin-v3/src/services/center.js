import { ref, onMounted } from 'vue'
import api from '@/api/center'
import { confirmAction } from '@/services/ops'
import { MusesMessage } from '@/plugins/muses/message'
export function useCenter(endpoint, immediate = true) {
  const items = ref([]),
    stats = ref(null),
    filter = ref('all'),
    keyword = ref(''),
    page = ref(1),
    busy = ref(false),
    more = ref(false),
    error = ref('')
  let sequence = 0
  async function load(next = 1) {
    const key = ++sequence
    busy.value = true
    error.value = ''
    try {
      const data = await api[filter.value === 'logs' ? 'logs' : endpoint]({
        page: next,
        filter: filter.value,
        keyword: keyword.value
      })
      if (key !== sequence) return
      const list = data.items || data
      items.value = list.slice(0, 30)
      more.value = list.length > 30
      if (data.stats) stats.value = data.stats
      page.value = next
    } catch (e) {
      if (key === sequence) {
        items.value = []
        error.value = e.message || '加载失败'
      }
    } finally {
      if (key === sequence) busy.value = false
    }
  }
  async function act(key, row, message) {
    if (busy.value || (message && !(await confirmAction(message, '确认操作')))) return false
    busy.value = true
    try {
      await api[key](key === 'meta' ? row : { id: row.id, kind: row.kind })
      MusesMessage.success('操作成功')
      await load(page.value)
      return true
    } catch (e) {
      error.value = e.message || '操作失败'
      return false
    } finally {
      busy.value = false
    }
  }
  onMounted(() => {
    if (immediate) load()
  })
  return { items, stats, filter, keyword, page, busy, more, error, load, act }
}
