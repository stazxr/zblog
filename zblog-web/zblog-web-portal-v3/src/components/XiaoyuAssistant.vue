<script setup>
import { streamOptions } from '@/utils/aiStream'
import { computed, nextTick, ref, reactive, onBeforeUnmount, onMounted } from 'vue'
import ai from '@/api/ai'
import { useRoute } from 'vue-router'
import { articles } from '@/data/articles'
import sprites from '../../../zblog-web-ai/xiaoyu-96.png'
import { useConversations } from '@/utils/useConversations'

// Row order matches the exported 12-frame atlas in zblog-web-ai/play.js.
const rows = ['idle', 'hello', 'butterfly', 'tilt', 'pet', 'cool', 'type', 'read', 'sleep', 'drag', 'night', 'error', 'dress']
const pose = ref('idle')
const row = computed(() => rows.indexOf(pose.value))
let timer
let disposed = false

function animate(name, duration = 0) {
  if (disposed) return
  clearTimeout(timer)
  pose.value = name
  if (duration) timer = setTimeout(rest, duration)
}

function rest() {
  if (disposed) return
  animate('idle')
  if (!open.value) timer = setTimeout(() => animate('sleep'), 45000)
}

function reactTo(text) {
  if (/晚安|睡觉啦|好梦/.test(text)) return animate('night', 5760)
  if (/真棒|真乖|可爱|摸摸|谢谢|厉害|夸夸/.test(text)) return animate('pet', 3840)
  if (/你好|早安|早上好|嗨/.test(text)) return animate('hello', 1920)
  if (/高冷|傲娇/.test(text)) return animate('cool', 1920)
  animate('type', 800)
}

onMounted(rest)

const open = ref(false)
const pending = ref(false)
const question = ref('')
const input = ref()
const log = ref()
const trigger = ref()
const props = defineProps({ account: { type: String, default: 'guest' } })
const { messages, panel, sessions, sessionId, preference, issue, busy, guest,
  show, start, resume, remove, remember, persist, history } = useConversations(props.account)

async function toggle() {
  open.value = !open.value
  if (!pending.value) {
    if (open.value) animate('hello', 1920)
    else rest()
  }
  await nextTick()
  if (open.value) input.value?.focus()
  else trigger.value?.focus()
}

async function scroll() {
  await nextTick()
  if (log.value) log.value.scrollTop = log.value.scrollHeight
}

const chat = ref(false)
const knowledge = ref(false)
const route = useRoute()
const currentId = computed(() => {
  if (route?.name !== 'Article') return
  const id = String(route.params.id)
  if (route.query.source === 'blog' || !articles.some(item => String(item.id) === id)) return id
})
function mode(useChat, useKnowledge = false) {
  chat.value = useChat
  knowledge.value = useKnowledge
}
let controller
onBeforeUnmount(() => {
  disposed = true
  controller?.abort()
  clearTimeout(timer)
})

async function ask(value, articleId) {
  const text = value.trim()
  if (!text || pending.value) return
  if (value === question.value) question.value = ''
  const reply = reactive({ answer: '', chat: chat.value, knowledge: knowledge.value, articleId })
  messages.value.push({ question: text }, reply)
  pending.value = true
  animate(reply.chat ? 'tilt' : 'read')
  controller = new AbortController()
  const { signal } = controller
  scroll()
  try {
    if (reply.chat) {
      const stream = streamOptions(signal, delta => {
        if (signal.aborted) return
        if (!reply.answer) animate('type')
        reply.answer += delta
        scroll()
      }, sources => {
        reply.sources = sources
        animate('read')
        scroll()
      }, id => { sessionId.value = id })
      const params = { question: text, account: props.account, sessionId: guest ? undefined : sessionId.value,
        knowledge: reply.knowledge, articleId, history: guest && !reply.knowledge ? history() : [] }
      const result = await ai.chat(params, stream.config)
      stream.finish(result)
      reactTo(text)
      if (!disposed) persist(text, reply)
    } else {
      const { data } = await ai.ask({ question: text })
      if (!data?.answer) throw new Error('暂时没能查到，请稍后再试。')
      Object.assign(reply, data)
      animate(data.sources?.length ? 'read' : 'tilt', 3840)
    }
  } catch (error) {
    if (signal.aborted) rest()
    else animate('error', 1920)
    reply.notice = signal.aborted ? '已停止生成' : error.message
    if (!signal.aborted) reply.retry = text
  } finally {
    pending.value = false
    scroll()
  }
}
</script>

