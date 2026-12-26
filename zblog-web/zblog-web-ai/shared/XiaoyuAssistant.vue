<script setup>
import { streamOptions } from './aiStream'
import { computed, nextTick, ref, reactive, onBeforeUnmount, onMounted } from 'vue'
import ai from './ai'
import { placePopup } from './placement.mjs'
import sprites from '../xiaoyu-96.png'
import { useConversations } from './useConversations'

// Row order matches the exported 12-frame atlas in zblog-web-ai/play.js.
const rows = ['idle', 'hello', 'butterfly', 'tilt', 'pet', 'cool', 'type', 'read', 'sleep', 'drag', 'night', 'error', 'dress']
const pose = ref('idle')
const row = computed(() => rows.indexOf(pose.value))
let timer
let sleepTimer
let disposed = false

function animate(name, duration = 0) {
  if (disposed) return
  clearTimeout(timer)
  clearTimeout(sleepTimer)
  pose.value = name
  if (duration) timer = setTimeout(rest, duration)
}

function rest() {
  if (disposed) return
  animate('idle')
  if (open.value) return
  timer = setTimeout(() => {
    if (menu.value) return
    animate('butterfly')
    say('嘘，别把它吓跑啦。')
    timer = setTimeout(() => { pose.value = 'idle' }, 5760)
    sleepTimer = setTimeout(() => animate('sleep'), 90000)
  }, 30000)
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
const props = defineProps({
  account: { type: String, default: 'guest' },
  admin: Boolean,
  currentId: String
})
defineEmits(['hide'])
const { messages, panel, sessions, sessionId, preference, issue, busy, guest,
  show, start, resume, remove, remember, persist, history } = useConversations(props.account)

// 按账号和应用记住位置，兼容旧版仅保存吸附方向的记录。
const locationKey = 'xiaoyu:position:' + (props.admin ? 'admin:' : 'portal:') + props.account
const x = ref(null)
const y = ref(null)
const width = ref(window.innerWidth)
const height = ref(window.innerHeight)
const bubble = ref('')
let bubbleTimer

function say(text) {
  if (muted.value || menu.value) return
  clearTimeout(bubbleTimer)
  bubble.value = text
  bubbleTimer = setTimeout(() => { bubble.value = '' }, 3500)
}

// 本地动作只控制精灵图和气泡，不创建对话或发送请求。
const actions = [
  ['hello', '打招呼', '喵～你好呀，我是小隅！'],
  ['pet', '摸头', '呼噜噜……再摸一下。'],
  ['happy', '高兴', '今天怎么这么喜欢我呀！'],
  ['butterfly', '看蝴蝶', '嘘，别把它吓跑啦。'],
  ['tilt', '歪头', '嗯？找我吗？'],
  ['cool', '高冷', '好啦好啦，人家要生气了！'],
  ['type', '敲键盘', '让我来写两行。'],
  ['read', '陪读', '我们一起看吧。'],
  ['drag', '拎起', '咦，脚怎么离地了！'],
  ['error', '惊讶', '咦，发生什么啦？'],
  ['night', '晚安', '明天再改这个 Bug 吧。'],
  ['sleep', '睡觉', 'Zzz……'],
  ['dress', '小裙子', '今天是小隅公主当班。'],
  ['idle', '待机', '我在听，尾巴也在听。']
]
const menu = ref(false)
const popup = ref()
const muted = ref(false)
const muteKey = locationKey + ':muted'
let clickTimer
let clicks = 0
let lastFailure = 0

function play(name, duration = 3840, text) {
  if (pending.value || busy.value) return
  resetClicks()
  closeMenu()
  if (open.value) toggle()
  if (name === 'idle') rest()
  else animate(name === 'happy' ? 'pet' : name, name === 'sleep' ? 0 : name === 'dress' ? 9600 : duration)
  say(text || actions.find(item => item[0] === name)[2])
}

function toggleSpeech() {
  muted.value = !muted.value
  bubble.value = ''
  try { localStorage.setItem(muteKey, String(muted.value)) } catch { /* 仅本页生效 */ }
  closeMenu()
  if (!muted.value) say('又能跟你说话啦！')
}

function resetClicks() {
  clearTimeout(clickTimer)
  clicks = 0
}

function showMenu() {
  if (moved && drag) return
  clearTimeout(holdTimer)
  drag = null
  if (open.value) toggle()
  resetClicks()
  clearTimeout(sleepTimer)
  bubble.value = ''
  menu.value = true
  nextTick(() => popup.value?.querySelector('button')?.focus({ preventScroll: true }))
}

function closeMenu(restoreFocus = true) {
  if (!menu.value) return
  menu.value = false
  if (restoreFocus) trigger.value?.focus({ preventScroll: true })
  if (!pending.value && ['idle', 'butterfly'].includes(pose.value)) rest()
}

function outside(event) {
  if (menu.value && !popup.value?.contains(event.target)) closeMenu(false)
}

function feedback(event) {
  if (pending.value || busy.value || open.value || menu.value || drag || clicks) return
  if (event.type === 'xiaoyu-saved') play('happy', 3840, '文章已保存，真棒！')
  else if (Date.now() - lastFailure > 15000) {
    lastFailure = Date.now()
    play('error', 1920, '咦，好像哪里不对劲。')
  }
}

function hover(event) {
  if (clicks || event.pointerType !== 'mouse' || menu.value || open.value || drag || bubble.value || pose.value !== 'idle') return
  if (event.clientY - top.value < 36) play('tilt', 1920)
}

const manualPanel = ref(null)
const panelBox = computed(() => placePopup(width.value, height.value, left.value, top.value, false, manualPanel.value))
const menuBox = computed(() => placePopup(width.value, height.value, left.value, top.value, true))
const viewportX = ref(0)
const viewportY = ref(0)
let panelDrag
let holdTimer

// 标题栏独立拖动，按钮点击和正文滚动不参与拖动。
function grabPanel(event) {
  if (event.button !== 0 || !event.isPrimary || event.target.closest('button')) return
  panelDrag = { id: event.pointerId, x: event.clientX - panelBox.value.x, y: event.clientY - panelBox.value.y }
  event.currentTarget.setPointerCapture(event.pointerId)
}

function movePanel(event) {
  if (panelDrag?.id !== event.pointerId) return
  manualPanel.value = { x: event.clientX - panelDrag.x, y: event.clientY - panelDrag.y }
}

function releasePanel(event) {
  if (panelDrag?.id === event.pointerId) panelDrag = null
}

const left = computed(() => Math.max(12, Math.min(x.value ?? Infinity, width.value - 84)))
const top = computed(() => Math.max(8, Math.min(y.value ?? height.value - (props.admin ? 124 : 94), height.value - 80)))

// 面板和气泡各自限制在视口内，箭头始终指向小猫。
function offset(size) {
  const w = Math.min(size, width.value - 24)
  return Math.max(12, Math.min(left.value + 36 - w / 2, width.value - 12 - w)) - left.value
}

const position = computed(() => ({
  left: viewportX.value + left.value + 'px',
  top: viewportY.value + top.value + 'px',
  '--menu-left': menuBox.value.x - left.value + 'px',
  '--menu-top': menuBox.value.y - top.value + 'px',
  '--menu-width': menuBox.value.width + 'px',
  '--menu-height': menuBox.value.height + 'px',
  '--panel-width': panelBox.value.width + 'px',
  '--panel-height': panelBox.value.height + 'px',
  '--panel-left': panelBox.value.x - left.value + 'px',
  '--bubble-left': offset(180) + 'px',
  '--tail': 36 - offset(180) + 'px',
  '--panel-shift': panelBox.value.y - top.value + 'px'
}))
let drag
let moved = false
function resize() {
  const viewport = window.visualViewport
  width.value = viewport?.width ?? window.innerWidth
  height.value = viewport?.height ?? window.innerHeight
  viewportX.value = viewport?.offsetLeft ?? 0
  viewportY.value = viewport?.offsetTop ?? 0
}
onMounted(() => {
  document.addEventListener('pointerdown', outside, true)
  document.addEventListener('focusin', outside)
  window.addEventListener('xiaoyu-saved', feedback)
  window.addEventListener('xiaoyu-failed', feedback)
  resize()
  window.addEventListener('resize', resize)
  window.visualViewport?.addEventListener('resize', resize)
  window.visualViewport?.addEventListener('scroll', resize)
  try {
    muted.value = localStorage.getItem(muteKey) === 'true'
    const saved = JSON.parse(localStorage.getItem(locationKey))
    if (Number.isFinite(saved?.y)) {
      y.value = saved.y
      x.value = Number.isFinite(saved.x) ? saved.x : saved.left ? 12 : null
    }
  } catch { /* 浏览器禁用本地存储时使用默认位置。 */ }
  say('你好呀，我是小隅！')
})
onBeforeUnmount(() => {
  clearTimeout(bubbleTimer)
  resetClicks()
  document.removeEventListener('pointerdown', outside, true)
  document.removeEventListener('focusin', outside)
  window.removeEventListener('xiaoyu-saved', feedback)
  window.removeEventListener('xiaoyu-failed', feedback)
  clearTimeout(holdTimer)
  window.removeEventListener('resize', resize)
  window.visualViewport?.removeEventListener('resize', resize)
  window.visualViewport?.removeEventListener('scroll', resize)
})
function grab(event) {
  if (menu.value) return
  if (!event.isPrimary || event.button !== 0) return
  moved = false
  if (event.pointerType === 'touch') holdTimer = setTimeout(showMenu, 500)
  drag = { start: event.timeStamp, left: left.value, top: top.value, x: event.clientX, y: event.clientY, id: event.pointerId }
  event.currentTarget.setPointerCapture(event.pointerId)
}
function move(event) {
  if (drag?.id !== event.pointerId) return
  if (!moved && Math.hypot(event.clientX - drag.x, event.clientY - drag.y) < 6) return
  clearTimeout(holdTimer)
  if (!moved && !pending.value) {
    animate('drag')
    say('要带我去哪里呀？')
  }
  resetClicks()
  if (!drag.fast && Math.hypot(event.clientX - drag.x, event.clientY - drag.y) > 100 && event.timeStamp - drag.start < 180) {
    drag.fast = true
    if (!pending.value) {
      animate('error')
      say('啊！慢一点！')
    }
  }
  moved = true
  x.value = drag.left + event.clientX - drag.x
  y.value = drag.top + event.clientY - drag.y
}
function release(event) {
  clearTimeout(holdTimer)
  if (drag?.id !== event.pointerId) return
  const fast = drag.fast
  drag = null
  if (!moved) return
  // 仅在松手时靠近屏幕边缘才吸附。
  x.value = left.value <= 28 ? 12 : left.value >= width.value - 100 ? null : left.value
  y.value = top.value
  if (!pending.value) {
    if (fast) animate('error', 1920)
    else rest()
    if (!fast) say('好啦，就在这里陪你。')
  }
  try {
    localStorage.setItem(locationKey, JSON.stringify({ x: x.value, y: y.value }))
  } catch { /* 位置仅在当前页面生效。 */ }
}
function activate(event) {
  if (menu.value) return
  if (moved && event.detail !== 0) {
    moved = false
    return
  }
  scheduleClick(event)
}

// 等待连击结束后再打开聊天框，避免第二次点击落在聊天框上。
function scheduleClick(event) {
  clearTimeout(clickTimer)
  if (event.detail === 0 || pending.value || busy.value) {
    clicks = 0
    toggle()
    return
  }
  if (pose.value === 'sleep') {
    play('error', 1920, '谁把我叫醒啦？')
    return
  }
  clicks++
  clickTimer = setTimeout(() => {
    if (clicks === 1) toggle()
    else play(clicks >= 5 ? 'cool' : clicks >= 3 ? 'happy' : 'pet')
    clicks = 0
  }, 300)
}

async function toggle() {
  bubble.value = ''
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

const chat = ref(props.admin)
const knowledge = ref(false)

function mode(useChat, useKnowledge = false) {
  chat.value = useChat
  knowledge.value = useKnowledge
}
let controller
onBeforeUnmount(() => {
  disposed = true
  controller?.abort()
  clearTimeout(timer)
  clearTimeout(sleepTimer)
})

function submitQuestion() {
  const command = question.value.trim().replace(/^[@＠]小隅\s*/, '').replace(/[！!。]+$/, '')
    .replace(/^(?:穿上?|换上?)?小?裙子$/, '小裙子').replace(/^摸摸头?$/, '摸头')
  const action = actions.find(item => item[1] === command)
  if (action) {
    question.value = ''
    play(action[0])
    return
  }
  if (/^[@＠]小隅\s*(?:请|帮我|请帮我)?\s*(?:生成|提取|写|总结)(?:一下|一份|一个)?(?:这篇|当前|本文的|本文)?(?:文章)?(?:的)?摘要[。！!？?]*$/.test(question.value.trim())) {
    if (props.admin) {
      const event = new CustomEvent('xiaoyu-summary', { cancelable: true })
      if (!window.dispatchEvent(event)) {
        question.value = ''
        toggle()
      } else {
        messages.value.push({ answer: '请先打开「写文章」或编辑一篇文章，输入正文后再让我生成摘要。' })
        scroll()
      }
      return
    }
    if (props.currentId) {
      mode(true, true)
      ask(question.value, props.currentId)
      return
    }
  }
  ask(question.value)
}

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
  <aside class="xiaoyu" :class="{ admin }" :style="position" @keydown.esc="menu ? closeMenu() : open && toggle()">
    <div v-if="bubble && !open" class="speech" :class="{ below: top < 80 }" role="status">{{ bubble }}</div>
    <div v-if="menu" ref="popup" class="pet-menu" role="group" aria-label="小隅快捷操作" @contextmenu.prevent>
      <div class="pet-heading"><strong>小隅</strong><button aria-label="关闭快捷菜单" @click="closeMenu()">×</button></div>
      <div class="pet-actions">
        <button v-for="[id, label] in actions" :key="id" :disabled="pending || busy" @click="play(id)">{{ label }}</button>
      </div>
      <div class="pet-options">
        <button @click="toggleSpeech">{{ muted ? '开启气泡' : '关闭气泡' }}</button>
        <button :disabled="pending || busy" @click="$emit('hide')">隐藏小隅</button>
      </div>
    </div>
    <section v-show="open" aria-label="小隅站内助手">
      <header title="拖动对话框" @pointerdown="grabPanel" @pointermove="movePanel"
        @pointerup="releasePanel" @pointercancel="releasePanel" @lostpointercapture="releasePanel">
        <strong>小隅</strong><small>{{ knowledge ? '博客问答' : chat ? '千问对话' : '站内文章检索' }}</small>
        <button type="button" :disabled="busy || pending" @click="$emit('hide')">隐藏小隅</button>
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
            <router-link v-if="!admin && (!source.kind || source.kind === 'article')"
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
        <form @submit.prevent="submitQuestion">
          <input ref="input" v-model="question" maxlength="120" aria-label="向小隅提问" :placeholder="admin ? '@小隅 生成摘要' : chat ? '想和小隅聊什么？' : '输入文章关键词'">
          <button :disabled="pending || !question.trim()">发送</button>
        </form>
      </footer>
    </section>
    <button ref="trigger" class="cat" @contextmenu.prevent="showMenu" @keydown.shift.f10.prevent="showMenu" @pointermove="hover($event); move($event)" @pointerdown="grab" @pointerup="release" @pointercancel="release" :aria-expanded="open" aria-label="小隅站内助手，右键打开快捷菜单" title="单击聊天 · 双击摸头 · 右键或长按菜单" @click="activate">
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
.xiaoyu { position: fixed; width: 72px; height: 72px; z-index: 900; color: rgb(var(--v-theme-on-surface)); font-size: 14px; }
.admin { --v-theme-surface: 255,255,255; --v-theme-on-surface: 35,52,75; }
.admin section { background: var(--el-bg-color); color: var(--el-text-color-primary); }
.admin button, .admin input, .admin textarea { font: inherit; }
button { cursor: pointer; border: 0; background: transparent; color: inherit; }
.cat { touch-action: none; user-select: none; padding: 0; display: block; margin-left: auto; width: 72px; height: 72px; overflow: hidden; }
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
  /* 12 帧，每帧 72px。百分比定位会按容器与背景的宽度差计算。 */
  to { background-position-x: -864px; }
}
@media (prefers-reduced-motion: reduce) {
  .sprite { animation: none; }
}
section { position: absolute; left: var(--panel-left); top: var(--panel-shift); display: flex; flex-direction: column; width: var(--panel-width); height: var(--panel-height); box-sizing: border-box; background: rgb(var(--v-theme-surface)); border-radius: 20px; box-shadow: 0 8px 40px #142a3533; overflow: auto; }
header, form { display: flex; align-items: center; gap: 10px; }
header { background: #225e56; color: white; padding: 10px 18px; }
header strong { font-size: 18px; }
header button:first-of-type { margin-left: auto; font-size: 13px; }
header button:last-child { font-size: 22px; width: 28px; }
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
header { flex-wrap: wrap; cursor: grab; touch-action: none; user-select: none; }
header:active { cursor: grabbing; }
header button { cursor: pointer; }
.cat { -webkit-touch-callout: none; }
@media (pointer: coarse) {
  .pet-menu button { min-height: 42px; }
  form input { font-size: 16px; }
  header { padding: 8px 12px; }
}
header button:not(:last-child) { font-size: 13px; }
.speech {
  position: absolute;
  left: var(--bubble-left);
  bottom: calc(100% + 10px);
  width: min(180px, 100vw - 24px);
  box-sizing: border-box;
  padding: 8px 10px;
  border: 2px solid #563e32;
  border-radius: 14px;
  background: #fffaf0;
  box-shadow: 2px 3px #563e32;
  color: #563e32;
  text-align: center;
  font-size: 13px;
  line-height: 18px;
  pointer-events: none;
}
.speech::after {
  content: '';
  position: absolute;
  left: calc(var(--tail) - 8px);
  bottom: -8px;
  width: 12px;
  height: 12px;
  background: inherit;
  border: solid #563e32;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}
.speech.below { top: calc(100% + 10px); bottom: auto; }
.speech.below::after { top: -8px; bottom: auto; transform: rotate(225deg); }
section { z-index: 1; }
header button { white-space: nowrap; }
.pet-menu {
  position: absolute;
  z-index: 2;
  left: var(--menu-left);
  top: var(--menu-top);
  width: var(--menu-width);
  max-height: var(--menu-height);
  overflow: auto;
  box-sizing: border-box;
  padding: 10px;
  background: #fffaf0;
  color: #563e32;
  border: 2px solid #563e32;
  border-radius: 14px;
  box-shadow: 3px 4px #563e32;
}
.pet-heading, .pet-options { display: flex; align-items: center; justify-content: space-between; }
.pet-heading { padding-left: 8px; color: #225e56; }
.pet-actions { display: grid; grid-template-columns: 1fr 1fr; gap: 3px; }
.pet-menu button { padding: 5px 8px; line-height: 20px; border-radius: 7px; }
.pet-menu button:is(:hover, :focus-visible):enabled { background: #225e56; color: white; }
.pet-options { border-top: 1px solid #dfd4c0; margin-top: 6px; padding-top: 6px; }
</style>
