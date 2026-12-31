<template>
  <section v-loading="busy">
    <header>
      <h2>日志管理</h2>
      <el-button @click="refresh">重新读取</el-button>
    </header>
    <el-alert v-if="error" type="error" :title="error" :closable="false" />
    <template v-if="data.settings">
      <p>
        本节点待写入 {{ data.writer.pending }} 条 · 写入失败 {{ data.writer.failed }} 条 · 队列拒绝
        {{ data.writer.rejected }} 条 · 同步降级 {{ data.writer.fallback }} 条 · 直接丢弃 {{ data.writer.dropped }} 条
      </p>
      <el-tabs v-model="tab">
        <el-tab-pane label="日志采集" name="capture" />
        <el-tab-pane label="保留与维护" name="maintenance" />
        <el-tab-pane v-if="has('LOGCQ014')" name="nodes" label="运行状态" />
        <el-tab-pane v-if="has('LOGCQ015')" name="history" label="历史日志" />
        <el-tab-pane v-if="has('LOGCQ009')" name="retryStatus" label="写入补偿" />
        <el-tab-pane v-if="has('LOGCQ010')" name="archives" label="归档文件" />
      </el-tabs>
      <log-inspect v-if="['nodes', 'history'].includes(tab)" ref="panel" :key="tab" :tab="tab" />
      <log-operations v-else-if="!['capture', 'maintenance'].includes(tab)" ref="panel" :key="tab" :tab="tab" />
      <template v-else>
        <el-alert
          type="info"
          :closable="false"
          :title="
            tab === 'capture'
              ? '配置约 15 秒同步。采样只影响普通成功接口，已开启的操作、异常和慢请求均保留。'
              : '每日 03:15 执行。交叉分类按最长保留期处理，每张表每天最多迁移 10 万条至历史表。文件过期不会删除历史表记录。'
          "
        />
        <el-form label-position="top">
          <el-form-item v-for="[key, label, , min, max] in options" :key="key" :label="label">
            <el-switch v-if="max === 1" v-model="form[key]" :active-value="1" :inactive-value="0" />
            <el-input-number v-else v-model="form[key]" :min="min" :max="max" :precision="0" />
          </el-form-item>
        </el-form>
        <el-button v-perm="'LOGCU001'" type="primary" @click="save">保存日志策略</el-button>
        <template v-if="tab === 'maintenance'">
          <h3>按已保存策略预估到期记录</h3>
          <p>接口及操作日志 {{ data.expiredLogs }} 条 · 登录日志 {{ data.expiredLogin }} 条</p>
          <el-button
            v-perm="'LOGCD001'"
            type="danger"
            plain
            :disabled="busy || dirty || !form.version || !(Number(data.expiredLogs) + Number(data.expiredLogin))"
            @click="cleanup"
            >清理一批到期日志</el-button
          >
          <p>
            {{
              dirty || !form.version
                ? '请先保存策略并核对预估数量。'
                : '每张表一次最多迁移 1000 条。手动执行不改变自动清理开关。'
            }}
          </p>
          <el-table :data="data.partitions" max-height="340">
            <el-table-column prop="part" label="日志分区" />
            <el-table-column prop="estimate" label="估算行数" />
          </el-table>
        </template>
      </template>
    </template>
  </section>