<template>
  <aside class="xiaoyu" @keydown.esc="open && toggle()">
    <section v-show="open" aria-label="小隅站内助手">
      <header>
        <strong>小隅</strong><small>{{ knowledge ? '博客问答' : chat ? '千问对话' : '站内文章检索' }}</small>
        <button aria-label="关闭" @click="toggle">×</button>
      </header>
      <nav class="tools">
        <button :disabled="pending || busy" @click="start(); question = ''">＋ 新对话</button>
        <button :disabled="pending || busy" @click="show(panel === 'list' ? '' : 'list')">{{ panel === 'list' ? '返回' : '历史会话' }}</button>
        <button v-if="!guest" :disabled="pending || busy" @click="show(panel === 'memory' ? '' : 'memory')">{{ panel === 'memory' ? '返回' : '我的记忆' }}</button>
        <small v-else>游客 · 本标签页</small>
      </nav>
      <small v-if="issue" role="alert">{{ issue }}</small>
      <div v-if="panel" class="library">
        <p v-if="busy">处理中…</p>
        <template v-else-if="panel === 'list'">
          <p v-if="!sessions.length">暂无历史会话</p>
          <div v-for="item in sessions" :key="item.sessionId" class="entry">
            <button @click="resume(item.sessionId); question = ''">
              <strong>{{ item.question }}</strong><small>{{ item.created }}</small>
            </button>
            <button @click="remove(item.sessionId)">删除</button>
          </div>
        </template>
        <template v-else>
          <strong>希望小隅记住什么？</strong>
          <p>仅在「问千问」时发送给百炼，跨会话生效。删除会话不会清除这份记忆。请勿填写敏感信息。</p>
          <textarea v-model="preference" aria-label="我的记忆" maxlength="400" rows="5" placeholder="例如：叫我小林，代码示例优先使用 Java。" />
          <button :disabled="!preference.trim()" @click="remember(false)">保存记忆</button>
          <button @click="remember(true)">清除记忆</button>
        </template>
      </div>
      <div v-show="!panel" ref="log" class="messages" role="log">
        <div v-for="(item, i) in messages" :key="i" :class="{ mine: item.question }">
          <span>{{ item.question || item.answer }}</span>
          <small v-if="item.notice">{{ item.notice }}</small>
          <details v-for="(source, n) in item.sources" :key="source.kind + ':' + source.id">
            <summary>[{{ n + 1 }}] {{ source.kind === 'column' ? '专栏 · ' : '' }}{{ source.title }}</summary>
            <strong v-if="source.heading">{{ source.heading }}</strong>
            <div class="quote">{{ source.excerpt || source.summary || '暂无摘要' }}</div>
            <router-link v-if="!source.kind || source.kind === 'article'"
              :to="{ name: 'Article', params: { id: source.id }, query: { source: 'blog', line: source.line || undefined, rev: source.revision || undefined } }"
              @click="toggle">{{ source.line ? '定位原文' : '阅读原文' }}</router-link>
          </details>
          <button v-if="item.retry && item.chat === chat && item.knowledge === knowledge" :disabled="pending" @click="ask(item.retry, item.articleId)">重试</button>
        </div>
        <small v-if="pending">{{ !chat ? '翻找文章中…' : pose === 'tilt' ? '小隅在想…' : '小隅正在回答…' }}</small>
      </div>
      <footer v-show="!panel">
        <div class="modes">
          <button :aria-pressed="!chat" :disabled="pending" @click="mode(false)">找文章</button>
          <button :aria-pressed="knowledge" :disabled="pending" @click="mode(true, true)">问博客</button>
          <button :aria-pressed="chat && !knowledge" :disabled="pending" @click="mode(true)">问千问</button>
          <button v-if="pending && chat" @click="controller.abort()">停止生成</button>
        </div>
        <template v-if="knowledge">
          <button v-if="currentId" :disabled="pending" @click="ask('请总结本文的核心观点和要点', currentId)">总结本文</button>
          <small>问题与匹配的公开资料将发送至千问。长文总结会选取分布在全文的段落。</small>
        </template>
        <small v-else-if="chat">问题、最近三轮对话{{ guest ? '' : '和已保存的记忆' }}将发送至百炼，请勿输入敏感信息。</small>
        <template v-else>
        <button v-for="text in ['最新文章', '热门文章']" :key="text" :disabled="pending" @click="ask(text)">
          {{ text }}
        </button>
        </template>
        <form @submit.prevent="ask(question)">
          <input ref="input" v-model="question" maxlength="120" aria-label="向小隅提问" :placeholder="chat ? '想和小隅聊什么？' : '输入文章关键词'">
          <button :disabled="pending || !question.trim()">发送</button>
        </form>
      </footer>
    </section>
    <button ref="trigger" class="cat" :aria-expanded="open" aria-label="小隅站内助手" @click="toggle">
      <span :key="pose" class="sprite" :data-pose="pose" aria-hidden="true"
        :style="{ backgroundImage: 'url(' + sprites + ')', backgroundPositionY: (row / (rows.length - 1) * 100) + '%' }"></span>
    </button>
  </aside>
