import { computed, ref, watch } from 'vue'
import { articleStats } from '@/services/operations'
import { usePermission } from '@/utils/usePermission'
export { articleUrl } from '@/utils/portal'

export const metrics = {
  score: '热度',
  viewCount: '浏览',
  likeCount: '点赞',
  commentCount: '评论',
  favoriteCount: '收藏'
}
export function normalize(rows) {
  return rows
    .filter(
      (row) =>
        row.id != null &&
        !Number(row.deleteFlag) &&
        Number(row.articlePerm) !== 3 &&
        (row.articleStatus == null || Number(row.articleStatus) === 5)
    )
    .map((row) => {
      const item = { ...row, id: String(row.id), categoryName: row.categoryName || '未分类' }
      for (const field of Object.keys(metrics).slice(1)) item[field] = Math.max(0, Number(row[field]) || 0)
      item.score = item.viewCount + 3 * item.likeCount + 5 * item.commentCount + 4 * item.favoriteCount
      return item
    })
    .sort((a, b) => b.score - a.score || b.viewCount - a.viewCount || a.id.localeCompare(b.id))
}

export function useStats(code) {
  const has = usePermission()
  const allowed = computed(() => has(code))
  const rows = ref([])
  const range = ref('all')
  const dates = ref([])
  const error = ref('')
  const loading = ref(false)
  let sequence = 0
  async function load() {
    const id = ++sequence
    rows.value = []
    error.value = ''
    loading.value = false
    if (!allowed.value) return
    if (range.value === 'custom' && !dates.value?.length) {
      error.value = '请选择起止日期'
      return
    }
    loading.value = true
    const period = { range: range.value }
    if (period.range === 'custom') [period.start, period.end] = dates.value
    try {
      const data = await articleStats(period, code)
      if (id === sequence) rows.value = normalize(data)
    } catch (e) {
      if (id === sequence) error.value = e.message || '读取统计失败'
    } finally {
      if (id === sequence) loading.value = false
    }
  }
  watch([allowed, range, dates], load, { immediate: true })
  return { rows, range, dates, loading, error, load, allowed }
}

export function exportRows(name, headers, rows) {
  const quote = (value) => {
    let text = String(value ?? '')
    if (/^\s*[=+@-]/.test(text)) text = "'" + text
    return '"' + text.replaceAll('"', '""') + '"'
  }
  const csv = [headers, ...rows].map((row) => row.map(quote).join(',')).join('\r\n')
  const link = document.createElement('a')
  link.href = URL.createObjectURL(new Blob(['\uFEFF', csv], { type: 'text/csv;charset=utf-8' }))
  link.download = name + '.csv'
  link.click()
  setTimeout(() => URL.revokeObjectURL(link.href), 1000)
}
