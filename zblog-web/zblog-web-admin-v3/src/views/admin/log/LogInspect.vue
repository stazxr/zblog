<template>
  <section v-loading="busy" class="inspect">
    <el-alert v-if="error" :title="error" type="error" :closable="false" />
    <el-form inline @submit.prevent="search">
      <el-form-item><el-input v-model.trim="keyword" :placeholder="hint" clearable :maxlength="100" /></el-form-item>
      <el-form-item v-if="!['nodes', 'trace'].includes(tab)"
        ><el-date-picker
          v-model="dates"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
      /></el-form-item>
      <el-form-item v-if="tab === 'history'"
        ><el-select v-model="source" placeholder="全部来源" clearable style="width: 170px"
          ><el-option label="登录日志" value="user_login_log" /><el-option label="接口与操作" value="log" /></el-select
      ></el-form-item>
      <el-form-item v-if="tab === 'sql'"
        ><el-radio-group v-model="source" @change="search"
          ><el-radio-button value="">最新</el-radio-button
          ><el-radio-button value="cost">耗时排行</el-radio-button></el-radio-group
        ></el-form-item
      >
      <el-form-item
        ><el-button type="primary" native-type="submit">查询</el-button
        ><el-button @click="reset">重置</el-button></el-form-item
      >
    </el-form>
    <template v-if="tab === 'trace'">
      <el-empty
        v-if="!rows.length"
        :description="searched ? '没有在线记录，请检查采样策略或归档历史' : '输入响应头 X-Trace-Id 中的流水号'"
      />
      <el-timeline v-else
        ><el-timeline-item
          v-for="(row, i) in rows"
          :key="i"
          type="primary"
          :timestamp="stamp(row.stamp)"
          placement="top"
        >
          <strong>{{ row.title }}</strong>
          <p v-if="row.detail">{{ row.detail }}</p>
        </el-timeline-item></el-timeline
      >
    </template>
    <template v-else>
      <div v-if="tab === 'nodes' && trend.length" class="trends">
        <div v-for="[key, label] in charts" :key="key" class="chart">
          <span>{{ label }} · 近 24 小时</span>
          <strong>{{ trend.reduce((sum, item) => sum + Number(item[key]), 0).toLocaleString() }}</strong>
          <div class="bars">
            <el-tooltip v-for="item in trend" :key="item.period" :content="item.period + ' · ' + item[key] + ' 条'">
              <div
                class="bar"
                :style="{
                  height:
                    Math.max(2, (Number(item[key]) * 100) / Math.max(1, ...trend.map((point) => Number(point[key])))) +
                    '%',
                  background: key === 'written' ? 'var(--el-color-primary)' : 'var(--el-color-warning)'
                }"
              ></div>
            </el-tooltip>
          </div>
          <small>{{ trend[0].period }} — {{ trend[trend.length - 1].period }} · 仅展示有采样的时段</small>
        </div>
      </div>
      <el-table :data="rows" border stripe max-height="580">
        <el-table-column prop="time" :label="tab === 'nodes' ? '最后心跳' : '发生时间'" width="182" />
        <template v-if="tab === 'nodes'">
          <el-table-column prop="node" label="节点" min-width="130" />
          <el-table-column label="状态" width="92"
            ><template #default="{ row }"
              ><el-tag :type="row.ageSeconds > 150 ? 'danger' : 'success'">{{
                row.ageSeconds > 150 ? '超时' : '在线'
              }}</el-tag></template
            ></el-table-column
          >
          <el-table-column v-for="(label, key) in metrics" :key="key" :label="label" min-width="132"
            ><template #default="{ row }">{{ row.stats[key] ?? '—' }}</template></el-table-column
          >
        </template>
        <template v-if="tab === 'events'">
          <el-table-column prop="title" label="事件" width="116" /><el-table-column
            prop="detail"
            label="详情"
            min-width="260"
          />
          <el-table-column prop="station" label="站内通知" width="110" /><el-table-column
            prop="mail"
            label="邮件提交"
            width="110"
          />
        </template>
        <template v-if="tab === 'history'">
          <el-table-column label="来源" width="130"
            ><template #default="{ row }">{{
              row.origin === 'log' ? '接口与操作' : '登录日志'
            }}</template></el-table-column
          >
          <el-table-column prop="originalId" label="原始编号" min-width="200" />
          <el-table-column prop="traceId" label="流水号" min-width="180" show-overflow-tooltip />
          <el-table-column label="操作" width="90"
            ><template #default="{ row }"
              ><el-button type="primary" link @click="preview(row)">详情</el-button></template
            ></el-table-column
          >
        </template>
        <template v-if="tab === 'sql'">
          <el-table-column prop="mapperId" label="Mapper 方法" min-width="300" show-overflow-tooltip />
          <el-table-column prop="costMs" label="耗时 (ms)" width="124" />
          <el-table-column label="结果" width="88"
            ><template #default="{ row }">{{ Number(row.success) ? '成功' : '失败' }}</template></el-table-column
          >
          <el-table-column prop="template" label="语句结构" min-width="210" show-overflow-tooltip />
          <el-table-column label="操作" width="136"
            ><template #default="{ row }">
              <el-button type="primary" link @click="preview(row)">详情</el-button>
              <el-button
                v-perm="'LOGCQ012'"
                type="primary"
                link
                @click="$router.push({ path: '/logs/trace', query: { trace: row.traceId } })"
                >链路</el-button
              >
            </template></el-table-column
          >
        </template>
      </el-table>
      <el-pagination
        v-model:current-page="page"
        :page-size="20"
        layout="total, prev, pager, next"
        :total="total"
        @current-change="load"
      />
    </template>
    <el-drawer v-model="visible" title="记录详情" size="min(720px,94vw)" destroy-on-close>
      <pre>{{ content }}</pre>
    </el-drawer>
  </section>
