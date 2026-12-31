import { ref } from 'vue'
import api from '@/api/notification'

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
