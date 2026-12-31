<template>
  <div v-loading="busy" class="operations">
    <el-alert v-if="error && (!data || tab !== 'alerts')" :title="error" type="error" :closable="false" />
    <template v-if="data">
      <template v-if="tab === 'alerts'">
        <p>
          每分钟检查一次，统计最近已结束的完整分钟。相同错误码合并统计接口和操作日志中的失败记录，达到阈值即告警。扩展规则填
          0 可关闭。队列、磁盘及丢弃量使用最近一次节点快照。
        </p>
        <el-form label-position="top" :disabled="!has('LOGCU003')">
          <el-form-item label="启用异常告警"><el-switch v-model="data.enabled" /></el-form-item>
          <el-form-item label="发送恢复通知"><el-switch v-model="data.recovery" /></el-form-item>
          <el-form-item label="统计窗口（分钟）"
            ><el-input-number v-model="data.minutes" :min="1" :max="60" :precision="0"
          /></el-form-item>
          <el-form-item label="单个接口失败次数"
            ><el-input-number v-model="data.threshold" :min="1" :max="100000" :precision="0"
          /></el-form-item>
          <el-form-item label="重复提醒间隔（分钟）"
            ><el-input-number v-model="data.cooldown" :min="1" :max="1440" :precision="0"
          /></el-form-item>
          <el-form-item label="站内收件用户 ID"
            ><el-input v-model="data.userId" placeholder="开启后必填" maxlength="19"
          /></el-form-item>
          <el-form-item label="同时发送到邮箱"
            ><el-input v-model="data.email" placeholder="选填，使用邮件中心配置"
          /></el-form-item>
          <el-form-item v-for="[key, label] in rules" :key="key" :label="label"
            ><el-input-number v-model="data[key]" :min="0" :max="1000000" :precision="0"
          /></el-form-item>
        </el-form>
        <el-alert v-if="error" :title="error" type="error" show-icon :closable="false" style="margin-bottom: 12px" />
        <el-button :loading="busy" v-perm="'LOGCU003'" type="primary" @click="save">保存告警策略</el-button>
      </template>
      <template v-else-if="tab === 'retryStatus'">
        <p>当前节点每分钟最多重试 50 条。自动重试 3 次仍失败的日志保留在本机，修复写入问题后可手动重试。</p>
        <el-descriptions border :column="2">
          <el-descriptions-item label="等待自动重试">{{ data.pending }}</el-descriptions-item>
          <el-descriptions-item label="等待人工重试">{{ data.manual }}</el-descriptions-item>
          <el-descriptions-item label="本次启动后已补偿">{{ data.recovered }}</el-descriptions-item>
          <el-descriptions-item label="本次启动后文件异常">{{ data.errors }}</el-descriptions-item>
          <el-descriptions-item label="当前节点">{{ data.node }}</el-descriptions-item>
          <el-descriptions-item label="补偿占用"
            >{{ (data.bytes / 1048576).toFixed(2) }} MB</el-descriptions-item
          ></el-descriptions
        >
        <el-table v-if="data.details?.length" :data="data.details" border style="margin-bottom: 16px">
          <el-table-column prop="code" label="接口" />
          <el-table-column prop="trace" label="流水号" show-overflow-tooltip />
          <el-table-column prop="reason" label="失败类型" show-overflow-tooltip />
          <el-table-column prop="attempts" label="自动重试次数" />
          <el-table-column label="最后尝试" min-width="164"
            ><template #default="{ row }">{{ new Date(Number(row.time)).toLocaleString() }}</template></el-table-column
          >
          <el-table-column label="操作"
            ><template #default="{ row }">
              <el-button v-perm="'LOGCU004'" link type="primary" @click="handle(row.id, false)">重试</el-button>
              <el-button v-perm="'LOGCD003'" link type="danger" @click="handle(row.id, true)">隔离</el-button>
            </template></el-table-column
          >
        </el-table>
        <el-button v-perm="'LOGCU004'" type="primary" :disabled="!data.manual" @click="retry"
          >重试一批（最多 50 条）</el-button
        >
      </template>
      <template v-else>
        <p>
          本节点文件与已同步的远端副本 · 恢复仅补齐历史表中缺失的记录，默认处理整个文件。未登记的旧文件只可下载核对。
        </p>
        <el-date-picker
          v-model="range"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="恢复开始日期"
          end-placeholder="恢复结束日期"
          style="margin-bottom: 16px"
        />
        <el-table :data="data" max-height="540" empty-text="暂无归档文件">
          <el-table-column label="生成时间" width="200"
            ><template #default="{ row }">{{ new Date(Number(row.time)).toLocaleString() }}</template></el-table-column
          >
          <el-table-column label="来源" width="130"
            ><template #default="{ row }">{{
              row.name.startsWith('user') ? '登录日志' : '接口与操作'
            }}</template></el-table-column
          >
          <el-table-column prop="name" label="文件名" min-width="220" show-overflow-tooltip />
          <el-table-column label="条数" width="84"
            ><template #default="{ row }">{{ row.name.split('-')[2] }}</template></el-table-column
          >
          <el-table-column label="大小" width="120"
            ><template #default="{ row }">{{
              row.remote === 'REMOTE' ? '—' : (row.size / 1024).toFixed(1) + ' KB'
            }}</template></el-table-column
          >
          <el-table-column prop="node" label="节点" show-overflow-tooltip />
          <el-table-column label="备份" width="100"
            ><template #default="{ row }">{{
              { REMOTE: '仅远端', LOCAL: '本地', SYNCED: '已同步', FAILED: '同步失败', UNKNOWN: '未登记' }[row.remote]
            }}</template></el-table-column
          >
          <el-table-column label="操作" width="268"
            ><template #default="{ row }">
              <el-button
                v-if="row.remote !== 'REMOTE'"
                v-perm="'LOGCQ016'"
                link
                type="primary"
                :disabled="row.remote === 'UNKNOWN'"
                @click="verify(row)"
                >校验</el-button
              >
              <el-button
                v-perm="'LOGCU005'"
                link
                type="primary"
                :disabled="row.remote === 'UNKNOWN'"
                @click="restore(row)"
                >恢复</el-button
              >
              <template v-if="row.remote !== 'REMOTE'"
                ><el-button v-perm="'LOGCQ011'" link type="primary" @click="previewFile(row.name)">预览</el-button>
                <el-button v-perm="'LOGCQ011'" link type="primary" @click="download(row.name)">下载</el-button>
                <el-button v-perm="'LOGCD002'" link type="danger" @click="remove(row.name)">删除</el-button></template
              >
            </template></el-table-column
          >
        </el-table>
      </template>
    </template>
    <el-drawer v-model="showPreview" destroy-on-close title="文件预览 · 前 10 条" size="min(740px,95vw)">
      <pre style="white-space: pre-wrap; overflow-wrap: anywhere">{{ previewText }}</pre>
    </el-drawer>
  </div>
