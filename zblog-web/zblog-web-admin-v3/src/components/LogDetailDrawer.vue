<template>
  <el-drawer v-model="visible" title="日志详情" size="min(760px, 96vw)">
    <h2>
      {{ row.description }}
      <el-tag :type="row.execResult ? 'success' : 'danger'">{{ row.execResult ? '成功' : '失败' }}</el-tag>
    </h2>
    <p>{{ row.requestMethod }} {{ row.requestUri }} · {{ row.costTime }} ms</p>
    <el-descriptions :column="2" border>
      <el-descriptions-item label="日志类型">{{
        { 1: '接口日志', 2: '操作日志' }[row.logType] || '—'
      }}</el-descriptions-item>
      <el-descriptions-item label="请求耗时">{{ row.costTime }} ms</el-descriptions-item>
      <el-descriptions-item v-for="(label, key) in fields" :key="key" :label="label">{{
        row[key] ?? '—'
      }}</el-descriptions-item>
      <el-descriptions-item label="流水号" :span="2"
        >{{ row.traceId || '—' }}
        <el-button v-if="row.traceId" link type="primary" @click="copy(row.traceId)">复制</el-button>
        <el-button v-if="row.traceId" link type="primary" @click="$emit('trace', row.traceId)"
          >当前列表关联查询</el-button
        >
        <el-button
          v-if="row.traceId"
          v-perm="'LOGCQ012'"
          link
          type="primary"
          @click="$router.push({ path: '/logs/trace', query: { trace: row.traceId } })"
          >查看请求链路</el-button
        >
      </el-descriptions-item>
    </el-descriptions>
    <el-tabs v-model="tab"><el-tab-pane v-for="(label, key) in tabs" :key="key" :name="key" :label="label" /></el-tabs>
    <div v-loading="loading">
      <el-alert v-if="error" :title="error" type="error" :closable="false" />
      <template v-else-if="text">
        <el-button plain size="small" @click="pretty = !pretty">{{ pretty ? '原文' : '格式化' }}</el-button>
        <el-button plain size="small" @click="copy(text)">复制</el-button>
        <pre>{{ text }}</pre>
      </template>
      <el-empty v-else-if="!loading" description="未记录该项内容" />
    </div>
  </el-drawer>
</template>
<script setup>
import logApi from '@/api/log'
const visible = defineModel({ type: Boolean })
const props = defineProps({ row: Object, resource: String })
defineEmits(['trace'])
const fields = {
  id: '日志序号',
  execMessage: '描述信息',
  interfaceCode: '接口编码',
  operateUser: '操作用户',
  eventTime: '请求时间',
  errorCode: '错误码',
  requestIp: '请求 IP',
  address: '归属地',
  browser: '浏览器',
  platform: '操作系统'
}
const tabs = { requestParam: '请求参数', requestResult: '返回结果', message: '执行信息', stack: '异常堆栈' }
const tab = ref('requestParam')
const data = ref({})
const pretty = ref(true)
const error = ref('')
const loading = ref(false)
const text = computed(() => {
  const value = data.value[tab.value] || ''
  if (!pretty.value) return value
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
})
watch(visible, async (open, old, onCleanup) => {
  if (!open) return
  let active = true
  onCleanup(() => {
    active = false
  })
  data.value = {}
  error.value = ''
  loading.value = true
  tab.value = props.row.execResult ? 'requestParam' : 'stack'
  try {
    const result = await logApi.queryLogException(props.resource, { logId: props.row.id })
    if (active) data.value = result || {}
  } catch (e) {
    if (active) error.value = e.message
  } finally {
    if (active) loading.value = false
  }
})
async function copy(value) {
  try {
    await navigator.clipboard.writeText(String(value))
    MusesMessage.success('已复制')
  } catch {
    MusesMessage.warning('请手动复制')
  }
}
</script>
<style scoped>
h2 {
  margin-top: 0;
}
p,
pre {
  overflow-wrap: anywhere;
}
pre {
  white-space: pre-wrap;
  background: var(--el-fill-color-light);
  padding: 18px;
  line-height: 1.7;
  border-radius: 8px;
}
</style>
