<template>
  <section v-loading="busy">
    <header>
      <h2>日志概览</h2>
      <div>
        <el-radio-group v-model="days" :disabled="busy" @change="load">
          <el-radio-button v-for="n in [1, 7, 30]" :key="n" :value="n">{{
            n === 1 ? '今日' : '近' + n + '天'
          }}</el-radio-button>
        </el-radio-group>
        <el-button @click="load">刷新</el-button>
      </div>
    </header>
    <el-alert v-if="error" type="error" :title="error" :closable="false" />
    <template v-if="data.summary">
      <p>按采样前的分钟统计汇总，升级后开始计数，约 3 秒更新。成功率 {{ rate }}</p>
      <div class="cards">
        <article v-for="(name, key) in labels" :key="key">
          <span>{{ name }}</span><strong>{{ data.summary[key] }}</strong>
        </article>
      </div>
      <article>
        <h3>{{ range === 1 ? '每小时' : '每日' }}请求量 · <small>蓝色为成功，红色为失败</small></h3>
        <div class="chart">
          <div
            v-for="(item, i) in hours"
            :key="i"
            :title="tick(i) + ' 共 ' + item.requests + ' 次，失败 ' + item.errors + ' 次'"
          >
            <i :style="{ height: (100 * item.errors) / max + '%', background: 'var(--el-color-danger)' }" />
            <i :style="{ height: (100 * (item.requests - item.errors)) / max + '%' }" />
            <small>{{ tick(i) }}</small>
          </div>
        </div>
      </article>
      <div class="ranks">
        <article v-for="key in ['popular', 'slow']" :key="key">
          <h3>{{ key === 'popular' ? '请求量排行' : '平均耗时排行' }}</h3>
          <el-table :data="data[key]">
            <el-table-column prop="title" label="操作" show-overflow-tooltip />
            <el-table-column prop="calls" label="次数" width="96" />
            <el-table-column prop="avgMs" label="平均耗时(ms)" width="120" />
          </el-table>
        </article>
      </div>
      <article>
        <h3>最近异常</h3>
        <el-table :data="data.recent">
          <el-table-column prop="eventTime" label="时间" width="155" />
          <el-table-column prop="title" label="操作" />
          <el-table-column prop="errorCode" label="错误码" />
          <el-table-column prop="traceId" label="流水号" />
        </el-table>
      </article>
    </template>
  </section>
</template>
<script setup>
import logApi from '@/api/log'
defineOptions({ name: 'LogOverview' })
const days = ref(1)
const range = ref(1)
const rate = computed(() => {
  const s = data.value.summary
  return Number(s.requests) ? ((1 - s.errors / s.requests) * 100).toFixed(2) + '%' : '—'
})
function tick(i) {
  if (range.value === 1) return i + '时'
  const d = new Date()
  d.setDate(d.getDate() - range.value + 1 + i)
  return d.getMonth() + 1 + '/' + d.getDate()
}
const data = ref({})
const labels = {
  requests: '请求总数',
  operations: '操作次数',
  errors: '失败次数',
  slowCount: '慢接口次数',
  averageMs: '平均耗时 (ms)'
}
const busy = ref(false)
const error = ref('')
const hours = computed(() =>
  Array.from(
    { length: range.value === 1 ? 24 : range.value },
    (_, i) => data.value.trend.find((t) => Number(t.hourNo) === i) || { requests: 0, errors: 0 }
  )
)
const max = computed(() => Math.max(1, ...hours.value.map((t) => Number(t.requests))))
async function load() {
  busy.value = true
  error.value = ''
  try {
    data.value = await logApi.logCenter('overview', { days: days.value })
    range.value = days.value
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
onMounted(load)
</script>
<style scoped>
header > div {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
section {
  padding: 16px;
}
header,
.chart {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.cards,
.ranks {
  display: grid;
  gap: 16px;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 165px), 1fr));
}
.ranks {
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 430px), 1fr));
}
article {
  min-width: 0;
  border: 1px solid var(--el-border-color-light);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
}
h2,
h3 {
  margin: 0 0 14px;
}
strong {
  display: block;
  font-size: 26px;
  margin-top: 10px;
}
small,
span,
p {
  color: var(--el-text-color-secondary);
  font-weight: 400;
}
.chart {
  overflow: auto;
  height: 185px;
  gap: 6px;
}
.chart div {
  display: flex;
  flex-direction: column;
  justify-content: end;
  align-items: center;
  height: 152px;
  flex: 1;
  min-width: 38px;
}
i {
  display: block;
  background: var(--el-color-primary);
  width: 60%;
  flex-shrink: 0;
}
</style>
