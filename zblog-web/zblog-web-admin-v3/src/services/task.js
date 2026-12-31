import { ref } from 'vue'
import { MusesMessage } from '@/plugins/muses/message'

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
