<template>
  <el-dialog :model-value="true" title="投递记录" width="min(920px, 94vw)" append-to-body @close="$emit('close')">
    <div class="tools">
      <el-button v-if="selected" :disabled="busy" @click="load(null, 1)">返回记录</el-button>
      <strong v-if="selected">{{ selected.title }}</strong>
      <el-radio-group v-if="selected" v-model="state" :disabled="busy" @change="load(selected, 1)">
        <el-radio-button value="all">全部</el-radio-button>
        <el-radio-button value="unread">未读</el-radio-button>
        <el-radio-button value="read">已读</el-radio-button>
        <el-radio-button v-if="Number(selected.requireAck)" value="pending">未确认</el-radio-button>
      </el-radio-group>
      <el-button :loading="busy" @click="load(selected, page)">刷新</el-button>
    </div>
    <p v-if="error" role="alert">{{ error }}</p>
    <el-table v-else-if="selected" :data="rows.slice(0,20)" max-height="48vh">
      <el-table-column label="收件人" min-width="180">
        <template #default="{ row }">{{ row.nickname || '—' }} · {{ row.username || row.userId }}</template>
      </el-table-column>
      <el-table-column label="阅读时间" min-width="170">
        <template #default="{ row }">{{ row.readTime || '未读' }}</template>
      </el-table-column>
      <el-table-column v-if="Number(selected.requireAck)" label="确认时间" min-width="170">
        <template #default="{ row }">{{ row.ackTime || '未确认' }}</template>
      </el-table-column>
    </el-table>
    <template v-else>
      <p>投递成功表示已写入站内收件箱。历史消息的未读人数按升级时的接收范围计算。</p>
      <el-table :data="rows.slice(0,20)" max-height="48vh">
        <el-table-column label="消息" min-width="200">
          <template #default="{ row }"><strong>{{ row.title }}</strong><br>{{ row.created }}</template>
        </el-table-column>
        <el-table-column label="站内投递" min-width="150">
          <template #default="{ row }">{{ labels[row.deliveryStatus] }}<br>{{ row.delivered }}</template>
        </el-table-column>
        <el-table-column prop="total" label="收件" width="68" />
        <el-table-column prop="readCount" label="已读" width="68" />
        <el-table-column prop="unreadCount" label="未读" width="68" />
        <el-table-column label="已确认" width="84">
          <template #default="{ row }">{{ Number(row.requireAck) ? row.ackCount : '—' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="has('NTFCQ003')" link type="primary" :disabled="busy" @click="load(row, 1)">明细</el-button>
            <el-button v-if="has('NTFCU002') && ['FAILED','EMPTY','PENDING'].includes(row.deliveryStatus)"
              link type="warning" :disabled="busy" @click="retry(row)">重试</el-button>
          </template>
        </el-table-column>
      </el-table>
    </template>
    <template #footer>
      <el-button :disabled="busy || page === 1" @click="load(selected, page-1)">上一页</el-button>
      第 {{ page }} 页
      <el-button :disabled="busy || rows.length <= 20" @click="load(selected, page+1)">下一页</el-button>
    </template>
  </el-dialog>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElButton, ElDialog, ElTable, ElTableColumn, ElRadioGroup, ElRadioButton } from 'element-plus'
import { useTask, confirmAction } from '@/services/ops'
import { usePermission } from '@/utils/usePermission'
import api from '@/api/ops'
defineEmits(['close'])
const has = usePermission()
const { run, busy, error } = useTask()
const labels = { SENT: '投递成功', EMPTY: '无接收人', PENDING: '待投递', FAILED: '投递失败', LEGACY: '历史消息' }
const page = ref(1)
const selected = ref(null)
const state = ref('all')
const rows = ref([])
const load = (row, next) => run(async () => {
  if (row !== selected.value) state.value = 'all'
  selected.value = row
  page.value = next
  rows.value = row ? await api.recipients({ id: row.id, state: state.value, page: next }) : await api.reports({ page: next })
})
async function retry(row) {
  if (!await confirmAction('将按当前有效账号重新投递该消息，是否继续？', '重试投递')) return
  await run(async () => {
    if (!await api.retry({ id: row.id })) throw new Error('状态已变更或待投递不足 5 分钟，请刷新')
    rows.value = await api.reports({ page: page.value })
  })
}
onMounted(() => load(null, 1))
</script>
<style scoped>
.tools { display:flex; align-items:center; gap:12px; margin-bottom:16px; flex-wrap:wrap; }
strong { overflow-wrap:anywhere; }
[role=alert] { color:var(--el-color-danger); }
</style>
