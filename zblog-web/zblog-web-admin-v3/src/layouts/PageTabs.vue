<script setup>
import { ref, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ArrowLeft, ArrowRight, Lock, MoreFilled } from '@element-plus/icons-vue'
import { ElIcon } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'

import { confirmChanges } from '@/router/pageChanges'
const route = useRoute()
const router = useRouter()
const tabs = defineModel({ required: true })
const strip = ref()
const popup = ref()
const target = ref(null)
const position = ref({})
function dismiss() {
  target.value = null
}
const left = ref(false)
const right = ref(false)
function edges() {
  const el = strip.value
  if (!el) return
  left.value = el.scrollLeft > 1
  right.value = el.scrollLeft + el.clientWidth < el.scrollWidth - 1
}
function slide(direction) {
  strip.value.scrollBy({
    left: direction * strip.value.clientWidth * 0.75,
    behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'instant' : 'smooth'
  })
}
function wheel(event) {
  if (event.ctrlKey || event.shiftKey || Math.abs(event.deltaX) >= Math.abs(event.deltaY)) return
  if (event.deltaY > 0 ? right.value : left.value) {
    event.preventDefault()
    strip.value.scrollLeft += event.deltaY * (event.deltaMode === 1 ? 16 : 1)
  }
}
const observer = new ResizeObserver(reveal)
watch(
  () => tabs.value.map((tab) => [tab.title, tab.pinned]),
  () => nextTick(reveal)
)
function reveal() {
  edges()
  const active = strip.value?.querySelector('.active')
  if (!active) return
  const bar = strip.value.getBoundingClientRect()
  const rect = active.getBoundingClientRect()
  if (rect.left < bar.left) strip.value.scrollLeft += rect.left - bar.left - 8
  if (rect.right > bar.right) strip.value.scrollLeft += rect.right - bar.right + 8
}
watch(
  () => route.fullPath,
  () => {
    dismiss()
    nextTick(reveal)
  },
  { immediate: true }
)
async function open(event, tab) {
  if (!tab) return
  const anchor = event.currentTarget.getBoundingClientRect()
  const x = event.type === 'contextmenu' ? event.clientX : anchor.left
  const y = event.type === 'contextmenu' ? event.clientY : anchor.bottom
  target.value = tab
  await nextTick()
  if (!popup.value) return
  const { width, height } = popup.value.getBoundingClientRect()
  position.value = {
    left: Math.max(8, Math.min(x, window.innerWidth - width - 8)) + 'px',
    top: Math.max(8, Math.min(y, window.innerHeight - height - 8)) + 'px'
  }
  popup.value.querySelector('button').focus({ preventScroll: true })
}
function closingTabs(action, tab) {
  const index = tabs.value.indexOf(tab)
  return tabs.value.filter((item, i) => {
    if (item.pinned || item.path === '/') return false
    if (action === '关闭左侧') return i < index
    if (action === '关闭右侧') return i > index
    if (action === '关闭其他') return item !== tab
    return action === '关闭全部' || item === tab
  })
}
function unavailable(action) {
  if (action.startsWith('关闭')) return !closingTabs(action, target.value).length
  return action === '取消固定' && target.value.path === '/'
}
function focusItem(event) {
  if (!['ArrowDown', 'ArrowUp', 'Home', 'End'].includes(event.key)) return
  event.preventDefault()
  const buttons = [...popup.value.querySelectorAll('button:enabled')]
  const index = buttons.indexOf(document.activeElement)
  const step = event.key === 'ArrowDown' ? 1 : -1
  const next =
    event.key === 'Home'
      ? 0
      : event.key === 'End'
        ? buttons.length - 1
        : (index + step + buttons.length) % buttons.length
  buttons[next]?.focus()
}
async function act(action, tab = target.value) {
  dismiss()
  const index = tabs.value.indexOf(tab)
  if (index < 0) return
  if (action === '固定' || action === '取消固定') {
    tab.pinned = !tab.pinned
    tabs.value = [...tabs.value].sort((a, b) => Number(!!b.pinned) - Number(!!a.pinned))
  } else if (action === '刷新') {
    if (!(await confirmChanges([tab.path]))) return
    if (route.path !== tab.path && (await router.push(tab.url))) return
    tab.revision++
  } else {
    const closing = closingTabs(action, tab)
    if (!closing.length) return
    // 非缓存页离开时由路由守卫确认。
    if (!(await confirmChanges(closing.filter((item) => item.cache).map((item) => item.path)))) return
    const destination = action === '关闭' ? tabs.value[index - 1] : action === '关闭全部' ? tabs.value[0] : tab
    if (closing.some((item) => item.path === route.path) && (await router.push(destination.url))) return
    tabs.value = tabs.value.filter((item) => !closing.includes(item))
  }
  nextTick(reveal)
}
defineExpose({
  refresh: () =>
    act(
      '刷新',
      tabs.value.find((tab) => tab.path === route.path)
    )
})
function outside(event) {
  if (!popup.value?.contains(event.target)) dismiss()
}
function escape(event) {
  if (event.key === 'Escape') dismiss()
}
onMounted(() => {
  observer.observe(strip.value)
  document.addEventListener('pointerdown', outside)
  document.addEventListener('keydown', escape)
  window.addEventListener('resize', dismiss)
})
onBeforeUnmount(() => {
  observer.disconnect()
  document.removeEventListener('pointerdown', outside)
  document.removeEventListener('keydown', escape)
  window.removeEventListener('resize', dismiss)
})
</script>
<template>
  <div class="tab-row">
    <button v-if="left || right" class="slide" aria-label="向左滚动标签" :disabled="!left" @click="slide(-1)">
      <arrow-left />
    </button>
    <nav
      ref="strip"
      class="tabs"
      aria-label="已打开页面"
      @scroll="dismiss();edges()"
      @wheel="wheel"
    >
      <div
        v-for="tab in tabs"
        :key="tab.path"
        :class="{ active: route.path === tab.path }"
        @contextmenu.prevent="open($event, tab)"
        @mousedown.middle.prevent
        @auxclick.middle.prevent="!tab.pinned && act('关闭', tab)"
      >
        <router-link :to="tab.url"
          ><el-icon v-if="tab.pinned && tab.path !== '/'" title="已固定"><lock /></el-icon>{{ tab.title }}</router-link
        >
        <button v-if="!tab.pinned" :aria-label="'关闭' + tab.title" @click="act('关闭', tab)">×</button>
      </div>
    </nav>
    <button v-if="left || right" class="slide" aria-label="向右滚动标签" :disabled="!right" @click="slide(1)">
      <arrow-right />
    </button>
    <button
      class="more"
      title="标签操作"
      aria-label="标签操作"
      aria-haspopup="menu"
      :aria-expanded="!!target"
      @click="
        open(
          $event,
          tabs.find((tab) => tab.path === route.path)
        )
      "
    >
      <more-filled />
    </button>
  </div>
  <teleport to="body">
    <div v-if="target" ref="popup" class="tab-popup" :style="position" role="menu" @keydown="focusItem">
      <strong :title="target.title">{{ target.title }}</strong>
      <button
        v-for="action in [
          '刷新',
          target.pinned ? '取消固定' : '固定',
          '关闭',
          '关闭左侧',
          '关闭右侧',
          '关闭其他',
          '关闭全部'
        ]"
        :key="action"
        role="menuitem"
        :disabled="unavailable(action)"
        @click="act(action)"
      >
        {{ action }}
      </button>
    </div>
  </teleport>
