<template>
  <router-link v-if="to" class="bell" :to="to" :aria-label="'消息通知中心，未读 ' + unread + ' 条'">
    <bell /><span v-if="unread">{{ unread > 99 ? '99+' : unread }}</span>
  </router-link>
</template>
<script setup>
import { Bell } from '@element-plus/icons-vue'
import { onBeforeUnmount, watch } from 'vue'
import { unread, inbox, resetUnread } from '@/services/ops'

const props = defineProps({ to: String })
let timer
function poll() {
  if (props.to && !document.hidden) inbox().catch(() => {})
}
watch(() => props.to, path => {
  clearInterval(timer)
  resetUnread()
  if (path) {
    poll()
    timer = setInterval(poll, 60000)
  }
}, { immediate: true })
document.addEventListener('visibilitychange', poll)
onBeforeUnmount(() => {
  clearInterval(timer)
  resetUnread()
  document.removeEventListener('visibilitychange', poll)
})
</script>
<style scoped>
.bell { display:grid; place-items:center; width:28px; height:30px; position:relative; color:inherit; }
.bell svg { width:18px; }
.bell span { position:absolute; right:-6px; top:-3px; min-width:16px; text-align:center; background:#d54154; color:white; font:11px/16px var(--admin-font); border-radius:10px; padding:0 3px; }
</style>
