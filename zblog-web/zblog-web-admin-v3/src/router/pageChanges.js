import { onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import { MusesMessage } from '@/plugins/muses/message'

// 缓存页失活后仍需保护，直到标签真正销毁。
const checks = new Set()
export function anyChanges() {
  return [...checks].some(item => item.dirty())
}
export function usePageChanges(dirty) {
  const check = { path: useRoute().path, dirty }
  checks.add(check)
  onBeforeUnmount(() => checks.delete(check))
}

export function hasChanges(path) {
  return [...checks].some((item) => item.path === path && item.dirty())
}

export async function confirmChanges(paths) {
  if (![...checks].some((item) => paths.includes(item.path) && item.dirty())) return true
  try {
    await MusesMessage.confirm('页面有未保存的修改，继续将丢失这些修改。是否继续？', '放弃修改')
    return true
  } catch {
    return false
  }
}
