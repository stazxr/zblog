<script setup>
import { ref, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const emit = defineEmits(['refresh'])
const route = useRoute()
const router = useRouter()
const home = { path:'/', title:'首页', url:'/' }
const tabs = ref([home])
const strip = ref()
const popup = ref()
const target = ref(null)
const position = ref({})
function dismiss() {
  target.value = null
}
function reveal() {
  const active = strip.value?.querySelector('.active')
  if (!active) return
  const bar = strip.value.getBoundingClientRect()
  const rect = active.getBoundingClientRect()
  if (rect.left < bar.left) strip.value.scrollLeft += rect.left - bar.left - 8
  if (rect.right > bar.right) strip.value.scrollLeft += rect.right - bar.right + 8
}
watch(() => route.fullPath, () => {
  dismiss()
  const current = tabs.value.find(tab => tab.path === route.path)
  if (current) current.url = route.fullPath
  else if (route.meta.trail) tabs.value.push({ path:route.path, url:route.fullPath, title:route.meta.trail.at(-1) })
  nextTick(reveal)
}, { immediate:true })
async function open(event,tab) {
  if (!tab) return
  const anchor = event.currentTarget.getBoundingClientRect()
  const x = event.type === 'contextmenu' ? event.clientX : anchor.left
  const y = event.type === 'contextmenu' ? event.clientY : anchor.bottom
  target.value = tab
  await nextTick()
  if (!popup.value) return
  const { width,height } = popup.value.getBoundingClientRect()
  position.value = {
    left:Math.max(8,Math.min(x,window.innerWidth-width-8))+'px',
    top:Math.max(8,Math.min(y,window.innerHeight-height-8))+'px'
  }
  popup.value.querySelector('button').focus({preventScroll:true})
}
async function act(action,tab = target.value) {
  dismiss()
  const index = tabs.value.indexOf(tab)
  if (index < 0) return
  if (action === '刷新') {
    if (route.path === tab.path) emit('refresh')
    else await router.push(tab.url)
  } else if (action === '关闭') {
    if (!index) return
    tabs.value.splice(index,1)
    if (route.path === tab.path) await router.push(tabs.value[index-1].url)
  } else {
    tabs.value = tabs.value.filter(item => item.path === '/' || (action === '关闭其他' && item === tab))
    await router.push(action === '关闭全部' ? '/' : tab.url)
  }
  nextTick(reveal)
}
function outside(event) {
  if (!popup.value?.contains(event.target)) dismiss()
}
function escape(event) {
  if (event.key === 'Escape') dismiss()
}
onMounted(() => {
  document.addEventListener('pointerdown',outside)
  document.addEventListener('keydown',escape)
  window.addEventListener('resize',dismiss)
})
onBeforeUnmount(() => {
  document.removeEventListener('pointerdown',outside)
  document.removeEventListener('keydown',escape)
  window.removeEventListener('resize',dismiss)
})
</script>
<template>
  <div class="tab-row">
    <nav ref="strip" class="tabs" aria-label="已打开页面" @scroll="dismiss">
      <div v-for="tab in tabs" :key="tab.path" :class="{ active:route.path === tab.path }" @contextmenu.prevent="open($event,tab)">
        <RouterLink :to="tab.url">{{ tab.title }}</RouterLink>
        <button v-if="tab.path !== '/'" :aria-label="'关闭' + tab.title" @click="act('关闭',tab)">×</button>
      </div>
    </nav>
    <button class="more" aria-label="标签操作" @click="open($event,tabs.find(tab => tab.path === route.path))">•••</button>
  </div>
  <Teleport to="body">
    <div v-if="target" ref="popup" class="tab-popup" :style="position" role="menu">
      <button v-for="action in ['刷新','关闭','关闭其他','关闭全部']" :key="action" role="menuitem"
        :disabled="action === '关闭' && target.path === '/'" @click="act(action)">{{ action }}</button>
    </div>
  </Teleport>
</template>
<style scoped>
.tab-row { display:flex; background:white; box-shadow:0 2px 6px #27364a17 }
.tab-row .tabs { flex:1; min-width:0; box-shadow:none; scrollbar-width:thin }
.more { display:none }
.tab-popup { position:fixed; z-index:3000; background:white; padding:5px; border:1px solid #e2e8ef; border-radius:8px; box-shadow:0 5px 20px #172c4930; max-height:85dvh; overflow:auto }
.tab-popup button,.more { background:white; border:0; color:#33445a; cursor:pointer }
.tab-popup button { display:block; width:128px; text-align:left; padding:9px 14px; border-radius:5px }
.tab-popup button:enabled:hover,.tab-popup button:focus-visible { background:#edf6ff; color:#126cb5 }
.tab-popup button:disabled { opacity:.45 }
@media(max-width:760px),(pointer:coarse) {
  .more { display:block; width:46px; border-left:1px solid #e6ebf1 }
  .tab-popup button { min-height:44px; font-size:15px }
  .tab-row .tabs { padding:5px 10px; scrollbar-width:none }
  .tab-row .tabs a { padding:8px 10px }
  .tab-row .tabs button { padding:8px 10px; font-size:16px }
}
</style>