</template>
<style scoped>
.tab-row {
  display: flex;
  background: white;
  box-shadow: 0 2px 6px #27364a17;
}
.tab-row .tabs {
  flex: 1;
  min-width: 0;
  box-shadow: none;
  scrollbar-width: thin;
}
.more {
  flex: none;
  display: grid;
  place-items: center;
  width: 38px;
  border-left: 1px solid var(--el-border-color-lighter);
}
.more svg {
  width: 16px;
}
.more:hover,
.more[aria-expanded='true'] {
  color: var(--admin-active);
  background: var(--admin-tint);
}
.tab-popup strong {
  display: block;
  padding: 8px 14px;
  max-width: 132px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--el-text-color-secondary);
  border-bottom: 1px solid var(--el-border-color-lighter);
  font-size: 12px;
  font-weight: 500;
}
.tab-popup {
  position: fixed;
  z-index: 3000;
  background: white;
  padding: 5px;
  border: 1px solid #e2e8ef;
  border-radius: 8px;
  box-shadow: 0 5px 20px #172c4930;
  max-height: 85dvh;
  overflow: auto;
}
.tab-popup button,
.more {
  background: white;
  border: 0;
  color: #33445a;
  cursor: pointer;
}
.tab-popup button {
  display: block;
  width: 160px;
  text-align: left;
  padding: 9px 14px;
  border-radius: 5px;
}
.tab-popup button:enabled:hover,
.tab-popup button:focus-visible {
  background: #edf6ff;
  color: #126cb5;
}
.tab-popup button:disabled {
  opacity: 0.45;
}
@media (max-width: 760px), (pointer: coarse) {
  .more {
    width: 46px;
    border-left: 1px solid #e6ebf1;
  }
  .tab-popup button {
    min-height: 44px;
    font-size: 15px;
  }
  .tab-row .tabs {
    padding: 5px 10px;
    scrollbar-width: none;
  }
  .tab-row .tabs a {
    padding: 8px 10px;
  }
  .tab-row .tabs button {
    padding: 8px 10px;
    font-size: 16px;
  }
}
.workspace .tab-row .tabs {
  scrollbar-width: none;
  overflow-y: hidden;
}
.tabs::-webkit-scrollbar {
  display: none;
}
.tabs > div {
  flex: none;
}
.slide {
  display: grid;
  place-items: center;
  width: 32px;
  color: var(--el-text-color-regular);
  background: none;
  border: 0;
  cursor: pointer;
}
.slide svg {
  width: 15px;
}
.slide:hover:enabled {
  color: var(--admin-active);
  background: var(--admin-tint);
}
.slide:disabled {
  opacity: 0.35;
  cursor: default;
}
</style>
