<template>
  <section class="usage">
    <div class="heading"><strong>用量统计 · 近 30 天</strong>
      <el-button text :loading="busy" @click="load">刷新</el-button>
    </div>
    <p v-if="failed" role="alert">统计读取失败，请检查权限和数据库迁移。</p>
    <template v-else>
      <div class="metrics">
        <div v-for="[label, value] in metrics" :key="label">{{ label }}<b>{{ value.toLocaleString() }}</b></div>
      </div>
      <p>按数据库日期汇总，含游客请求。仅统计已返回用量的 Token，已计量 {{ total('metered') }} / {{ total('requests') }} 次。未调用模型的站内检索不计入。</p>
      <template v-if="days.length">
        <div class="heading"><strong>每日请求 · 有调用的日期</strong><span>成功 / 未完成</span></div>
        <div class="chart">
          <div v-for="row in [...days].reverse()" :key="row.day" class="column"
            :title="row.day + ' · 成功 ' + row.successes + ' / 请求 ' + row.requests">
            <small>{{ row.requests }}</small>
            <i :style="{ height: (row.requests - row.successes) / peak * 112 + 'px' }"></i>
            <i :style="{ height: row.successes / peak * 112 + 'px' }"></i>
            <small>{{ row.day.slice(5) }}</small>
          </div>
        </div>
      </template>
      <details v-if="days.length">
        <summary>按日查看</summary>
        <div class="scroll"><table>
          <thead><tr><th>日期</th><th>请求</th><th>游客</th><th>成功</th><th>已计量</th><th>输入 Token</th><th>输出 Token</th></tr></thead>
          <tbody><tr v-for="row in days" :key="row.day">
            <td>{{ row.day }}</td><td>{{ row.requests }}</td><td>{{ row.guests }}</td><td>{{ row.successes }}</td>
            <td>{{ row.metered }}</td><td>{{ row.inputTokens }}</td><td>{{ row.outputTokens }}</td>
          </tr></tbody>
        </table></div>
      </details>
    </template>
  </section>
</template>
<script setup>
defineOptions({ name: 'AiUsage' })
import { computed, ref, onMounted } from 'vue'
import { ElButton } from 'element-plus'
import api from '@/api/aiConfig'

const days = ref([])
const peak = computed(() => Math.max(1, ...days.value.map(row => Number(row.requests))))
const busy = ref(false)
const failed = ref(false)
const total = key => days.value.reduce((n, row) => n + Number(row[key]), 0)
const metrics = computed(() => [
  ['模型请求', total('requests')], ['成功', total('successes')],
  ['未完成', total('requests') - total('successes')], ['游客请求', total('guests')],
  ['输入 Token', total('inputTokens')], ['输出 Token', total('outputTokens')]
])
async function load() {
  busy.value = true
  try {
    days.value = await api.usage() || []
    failed.value = false
  } catch {
    failed.value = true
  } finally {
    busy.value = false
  }
}
onMounted(load)
</script>
<style scoped>
.chart { display:flex; gap:6px; overflow:auto; margin:14px 0; }
.column { min-width:44px; flex:1; display:flex; flex-direction:column; justify-content:flex-end; align-items:center; gap:0; }
.column i { width:22px; background:var(--el-color-warning); }
.column i:last-of-type { background:var(--el-color-primary); }
.column small { margin:5px 0; }
.heading span { font-size:12px; color:var(--el-text-color-secondary); }
.usage { margin: 16px 0; padding: 20px; background: var(--el-bg-color); border: 1px solid var(--el-border-color-light); border-radius: 12px; }
.heading { display:flex; align-items:center; justify-content:space-between; }
.metrics { display:grid; grid-template-columns:repeat(auto-fit,minmax(120px,1fr)); gap:12px; margin:16px 0; }
.metrics div { background:var(--el-fill-color-light); padding:12px; border-radius:8px; font-size:13px; }
b { display:block; font-size:20px; margin-top:6px; }
p { font-size:13px; color:var(--el-text-color-secondary); }
summary { cursor:pointer; margin-top:14px; }
.scroll { overflow:auto; max-height:320px; }
table { width:100%; text-align:right; white-space:nowrap; }
th,td { padding:8px; border-bottom:1px solid var(--el-border-color-light); }
</style>
