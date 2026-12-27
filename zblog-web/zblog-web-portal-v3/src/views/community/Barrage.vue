<template>
  <PageBanner :label="label" title="留言">
    <BarrageStage v-bind="stage" @send="send" @like="like" @pause="paused = !paused" />
    <template #plain>
      <BarrageStage v-bind="stage" @send="send" @like="like" @pause="paused = !paused" />
    </template>
  </PageBanner>
</template>
<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import PageBanner from '@/components/PageBanner.vue'
import portal from '@/api/portal'
import socket from '@/utils/websocket'
import { useReading } from '@/composables/useReading'
import BarrageStage from './BarrageStage.vue'
import { useWebsiteStore } from '@/stores/website'
const site = useWebsiteStore()
const label = computed(() => site.pages.message?.some(row => row.pageCover) || !site.pages.barrage?.length ? 'message' : 'barrage')
defineOptions({ name: 'PortalBarrage' })
const { data, loading, error, retry } = useReading(() => true, () => portal.queryBarrageMessageList())
const live = ref([])
const rows = computed(() => {
  const map = new Map()
  for (const item of [...live.value, ...(data.value || [])]) map.set(String(item.id), item)
  return [...map.values()].slice(0, 100)
})
const paused = ref(matchMedia('(prefers-reduced-motion: reduce)').matches)
const text = ref('')
const notice = ref('')
const busy = ref(false)
const liked = ref(new Set())
const topic = '/topic/barrageMessage'
onMounted(() => {
  socket.subscribe(topic, item => {
    if (item?.id) live.value = [item, ...live.value].slice(0, 60)
  })
  socket.connect().catch(() => { notice.value = '实时连接暂不可用，可手动刷新。' })
})
onBeforeUnmount(() => {
  socket.unsubscribe(topic)
  socket.disconnect()
})
const stage = computed(() => ({ rows: rows.value, busy: busy.value, paused: paused.value, liked: liked.value, notice: error.value || notice.value, loading: loading.value }))
async function send(value, clear) {
  text.value = value
  if (!text.value.trim() || busy.value) return
  busy.value = true
  try {
    await portal.addBarrageMessage({ content: text.value.trim() })
    clear()
    notice.value = '已提交，审核通过后展示。'
    retry()
  } catch (e) { notice.value = e.message } finally { busy.value = false }
}
async function like(item) {
  if (busy.value || liked.value.has(item.id)) return
  busy.value = true
  try {
    const result = await portal.likeBarrageMessage({ barrageMessageId: item.id })
    if (result.data) item.likeCount = Number(item.likeCount || 0) + 1
    liked.value.add(item.id)
  } catch (e) { notice.value = e.message } finally { busy.value = false }
}
</script>