</template>

<style scoped>
.tools,.entry { display:flex; align-items:center; justify-content:space-between; gap:6px; padding:8px 12px; border-bottom:1px solid #829b9b33; }
.tools button,.library button { padding:5px; font-size:13px; }
.library { overflow:auto; padding:12px; }
.entry button:first-child { min-width:0; text-align:left; flex:1; }
.entry strong { display:block; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; }
.library p,[role=alert] { font-size:13px; padding:8px; }
.library textarea { width:100%; border:1px solid #829b9b66; border-radius:10px; padding:10px; color:inherit; }
.library textarea + button { background:#225e56; color:white; border-radius:8px; padding:8px 12px; }
.modes { display: flex; flex-wrap: wrap; gap: 4px; margin-bottom: 8px; }
details a { display: block; color: inherit; text-decoration: underline; }
.modes [aria-pressed="true"] { background: #225e56; color: white; }
.messages span { white-space: pre-wrap; }
.messages small { display: block; }
.messages { min-height: 0; }
.xiaoyu { position: fixed; right: 18px; bottom: max(16px, env(safe-area-inset-bottom)); z-index: 900; color: rgb(var(--v-theme-on-surface)); font-size: 14px; }
.cat { display: block; margin-left: auto; width: 72px; height: 72px; overflow: hidden; }
.sprite {
  display: block;
  width: 100%;
  height: 100%;
  background-size: 1200% 1300%;
  background-repeat: no-repeat;
  image-rendering: pixelated;
  animation: play-frames 1.92s steps(12, end) infinite;
}
@keyframes play-frames {
  from { background-position-x: 0; }
  to { background-position-x: -1200%; }
}
@media (prefers-reduced-motion: reduce) {
  .sprite { animation: none; }
}
section { display: flex; flex-direction: column; width: min(380px, 90vw); height: min(560px, 100dvh - 120px); background: rgb(var(--v-theme-surface)); border-radius: 20px; box-shadow: 0 8px 40px #142a3533; overflow: auto; }
header, form { display: flex; align-items: center; gap: 10px; }
header { background: #225e56; color: white; padding: 10px 18px; }
header strong { font-size: 18px; }
header button { margin-left: auto; font-size: 22px; width: 32px; }
.messages { flex: 1; overflow: auto; padding: 16px; overflow-wrap: anywhere; }
.messages div { background: #829b9b1c; border-radius: 12px; padding: 10px 14px; width: fit-content; max-width: 95%; margin-bottom: 12px; }
.messages .mine { margin-left: auto; background: #225e56; color: white; }
summary { cursor: pointer; font-weight: bold; margin-top: 10px; }
footer { padding: 12px; }
footer button, .messages button { padding: 5px 10px; margin-right: 6px; border-radius: 16px; background: #79b2a528; }
form { border: 1px solid #829b9b66; border-radius: 14px; padding: 6px; margin-top: 10px; }
input { min-width: 0; flex: 1; padding: 4px; color: inherit; }
form button { background: #225e56; color: white; margin: 0; }
button:disabled { opacity: .55; }
</style>
