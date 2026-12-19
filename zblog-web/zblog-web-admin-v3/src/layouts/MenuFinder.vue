<template>
  <button
    v-if="current"
    class="favorite-toggle"
    :aria-pressed="stars.has(current.path)"
    :aria-label="stars.has(current.path) ? '取消收藏当前菜单' : '收藏当前菜单'"
    :title="stars.has(current.path) ? '取消收藏当前菜单' : '收藏当前菜单'"
    @click="emit('toggle', current.path)"
  >
    <star-filled v-if="stars.has(current.path)" /><star v-else />
  </button>
  <button
    class="finder-trigger"
    aria-haspopup="dialog"
    aria-label="搜索菜单"
    aria-keyshortcuts="Control+k Meta+k"
    @click="open"
  >
    <search />
    <kbd>Ctrl K</kbd>
  </button>
  <teleport to="body">
    <dialog ref="dialog" class="finder" aria-label="菜单导航" @click.self="dialog.close()">
      <div>
        <div class="prompt">
          <search />
          <input
            ref="input"
            v-model="query"
            aria-label="搜索菜单"
            placeholder="搜索菜单、拼音或首字母"
            autocomplete="off"
            @keydown="keys"
          />
          <button aria-label="关闭搜索" @click="dialog.close()"><close /></button>
        </div>
        <div class="filters">
          <button
            v-for="name in sections"
            :key="name"
            :aria-pressed="!terms.length && section === name"
            @click="switchTo(name)"
          >
            {{ name }}
          </button>
          <button v-if="!terms.length && section === '最近访问' && recent.length" class="clear" @click="emit('clear')">
            清空
          </button>
        </div>
        <div class="results">
          <div
            v-for="(page, i) in results"
            :key="page.path"
            class="result"
            :class="{ selected: i === selected }"
            :draggable="sorting"
            @dragstart="dragging = i"
            @dragend="dragging = -1"
            @dragover.prevent
            @drop.prevent="sorting && emit('move', dragging, i)"
          >
            <button class="destination" @click="visit(page)" @focus="selected = i">
              <menu-icon :name="page.icon" />
              <span
                >{{ page.title }}<small>{{ page.trail.slice(0, -1).join(' / ') || page.path }}</small></span
              >
            </button>
            <template v-if="sorting">
              <button :aria-label="'上移' + page.title" :disabled="i === 0" @click="emit('move', i, i - 1)">
                <arrow-up />
              </button>
              <button
                :aria-label="'下移' + page.title"
                :disabled="i === results.length - 1"
                @click="emit('move', i, i + 1)"
              >
                <arrow-down />
              </button>
            </template>
            <button
              :aria-label="(stars.has(page.path) ? '取消收藏' : '收藏') + page.title"
              class="star"
              :aria-pressed="stars.has(page.path)"
              @click="emit('toggle', page.path)"
            >
              <star-filled v-if="stars.has(page.path)" /><star v-else />
            </button>
          </div>
          <p v-if="!results.length">
            {{
              terms.length ? '没有匹配的菜单' : section === '我的收藏' ? '点击菜单右侧的星标即可收藏' : '暂无可用记录'
            }}
          </p>
        </div>
        <footer>
          <span>{{ results.length }} 项</span
          >{{ sorting ? '拖动或使用上下按钮排序' : '↑ ↓ 选择 · Enter 打开 · Esc 关闭' }}
        </footer>
      </div>
    </dialog>
  </teleport>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, shallowRef, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, Star, StarFilled, Close, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import MenuIcon from './MenuIcon.vue'

const props = defineProps({ pages: Array, recent: Array, favorites: Array })
const emit = defineEmits(['toggle', 'move', 'clear', 'open'])
const router = useRouter()
const route = useRoute()
const dialog = ref()
const input = ref()
const query = ref('')
const section = ref('全部菜单')
const selected = ref(0)
const dragging = ref(-1)
const pinyin = shallowRef()
const current = computed(() => props.pages.find((page) => page.path === route.path))
const stars = computed(() => new Set(props.favorites.map((page) => page.path)))
const sections = ['全部菜单', '我的收藏', '最近访问']
const terms = computed(() => query.value.trim().toLowerCase().split(/\s+/).filter(Boolean))
const sorting = computed(() => section.value === '我的收藏' && !terms.value.length)
const index = computed(() =>
  props.pages.map((page) => {
    const text = page.trail.join('')
    const syllables = pinyin.value?.(text, { toneType: 'none', type: 'array' }) || []
    const keywords = [text, page.path, syllables.join(''), syllables.map((word) => word[0]).join('')]
    return { page, keywords: keywords.join(' ').toLowerCase() }
  })
)
const results = computed(() => {
  if (terms.value.length)
    return index.value
      .filter((item) => terms.value.every((term) => item.keywords.includes(term)))
      .map((item) => item.page)
  if (section.value === '我的收藏') return props.favorites
  if (section.value === '最近访问') return props.recent
  return props.pages
})

watch([query, section], () => {
  selected.value = 0
  if (dialog.value?.open) dialog.value.querySelector('.results').scrollTop = 0
})
watch(results, (rows) => {
  selected.value = Math.min(selected.value, Math.max(0, rows.length - 1))
})
watch(
  () => route.fullPath,
  () => dialog.value?.close()
)

