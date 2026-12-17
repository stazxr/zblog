import { computed, ref, watch } from 'vue'

function read(store, key) {
  try {
    const values = JSON.parse(window[store].getItem(key) || '[]')
    if (Array.isArray(values)) return [...new Set(values.filter((value) => typeof value === 'string'))]
  } catch {
    /* 浏览器禁用存储时保留内存状态 */
  }
  return []
}

function write(store, key, paths) {
  try {
    window[store].setItem(key, JSON.stringify(paths))
  } catch {
    /* 仅当前页面有效 */
  }
}

export function useMenuLinks(pages, session, route) {
  const favorites = ref([])
  const recent = ref([])
  const userId = computed(() => session.user?.id)
  const byPath = computed(() => new Map(pages.value.map((page) => [page.path, page])))
  const resolve = (paths) => paths.map((path) => byPath.value.get(path)).filter(Boolean)
  const favoritePages = computed(() => resolve(favorites.value))
  const recentPages = computed(() => resolve(recent.value))

  watch(
    userId,
    (id) => {
      favorites.value = id == null ? [] : read('localStorage', 'admin-favorites:' + id)
      recent.value = id == null ? [] : read('sessionStorage', 'admin-recent:' + id).slice(0, 8)
    },
    { immediate: true }
  )

  watch(
    [userId, () => route.path, byPath],
    ([id, path, index]) => {
      if (id == null || !index.has(path)) return
      recent.value = [path, ...recent.value.filter((item) => item !== path && index.has(item))].slice(0, 8)
      write('sessionStorage', 'admin-recent:' + id, recent.value)
    },
    { immediate: true }
  )

  function saveFavorites(paths) {
    favorites.value = paths
    write('localStorage', 'admin-favorites:' + userId.value, paths)
  }

  function toggle(path) {
    if (!byPath.value.has(path)) return
    const list = favoritePages.value.map((item) => item.path)
    saveFavorites(list.includes(path) ? list.filter((item) => item !== path) : [...list, path])
  }

  function move(from, to) {
    const list = favoritePages.value.map((item) => item.path)
    if (from === to || from < 0 || to < 0 || from >= list.length || to >= list.length) return
    list.splice(to, 0, list.splice(from, 1)[0])
    saveFavorites(list)
  }

  function clearRecent() {
    recent.value = []
    write('sessionStorage', 'admin-recent:' + userId.value, [])
  }

  return { favoritePages, recentPages, toggle, move, clearRecent }
}
