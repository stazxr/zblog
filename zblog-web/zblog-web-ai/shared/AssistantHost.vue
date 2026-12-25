<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import XiaoyuAssistant from './XiaoyuAssistant.vue'
import ai from './ai'

const props = defineProps({ account: String, currentId: String, admin: Boolean })
const site = props.admin ? 'admin' : 'portal'
const key = 'xiaoyu:hidden:' + site + ':' + props.account
const visible = ref(false)
const hidden = ref(false)
let version = 0

function hide(value) {
  hidden.value = value
  try {
    if (value) localStorage.setItem(key, '1')
    else localStorage.removeItem(key)
  } catch { /* 禁用本地存储时仅在当前页面生效 */ }
}

function update(event) {
  version++
  visible.value = event.detail[site + 'Visible'] === true
}

async function refresh() {
  const request = ++version
  try {
    const result = await ai.display()
    if (request === version) visible.value = (result.data ?? result)[site + 'Visible'] === true
  } catch { /* 配置不可用时保留上次显示状态 */ }
}

onMounted(() => {
  try { hidden.value = localStorage.getItem(key) === '1' } catch { /* 本地存储不可用 */ }
  window.addEventListener('xiaoyu-visibility', update)
  refresh()
})
onBeforeUnmount(() => {
  version++
  window.removeEventListener('xiaoyu-visibility', update)
})
</script>

<template>
  <template v-if="visible">
    <button v-if="hidden" type="button" class="restore-cat" @click="hide(false)">显示小隅</button>
    <xiaoyu-assistant v-else :admin="admin" :account="account" :current-id="currentId" @hide="hide(true)" />
  </template>
</template>

<style scoped>
.restore-cat {
  position: fixed;
  right: 12px;
  bottom: 10px;
  z-index: 1200;
  border: 1px solid #dbe4f0;
  border-radius: 16px;
  background: white;
  color: #475569;
  font-size: 12px;
  padding: 4px 10px;
  cursor: pointer;
}
</style>
