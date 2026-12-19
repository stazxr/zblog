<template>
  <section class="operations">
    <div class="op-head"><h1>数据库备份</h1>
      <div>
        <el-button :loading="busy" @click="load">刷新</el-button>
        <el-button v-if="has('BKUPA001')" type="primary" :disabled="!data?.ready || busy || data.running" @click="start">
          {{ data?.running ? '正在备份' : '立即备份' }}
        </el-button>
      </div>
    </div>
    <p v-if="error" role="alert">{{ error }}</p>
    <template v-if="data">
      <el-alert v-if="!data.ready" type="warning" :closable="false" title="备份服务未就绪"
        description="请在后端配置 ZBLOG_BACKUP_DIR、ZBLOG_MYSQLDUMP 和 ZBLOG_MYSQL_CNF，并检查目录和文件权限。" />
      <p class="op-note">定时任务 {{ data.cron === '-' ? '未开启' : data.cron }} · 最近 50 次任务 · SQL 压缩文件仅保留在服务器，校验通过不代表已验证恢复。</p>
      <el-table :data="data.items" empty-text="还没有备份记录">
        <el-table-column prop="created" label="开始时间" width="175" />
        <el-table-column label="状态" width="95">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' ? 'success' : row.status === 'FAILED' ? 'danger' : 'warning'">
              {{ labels[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="文件与校验值" min-width="240">
          <template #default="{ row }"><div class="digest">{{ row.filename }}<br><small>{{ row.sha256 }}</small></div></template>
        </el-table-column>
        <el-table-column label="大小" width="112">
          <template #default="{ row }">{{ row.bytes ? (row.bytes / 1024 / 1024).toFixed(2) + ' MiB' : '—' }}</template>
        </el-table-column>
        <el-table-column prop="detail" label="执行结果" min-width="150" />
        <el-table-column prop="ended" label="结束时间" width="175" />
        <el-table-column v-if="has('BKUPQ002')" label="操作" width="82">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="busy || row.status !== 'SUCCESS'" @click="verify(row)">校验</el-button>
          </template>
        </el-table-column>
      </el-table>
    </template>
  </section>
</template>
<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElButton, ElTable, ElTableColumn, ElAlert, ElTag } from 'element-plus'
import { MusesMessage } from '@/plugins/muses/message'
import { usePermission } from '@/utils/usePermission'
import { useTask, confirmAction } from '@/services/ops'
import api from '@/api/ops'
defineOptions({ name: 'OpsBackup' })
const has = usePermission()
const labels = { RUNNING:'执行中', FAILED:'失败', SUCCESS:'成功' }
const { busy, error, run } = useTask()
const data = ref()
let timer
let left = false
async function read() {
  clearTimeout(timer)
  data.value = await api.backups()
  if (!left && data.value.running) timer = setTimeout(load, 4000)
}
const load = () => run(read)
const start = () => run(async () => {
  if (!await confirmAction('将导出当前业务库的结构和数据，可能占用磁盘及数据库资源。确认开始？', '执行备份')) return
  const started = await api.backup()
  if (started) MusesMessage.success('备份任务已提交')
  else MusesMessage.warning('已有备份正在执行')
  await read()
})
const verify = row => run(async () => {
  if (await api.verify({ id: row.id })) MusesMessage.success('文件大小和 SHA-256 校验通过')
  else MusesMessage.error('文件缺失或校验未通过')
})
onMounted(load)
onBeforeUnmount(() => { left = true; clearTimeout(timer) })
</script>
<style scoped>
.digest { overflow-wrap:anywhere; line-height:1.6; }
.digest small { color:var(--el-text-color-secondary); }
</style>