</template>
<script setup>
import { useRoute } from 'vue-router'
import logApi from '@/api/log'
import LogInspect from '../LogInspect.vue'
import LogOperations from './LogOperations.vue'
import { usePermission } from '@/utils/usePermission'
const has = usePermission()
const panel = ref()
function refresh() {
  if (panel.value) return panel.value.load()
  return load()
}
defineOptions({ name: 'LogSettings' })
const fields = [
  ['interfaces', '记录接口日志', 1, 0, 1],
  ['operations', '记录操作日志', 1, 0, 1],
  ['params', '记录请求参数', 1, 0, 1],
  ['results', '记录响应内容', 0, 0, 1],
  ['stack', '记录异常堆栈', 1, 0, 1],
  ['sample', '普通成功请求采样率（%）', 100, 0, 100],
  ['slow', '慢接口阈值（毫秒）', 1000, 1, 600000],
  ['paramLimit', '参数字符上限', 4096, 100, 16383],
  ['resultLimit', '响应字符上限', 8192, 100, 16383],
  ['stackLimit', '堆栈字符上限', 16000, 100, 16383],
  ['sqlEnabled', '记录 SQL 性能', 1, 0, 1],
  ['sqlSlow', '慢 SQL 阈值（毫秒）', 500, 1, 600000],
  ['normalDays', '普通接口保留天数', 30, 1, 3650],
  ['errorDays', '异常保留天数', 90, 1, 3650],
  ['slowDays', '慢接口保留天数', 90, 1, 3650],
  ['loginDays', '登录记录保留天数', 180, 1, 3650],
  ['auditDays', '操作审计保留天数', 365, 1, 3650],
  ['partition', '自动维护月分区', 0, 0, 1],
  ['fileDays', '归档文件保留天数（0 永久）', 0, 0, 3650],
  ['retryMiB', '补偿容量上限（MB）', 512, 1, 8192],
  ['reserveMiB', '最低剩余空间（MB）', 256, 1, 65536],
  ['metricDays', '监控及告警保留天数', 90, 30, 3650],
  ['archive', '额外保存压缩文件并校验', 0, 0, 1],
  ['clean', '自动清理到期日志', 0, 0, 1]
]
const data = ref({})
const form = ref({})
const tab = ref('capture')
const requestedTab = useRoute().query.tab
if (requestedTab === 'nodes' && has('LOGCQ014')) tab.value = 'nodes'
if (requestedTab === 'archives' && has('LOGCQ010')) tab.value = 'archives'
const busy = ref(false)
const error = ref('')
const options = computed(() => (tab.value === 'capture' ? fields.slice(0, 12) : fields.slice(12)))
const dirty = computed(() => fields.some(([key]) => form.value[key] !== data.value.settings?.[key]))
async function cleanup() {
  if (busy.value || dirty.value || !form.value.version) return
  const version = form.value.version
  busy.value = true
  try {
    await MusesMessage.confirmDelete(
      (form.value.archive ? '将保存文件并迁移到历史表，到期请求约 ' : '将移入历史表且不生成文件，到期请求约 ') +
        Math.min(1000, data.value.expiredLogs) +
        ' 条、登录日志约 ' +
        Math.min(1000, data.value.expiredLogin) +
        ' 条。确认执行？',
      '清理到期日志'
    )
    const result = await logApi.cleanupLogs(version)
    await load()
    MusesMessage.success('实际清理 ' + result.removed + ' 条')
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') error.value = e.message || '清理失败'
  } finally {
    busy.value = false
  }
}
async function load() {
  busy.value = true
  error.value = ''
  try {
    data.value = await logApi.logCenter('settings')
    form.value = { ...data.value.settings }
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
async function save() {
  if (
    fields.some(
      ([key, , , min, max]) => !Number.isInteger(form.value[key]) || form.value[key] < min || form.value[key] > max
    )
  )
    return MusesMessage.warning('请检查配置范围')
  if (
    form.value.clean &&
    !(await MusesMessage.confirmDelete(
      '将按当前表单定期迁移到期日志至历史表。已保存策略的预估数量可能与新策略不同，确认继续？',
      '启用自动清理'
    ).then(
      () => true,
      () => false
    ))
  )
    return
  busy.value = true
  try {
    await logApi.saveLogs(form.value)
    MusesMessage.success('已保存')
    await load()
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
onMounted(load)
</script>
<style scoped>
h2 {
  margin: 0;
}
.el-alert {
  margin-bottom: 16px;
}
section {
  padding: 20px;
  width: 100%;
  box-sizing: border-box;
  margin: auto;
}
header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.el-form {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 10px;
  padding: 24px 0;
}
p {
  color: var(--el-text-color-secondary);
}
</style>