defineExpose({ open })
async function open() {
  if (dialog.value.open) return input.value.focus()
  emit('open')
  section.value = props.favorites.length ? '我的收藏' : props.recent.length ? '最近访问' : '全部菜单'
  query.value = ''
  selected.value = 0
  await nextTick()
  dialog.value.showModal()
  input.value.focus()
  dialog.value.querySelector('.results').scrollTop = 0
  if (!pinyin.value) {
    try {
      pinyin.value = (await import('pinyin-pro')).pinyin
    } catch {
      /* 中文和路径搜索仍可用 */
    }
  }
}

function shortcut(event) {
  if (event.isComposing || event.altKey || !(event.ctrlKey || event.metaKey) || event.key.toLowerCase() !== 'k') return
  if (!dialog.value.open) {
    if (event.target.closest?.('.cm-editor, [contenteditable="true"], textarea')) return
    const overlays = document.querySelectorAll('dialog[open], [aria-modal="true"]')
    if ([...overlays].some((el) => el.getClientRects().length)) return
  }
  event.preventDefault()
  open()
}
onMounted(() => window.addEventListener('keydown', shortcut))
onBeforeUnmount(() => window.removeEventListener('keydown', shortcut))

function visit(page) {
  if (!page) return
  dialog.value.close()
  router.push(page.path)
}
function keys(event) {
  if (event.isComposing || !results.value.length) return
  if (event.key === 'Enter') return visit(results.value[selected.value])
  if (!['ArrowUp', 'ArrowDown'].includes(event.key)) return
  event.preventDefault()
  const n = results.value.length
  selected.value = (selected.value + (event.key === 'ArrowDown' ? 1 : n - 1) + n) % n
  dialog.value.querySelectorAll('.result')[selected.value]?.scrollIntoView({ block: 'nearest' })
}
function switchTo(name) {
  query.value = ''
  section.value = name
  input.value.focus()
  dialog.value.querySelector('.results').scrollTop = 0
}
</script>

<style scoped>
.finder-trigger {
  align-items: center;
  gap: 6px;
}
kbd {
  font: inherit;
  font-size: 12px;
  padding: 2px 5px;
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
}
.favorite-toggle[aria-pressed='true'],
.finder .star[aria-pressed='true'] {
  color: var(--admin-active);
}
.finder {
  position: fixed;
  margin: 11dvh auto 0;
  padding: 0;
  width: min(560px, 94vw);
  max-height: 82dvh;
  background: var(--el-bg-color-overlay);
  color: var(--el-text-color-primary);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  box-shadow: 0 20px 60px #10213538;
}
.finder::backdrop {
  background: #101c3059;
}
.finder > div {
  display: flex;
  flex-direction: column;
  max-height: 80dvh;
}
.prompt,
.filters,
.result,
.finder button,
footer {
  display: flex;
  align-items: center;
}
.prompt {
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.prompt input {
  flex: 1;
  min-width: 0;
  background: transparent;
  border: none;
  outline: none;
  font: inherit;
  font-size: 16px;
  color: inherit;
}
.finder svg {
  width: 18px;
  height: 18px;
}
.finder button {
  cursor: pointer;
  background: none;
  font: inherit;
  font-size: 13px;
  border: 0;
  color: var(--el-text-color-regular);
  border-radius: 6px;
  min-height: 34px;
  min-width: 32px;
  justify-content: center;
}
.finder button:disabled {
  opacity: 0.35;
  cursor: default;
}
.finder button:focus-visible {
  outline: 2px solid var(--admin-active);
}
.filters {
  gap: 4px;
  padding: 10px 12px 4px;
}
.filters button {
  padding: 0 10px;
}
.clear {
  margin-left: auto;
}
.results {
  overflow: auto;
  overscroll-behavior: contain;
  padding: 6px 12px 12px;
  min-height: 0;
  max-height: 48dvh;
  scrollbar-width: thin;
}
.result {
  border-radius: 8px;
  padding-right: 5px;
}
.result:hover,
.result.selected {
  background: var(--el-fill-color-light);
}
.finder button[aria-pressed='true'],
.finder button:not(:disabled):hover {
  color: var(--admin-active);
  background: var(--admin-tint);
}
.finder .destination {
  flex: 1;
  min-width: 0;
  justify-content: start;
  text-align: left;
  padding: 10px 12px;
  gap: 14px;
  font-size: 14px;
  color: inherit;
}
.destination span {
  overflow-wrap: anywhere;
}
.destination small {
  display: block;
  margin-top: 3px;
  color: var(--el-text-color-secondary);
}
.results p {
  text-align: center;
  padding: 32px 0;
}
footer {
  padding: 12px 18px;
  border-top: 1px solid var(--el-border-color-lighter);
  font-size: 12px;
  color: var(--el-text-color-secondary);
  justify-content: space-between;
}
@media (max-width: 1050px) {
  kbd {
    display: none;
  }
}
@media (max-width: 760px) {
  .finder {
    margin-top: 4dvh;
  }
  .finder .result button:not(.destination) {
    min-width: 40px;
  }
  .filters button {
    padding: 0 6px;
  }
  .finder button {
    min-height: 40px;
  }
  footer {
    display: none;
  }
}
</style>