</template>
<script setup>
import logApi from '@/api/log'
import { useRoute } from 'vue-router'
const props = defineProps({ tab: { type: String, required: true } })
const route = useRoute()
const hint = {
  sql: 'Mapper 方法',
  history: '流水号',
  nodes: '节点名称',
  events: '规则、接口或事件',
  trace: '请求流水号'
}[props.tab]
const metrics = {
  pending: '队列积压',
  written: '成功写入',
  successRate: '写入成功率 %',
  avgMs: '均摊写入 ms',
  retry: '待补偿',
  dropped: '累计丢弃',
  telemetryLost: '监控丢弃',
  freeMiB: '可用 MB',
  archiveMiB: '归档 MB',
  retryMiB: '补偿 MB'
}
const busy = ref(false)
const error = ref('')
const rows = ref([])
const trend = ref([])
const charts = [
  ['written', '写入成功'],
  ['failures', '初次失败'],
  ['dropped', '丢弃']
]
const dates = ref([])
const source = ref('')
const keyword = ref('')
const page = ref(1)
const total = ref(0)
const searched = ref(false)
const visible = ref(false)
const content = ref('')
let seq = 0
function stamp(value) {
  const d = new Date(Number(value))
  return d.toLocaleString() + '.' + String(d.getMilliseconds()).padStart(3, '0')
}
function preview(row) {
  content.value = JSON.stringify(row.content ? JSON.parse(row.content) : row, null, 2)
  visible.value = true
}
async function load() {
  const id = ++seq
  error.value = ''
  if (props.tab === 'trace' && !keyword.value) {
    rows.value = []
    searched.value = false
    busy.value = false
    return
  }
  busy.value = true
  try {
    const result = await logApi.logCenter(props.tab, {
      page: page.value,
      source: source.value,
      [props.tab === 'trace' ? 'trace' : 'keyword']: keyword.value,
      start: dates.value?.[0],
      end: dates.value?.[1]
    })
    if (id !== seq) return
    trend.value = result.trend || []
    rows.value = result.rows.map((row) => {
      if (props.tab !== 'nodes') return row
      const stats = JSON.parse(row.metrics)
      stats.archiveMiB = (stats.archiveBytes / 1048576).toFixed(1)
      stats.retryMiB = (stats.retryBytes / 1048576).toFixed(1)
      return { ...row, stats }
    })
    total.value = Number(result.total)
    searched.value = true
  } catch (e) {
    if (id === seq) {
      rows.value = []
      trend.value = []
      total.value = 0
      error.value = e.message || '查询失败'
    }
  } finally {
    if (id === seq) busy.value = false
  }
}
function search() {
  page.value = 1
  load()
}
function reset() {
  keyword.value = ''
  dates.value = []
  source.value = ''
  search()
}
if (props.tab === 'trace') {
  watch(
    () => route.fullPath,
    () => {
      if (route.path === '/logs/trace') {
        keyword.value = String(route.query.trace || '')
        search()
      }
    },
    { immediate: true }
  )
} else onMounted(load)
defineExpose({ load })
</script>
<style scoped>
.el-alert {
  margin-bottom: 16px;
}
.el-form {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}
.el-form .el-form-item {
  margin: 0;
  max-width: 100%;
}
:deep(.el-radio-group) {
  flex-wrap: nowrap;
}

.inspect {
  padding-top: 12px;
}
.el-pagination {
  margin-top: 16px;
}
.el-form-item {
  margin-right: 12px;
}
.el-input {
  width: 260px;
}
.el-timeline {
  margin: 16px 12px;
}
pre,
p {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  line-height: 1.8;
  color: var(--el-text-color-regular);
}
.trends {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(235px, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}
.chart {
  border: 1px solid var(--el-border-color-light);
  padding: 16px;
  border-radius: 10px;
}
.chart strong {
  display: block;
  font-size: 24px;
  margin: 8px 0;
}
.chart small {
  color: var(--el-text-color-secondary);
}
.bars {
  display: flex;
  gap: 4px;
  align-items: flex-end;
  height: 72px;
  margin: 12px 0;
}
.bar {
  max-width: 32px;
  flex: 1;
  border-radius: 3px 3px 0 0;
}
</style>
