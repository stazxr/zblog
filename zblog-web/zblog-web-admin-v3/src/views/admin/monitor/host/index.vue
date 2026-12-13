<script setup>
import { computed, onMounted, onBeforeUnmount, ref } from 'vue'
import { ElButton, ElProgress, ElTable, ElTableColumn } from 'element-plus'
import 'element-plus/es/components/progress/style/css'
import 'element-plus/es/components/table/style/css'
import { getHost } from '@/api/monitor'
import UsageTrend from '@/components/UsageTrend.vue'
defineOptions({ name: 'HostMonitoring' })

const host = ref(null)
const samples = ref([])
const busy = ref(false)
const error = ref('')
const controller = new AbortController()
const disks = { dirName:'盘符路径', typeName:'文件系统', sysTypeName:'盘符类型', total:'总大小', free:'可用大小', used:'已用大小' }
const titles = { cpu:'CPU', memory:'内存', swap:'交换区', jvm:'JVM' }
const metrics = computed(() => Object.entries(titles).map(([key,title]) => {
  const item = host.value[key] || {}
  const value = parseFloat(key === 'cpu' ? item.used : item.usageRate)
  return { key, title, item, percent: Number.isFinite(value) ? Math.max(0, Math.min(100, value)) : null }
}))
let timer
async function refresh() {
  if (busy.value) return
  busy.value = true
  try {
    const data = await getHost(controller.signal)
    if (!data?.sys) throw new Error('主机信息暂不可用')
    host.value = data
    error.value = ''
    const [cpu, memory] = metrics.value
    if (cpu.percent != null && memory.percent != null) {
      samples.value = [...samples.value.slice(-6), { time:data.time, cpu:cpu.percent, memory:memory.percent }]
    }
  } catch (cause) {
    if (!controller.signal.aborted) error.value = cause.message
  } finally {
    busy.value = false
  }
}
onMounted(() => {
  refresh()
  timer = setInterval(refresh, 10000)
})
onBeforeUnmount(() => {
  clearInterval(timer)
  controller.abort()
})
</script>
<template>
  <section>
    <div class="summary">
      <template v-if="host">
        <strong>{{ host.sys.os }}</strong><span>IP {{ host.sys.serverIp }}</span>
        <span>已运行 {{ host.sys.runtime }}</span><span>上次采集 {{ host.time }}</span>
      </template>
      <ElButton :loading="busy" @click="refresh">刷新</ElButton>
    </div>
    <p v-if="error" role="alert">{{ error }}，10 秒后自动重试</p>
    <template v-if="host">
      <div class="metrics">
        <article v-for="{key,title,item,percent} in metrics" :key="key">
          <strong>{{ title }}使用率</strong>
          <ElProgress v-if="percent != null" type="dashboard" :width="112" :percentage="percent" :color="percent >= 90 ? '#db5952' : '#2788ca'" />
          <span v-else>暂无读数</span>
          <template v-if="key === 'cpu'">
            <span>{{ item.coreNum }} 核 · {{ item.logicNum }} 逻辑 CPU</span>
            <small>{{ item.packageNum }} 个物理 CPU · {{ item.name }}</small>
          </template>
          <template v-else>
            <span>{{ item.used }} / {{ item.total }}</span>
            <small>空闲 {{ item.available }} <template v-if="item.max">· 最大 {{ item.max }}</template></small>
          </template>
        </article>
      </div>
      <ElTable border :data="host.sysFiles || []">
        <ElTableColumn v-for="(label,key) in disks" :key="key" :prop="key" :label="label" min-width="112" show-overflow-tooltip />
        <ElTableColumn label="使用率" width="100"><template #default="{row}">{{ row.usage }}%</template></ElTableColumn>
        <template #empty><MusesEmpty description="暂无磁盘数据" /></template>
      </ElTable>
      <div class="trends">
        <UsageTrend title="CPU" field="cpu" :samples="samples" />
        <UsageTrend title="内存" field="memory" :samples="samples" />
      </div>
    </template>
  </section>
</template>
<style scoped>
.summary { display:flex; align-items:center; flex-wrap:wrap; gap:16px }
.metrics,.trends { display:grid; gap:14px; grid-template-columns:repeat(2,minmax(0,1fr)); margin:18px 0 }
.metrics { grid-template-columns:repeat(4,minmax(0,1fr)) }
article { display:grid; justify-items:center; text-align:center; padding:16px 8px; gap:6px; border:1px solid #e2e8ee; border-radius:8px }
small { color:#627187 }
[role=alert] { color:#b33 }
@media(max-width:950px){.metrics{grid-template-columns:repeat(2,minmax(0,1fr))}.trends{grid-template-columns:minmax(0,1fr)}}
</style>
