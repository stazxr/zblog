import { ref } from 'vue'
import api from '@/api/ops'
import { MusesMessage } from '@/plugins/muses/message'

export const unread = ref(0)
let sequence = 0

export async function inbox(page = 1, onlyUnread = false) {
  const version = ++sequence
  const data = await api.inbox({ page, unread: onlyUnread })
  if (version === sequence) unread.value = Number(data.unread)
  return data.items
}

export function resetUnread() {
  sequence++
  unread.value = 0
}

export async function confirmAction(body, title) {
  try {
    await MusesMessage.confirm(body, title)
    return true
  } catch {
    return false
  }
}

export function useTask() {
  const busy = ref(false)
  const error = ref('')
  async function run(task) {
    if (busy.value) return
    busy.value = true
    error.value = ''
    try {
      await task()
    } catch (e) {
      error.value = e.message || '请求失败，请稍后重试'
    } finally {
      busy.value = false
    }
  }
  return { busy, error, run }
}
