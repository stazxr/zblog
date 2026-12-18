import { ref } from 'vue'
import api from '@/api/ai'

const storage = 'xiaoyu:guest:v1'

export function useConversations(account) {
  const guest = account === 'guest'
  const sessions = ref([])
  const sessionId = ref()
  const panel = ref('')
  const preference = ref('')
  const busy = ref(false)
  const issue = ref('')
  const messages = ref([])

  function start() {
    messages.value = [{ answer: '喵，我是小隅。找文章、问博客，或者和我聊聊天吧。' }]
    sessionId.value = undefined
    panel.value = ''
    issue.value = ''
  }

  start()
  try {
    if (guest) sessions.value = JSON.parse(sessionStorage.getItem(storage) || '[]')
    else sessionStorage.removeItem(storage)
  } catch {
    issue.value = '无法访问浏览器存储，游客会话仅在本页面有效。'
  }

  function saveLocal() {
    try {
      sessionStorage.setItem(storage, JSON.stringify(sessions.value))
    } catch {
      issue.value = '无法保存标签页历史，请检查浏览器存储空间。'
    }
  }

  function current() {
    return sessions.value.find(row => row.sessionId === sessionId.value)
  }

  function history() {
    return (current()?.turns || []).filter(row => !row.knowledge).slice(-3)
      .map(row => ({ question: row.question, answer: row.answer.slice(0, 1500) }))
  }

  function persist(question, reply) {
    if (!guest) return
    const item = current() || { sessionId: crypto.getRandomValues(new Uint32Array(4)).join('-'), question, turns: [] }
    item.turns.push({ question, answer: reply.answer, knowledge: reply.knowledge, sources: reply.sources || [] })
    item.created = new Date().toLocaleString()
    sessionId.value = item.sessionId
    sessions.value = [item, ...sessions.value.filter(row => row.sessionId !== item.sessionId)]
    saveLocal()
  }

  async function run(task) {
    if (busy.value) return
    busy.value = true
    issue.value = ''
    try {
      await task()
    } catch {
      issue.value = '操作失败，请检查登录状态后重试。'
    } finally {
      busy.value = false
    }
  }

  function show(name) {
    panel.value = name
    issue.value = ''
    if (guest || !name) return
    return run(async () => {
      if (name === 'list') sessions.value = (await api.sessions()).data || []
      else preference.value = (await api.memory()).data.preference || ''
    })
  }

  function resume(id) {
    return run(async () => {
      const rows = guest ? sessions.value.find(row => row.sessionId === id).turns
        : (await api.turns({ sessionId: id })).data
      if (!rows?.length) throw new Error('会话不存在')
      messages.value = rows.flatMap(row => [
        { question: row.question },
        { answer: row.answer, sources: guest ? row.sources : JSON.parse(row.sources || '[]') }
      ])
      sessionId.value = id
      panel.value = ''
    })
  }

  function remove(id) {
    if (!window.confirm('永久删除这段对话及全部消息？')) return
    return run(async () => {
      if (!guest) await api.remove({ sessionId: id })
      sessions.value = sessions.value.filter(row => row.sessionId !== id)
      if (guest) saveLocal()
      if (sessionId.value === id) start()
    })
  }

  function remember(clear) {
    if (clear && !window.confirm('清除小隅记住的称呼和偏好？')) return
    return run(async () => {
      const value = clear ? '' : preference.value.trim()
      await api.remember({ preference: value })
      preference.value = value
      panel.value = ''
      messages.value.push({ answer: clear ? '已清除记忆。' : '记住啦，下次聊天也会生效。' })
    })
  }

  return { messages, panel, sessions, sessionId, preference, issue, busy, guest,
    show, start, resume, remove, remember, persist, history }
}
