<template>
  <div ref="stage" class="stage" :class="{ paused: paused || hidden }">
    <div v-for="(item,i) in lanes" :key="i" class="lane" :style="{ top: i < 3 ? i * 52 + 'px' : 'auto', bottom: i >= 3 ? (i-3)*52 + 'px' : 'auto' }">
      <button
        v-if="item"
        :key="item.id + ':' + turns[i]"
        class="bubble"
        :style="{ animationDuration: seconds(item,i) + 's' }"
        :aria-pressed="liked.has(item.id)"
        @click="$emit('like',item)"
        @animationend="advance(i)"
      >
        <img v-if="item.avatar && !failed.has(item.avatar)" :src="item.avatar" alt="" @error="failed.add(item.avatar)">
        <b v-else>{{ (item.nickname || '客').slice(0,1) }}</b>
        <strong>{{ item.nickname || '访客' }}</strong> {{ item.content }} <span>{{ liked.has(item.id) ? '♥' : '♡' }} {{ item.likeCount || 0 }}</span>
      </button>
    </div>
    <div class="compose">
      <h1 class="sr-only">留言</h1>
      <form @submit.prevent="$emit('send', draft, () => draft = '')">
        <input v-model="draft" :disabled="busy" maxlength="200" placeholder="说点什么吧" aria-label="弹幕内容">
        <button :disabled="busy || !draft.trim()">发送</button>
      </form>
      <p role="status">{{ notice || (loading ? '正在加载…' : '') }}</p>
    </div>
    <div class="bottom">
      <button @click="scroll">向下查看留言 ↓</button>
      <button @click="$emit('pause')">{{ paused ? '继续播放' : '暂停弹幕' }}</button>
    </div>
  </div>
</template>
<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'
const props = defineProps({ rows: Array, paused: Boolean, liked: Set, loading: Boolean, notice: String, busy: Boolean })
defineEmits(['like', 'send', 'pause'])
const stage = ref()
const failed = ref(new Set())
const draft = ref('')
const hidden = ref(document.hidden)
const lanes = ref(Array(6).fill(null))
const turns = ref(Array(6).fill(0))
const width = ref(window.innerWidth)
let queue = []
// 一轨一条，完全离屏后再派发下一条。新消息插队，不改变正在播放的内容。
function advance(i) {
  lanes.value[i] = null
  const available = item => !lanes.value.some(active => active?.id === item.id)
  if (!queue.length) queue = props.rows.filter(available)
  const next = queue.findIndex(available)
  if (next >= 0) lanes.value[i] = queue.splice(next, 1)[0]
  turns.value[i]++
}
watch(() => props.rows, rows => {
  lanes.value = lanes.value.map(old => rows.find(item => item.id === old?.id) || null)
  queue = rows.filter(row => !lanes.value.includes(row))
  lanes.value.forEach((item, i) => { if (!item) advance(i) })
}, { immediate: true })
function seconds(item, i) {
  return (width.value + 110 + item.content.length * 16) / (72 + i * 6)
}
function scroll() {
  document.getElementById('letters')?.scrollIntoView({ behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'instant' : 'smooth' })
}
function visibility() { hidden.value = document.hidden }
const observer = new ResizeObserver(() => { width.value = stage.value.clientWidth })
onMounted(() => {
  observer.observe(stage.value)
  document.addEventListener('visibilitychange', visibility)
})
onBeforeUnmount(() => {
  observer.disconnect()
  document.removeEventListener('visibilitychange', visibility)
})
</script>
<style scoped>
.stage { position: relative; width: 100%; min-height: 540px; display: grid; place-items: center; color: white; overflow: hidden; text-align: center; text-shadow: 0 2px 10px #102c4099; }
.stage:not(.page-banner *) { background: linear-gradient(140deg,#264459,#368579); margin-top:64px; }
.lane { position:absolute; width:100%; height:46px; }
.lane:nth-child(n+4) { margin-bottom:45px; }
.bubble { position:absolute; left:0; display:flex; gap:10px; align-items:center; padding:7px 16px 7px 8px; background:#10233499; border:1px solid #ffffff45; border-radius:40px; white-space:nowrap; animation: flight linear; animation-fill-mode:both; animation-delay:-1.8s; }
.bubble img,.bubble b { width:28px; height:28px; border-radius:50%; background:#508881; line-height:28px; }
.bubble:hover,.bubble[aria-pressed=true] { background:#a94360; }
.paused .bubble { animation-play-state:paused; }
.bubble:hover,.bubble:focus-visible { animation-play-state:paused; }
@keyframes flight { from { transform:translateX(var(--distance)); } to { transform:translateX(-100%); } }
.stage { --distance:v-bind("width + 'px'"); }
.compose { width:min(490px,94%); margin-bottom:45px; }
h1 { font-size:34px; letter-spacing:.2em; }
form,.bottom { display:flex; align-items:center; justify-content:space-between; }
form { margin:12px 0; background:#fff; border-radius:36px; padding:6px 6px 6px 20px; box-shadow:0 10px 40px #102c4033; }
input { min-width:0; flex:1; color:#263749; }
form button { background:var(--primary-color,#22695d); padding:10px 22px; border-radius:26px; }
form button:disabled { opacity:.6; }
p { min-height:20px; font-size:14px; }
.bottom { position:absolute; bottom:0; gap:24px; font-size:14px; background:#142a4077; padding:8px 18px; border-radius:30px; }

.sr-only { position:absolute; width:1px; height:1px; overflow:hidden; clip-path:inset(50%); }
button,input { appearance:none; border:0; background:transparent; color:inherit; font:inherit; }
button { cursor:pointer; }
.bubble strong { color:#ffda80; font-size:14px; }
.compose { width:min(340px,94%); }
form { border:1px solid #ffffffbd; background:#10233440; backdrop-filter:blur(5px); padding:4px 5px 4px 18px; }
form:focus-within { border-color:white; box-shadow:0 0 0 3px #ffffff38; }
input { outline:none; height:34px; }
input::placeholder { color:#ffffffe0; }
form:not(:focus-within) button:disabled { display:none; }
form button { padding:6px 16px; }
.bottom { background:transparent; }
.bottom button { color:white; text-shadow:0 1px 4px #142a40; }
</style>
