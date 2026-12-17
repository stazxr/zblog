import { reactive } from 'vue'
export { default } from './MusesTableToolbar.vue'

// 每张表独立存储。首列作为行标识始终可见。
export function useTableTools(key, fields) {
  const columns = Array.isArray(fields) ? Object.fromEntries(fields.map((label) => [label, label])) : fields
  const first = Object.keys(columns)[0]
  let widths = {}
  try {
    const saved = JSON.parse(localStorage.getItem(key + '-widths') || '{}')
    widths = Object.fromEntries(Object.entries(saved).filter(([, width]) => Number.isFinite(width) && width >= 60))
  } catch {
    /* 忽略无效的本地配置 */
  }
  const prefs = reactive({
    columns,
    first,
    widths,
    rememberWidth(width, column) {
      if (!column.label) return
      prefs.widths[column.label] = Math.max(60, Math.round(width))
      localStorage.setItem(key + '-widths', JSON.stringify(prefs.widths))
    },
    resetColumns() {
      prefs.hidden = []
      prefs.widths = {}
      localStorage.removeItem(key + '-hidden')
      localStorage.removeItem(key + '-widths')
    },
    size: localStorage.getItem(key + '-density') || '',
    hidden: (localStorage.getItem(key + '-hidden') || '').split(',').filter(Boolean),
    show(field) {
      return field === first || !prefs.hidden.includes(field)
    },
    visible(items) {
      return Object.fromEntries(Object.entries(items).filter(([field]) => prefs.show(field)))
    },
    toggle(field, checked) {
      prefs.hidden = checked ? prefs.hidden.filter((item) => item !== field) : [...prefs.hidden, field]
      localStorage.setItem(key + '-hidden', prefs.hidden.join(','))
    },
    resize(size) {
      prefs.size = size
      localStorage.setItem(key + '-density', size)
    }
  })
  return prefs
}