</template>
<script setup>
import logApi from '@/api/log'
import { usePermission } from '@/utils/usePermission'
const rules = [
  ['errorCodeThreshold', '同一错误码失败次数'],
  ['slowThreshold', '慢接口次数'],
  ['loginThreshold', '单 IP 登录失败次数'],
  ['queueThreshold', '队列积压条数'],
  ['dropThreshold', '日志丢弃增量'],
  ['diskThreshold', '剩余磁盘低于（MB）'],
  ['archiveThreshold', '归档失败次数']
]
const range = ref([])
const props = defineProps({ tab: { type: String, required: true } })
const has = usePermission()
const busy = ref(false)
const data = ref()
const error = ref('')
async function run(action) {
  if (busy.value) return
  busy.value = true
  error.value = ''
  try {
    await action()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') error.value = e?.message || '操作失败，请重新读取'
  } finally {
    busy.value = false
  }
}
function load() {
  return run(async () => {
    data.value = await logApi.logCenter(props.tab)
  })
}
function save() {
  return run(async () => {
    data.value = await logApi.logAction('saveAlerts', data.value)
    MusesMessage.success('告警策略已保存')
  })
}
function retry() {
  return run(async () => {
    data.value = await logApi.logAction('retry', { node: data.value.node })
    MusesMessage.success('本批重试结束，剩余待人工处理 ' + data.value.manual + ' 条')
  })
}
function handle(name, ignore) {
  return run(async () => {
    if (ignore) await MusesMessage.confirmDelete('隔离后停止重试，文件保留在本节点。确认继续？', '隔离失败日志')
    data.value = await logApi.logAction(ignore ? 'ignoreRetry' : 'retry', { name, node: data.value.node })
    if (data.value.details.some((item) => item.id === name)) MusesMessage.warning('处理未成功，请检查失败类型')
    else MusesMessage.success('本次处理结束')
  })
}
function verify(row) {
  return run(async () => {
    await logApi.logCenter('verify', { name: row.name })
    MusesMessage.success('文件摘要与登记记录一致')
  })
}
function restore(row) {
  return run(async () => {
    await MusesMessage.confirm('将 ' + row.name + ' 中符合日期范围的日志恢复到历史表，已存在的记录会跳过。', '恢复日志')
    const result = await logApi.logAction('restore', {
      name: row.name,
      node: row.node,
      remote: row.remote === 'REMOTE',
      start: range.value?.[0],
      end: range.value?.[1]
    })
    MusesMessage.success('已恢复 ' + result.restored + ' 条，跳过重复 ' + result.skipped + ' 条')
  })
}
function remove(name) {
  return run(async () => {
    await MusesMessage.confirmDelete(
      '仅删除本机文件，保留历史表及远程副本。文件名 ' + name + '，确认已另行备份？',
      '删除日志归档'
    )
    await logApi.logAction('removeArchive', { name })
    data.value = await logApi.logCenter('archives')
    MusesMessage.success('归档文件已删除')
  })
}
const showPreview = ref(false)
const previewText = ref('')
function previewFile(name) {
  return run(async () => {
    if (!window.DecompressionStream) throw new Error('当前浏览器不支持在线解压，请下载后查看')
    const blob = await logApi.downloadArchive(name)
    const reader = blob
      .stream()
      .pipeThrough(new DecompressionStream('gzip'))
      .pipeThrough(new TextDecoderStream())
      .getReader()
    let text = ''
    try {
      while (text.split('\n').length <= 10) {
        const { done, value } = await reader.read()
        if (done) break
        text += value
        if (text.length > 4000000) throw new Error('预览内容过大，请下载查看')
      }
      previewText.value = text
        .split('\n')
        .filter(Boolean)
        .slice(0, 10)
        .map((line) => JSON.stringify(JSON.parse(line), null, 2))
        .join('\n\n')
      showPreview.value = true
    } finally {
      await reader.cancel()
    }
  })
}
function download(name) {
  return run(async () => {
    const file = await logApi.downloadArchive(name)
    if (!(file instanceof Blob) || file.type.includes('json')) throw new Error('归档下载失败，请检查文件及权限')
    const link = document.createElement('a')
    link.href = URL.createObjectURL(file)
    link.download = name
    link.click()
    setTimeout(() => URL.revokeObjectURL(link.href), 30000)
  })
}
defineExpose({ load })
onMounted(load)
</script>
<style scoped>
.operations {
  min-height: 140px;
}
p {
  color: var(--el-text-color-secondary);
  line-height: 1.7;
  margin: 12px 0 20px;
}
.el-form {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 8px 20px;
}
.el-descriptions {
  margin-bottom: 20px;
}
</style>
