<template>
  <section class="operations">
    <div class="op-head"><h1>访问防护</h1><el-button :loading="busy" @click="refresh">重新读取</el-button></div>
    <p v-if="error" role="alert">{{ error }}</p>
    <template v-if="data">
      <p class="op-note">当前节点启动以来 · 黑名单拦截 {{ data.denied }} 次 · 限流 {{ data.throttled }} 次 · 防护降级 {{ data.degraded }} 次</p>
      <h3>IP 防刷策略</h3>
      <p>限制门户和小隅访客接口的合计访问次数。管理端不受影响。停用防刷后黑名单仍然有效。</p>
      <el-form label-position="top" class="controls" :disabled="busy || !has('GUARU001')">
        <el-form-item label="启用防刷"><el-switch v-model="rule.enabled" /></el-form-item>
        <el-form-item label="统计窗口（秒）"><el-input-number v-model="rule.seconds" :min="5" :max="3600" :precision="0" /></el-form-item>
        <el-form-item label="每个 IP 最多请求次数"><el-input-number v-model="rule.requests" :min="1" :max="10000" :precision="0" /></el-form-item>
        <el-form-item v-if="has('GUARU001')"><el-button type="primary" :disabled="!dirty || !rule.seconds || !rule.requests" @click="save">保存策略</el-button></el-form-item>
      </el-form>
      <el-divider />
      <div class="op-head"><h3>访问黑名单 · {{ data.items.length }}</h3>
        <el-button v-if="has('GUARA001')" type="primary" :disabled="busy" @click="show">添加 IP</el-button>
      </div>
      <p>仅支持单个 IPv4 或 IPv6 地址。相同地址会更新规则，约 5 秒后生效。请先确认反向代理传递的客户端地址正确。</p>
      <el-input v-model="query" placeholder="筛选地址或原因" clearable style="max-width:320px;margin-bottom:12px" />
      <el-table :data="filtered.slice((page-1)*20,page*20)" empty-text="没有匹配的封禁记录">
        <el-table-column prop="ip" label="IP 地址" min-width="180" />
        <el-table-column prop="reason" label="原因" min-width="180" />
        <el-table-column prop="created" label="添加时间" width="175" />
        <el-table-column label="解封时间" width="175"><template #default="{row}">{{ row.expires || '永久' }}</template></el-table-column>
        <el-table-column v-if="has('GUARD001')" label="操作" width="90"><template #default="{row}">
          <el-button link type="danger" :disabled="busy" @click="remove(row.ip)">解封</el-button>
        </template></el-table-column>
      </el-table>
      <el-pagination v-model:current-page="page" :page-size="20" :total="filtered.length" layout="total, prev, pager, next" />
    </template>
    <el-dialog v-model="editing" title="添加访问限制" width="min(460px,92vw)" append-to-body>
      <el-form label-position="top">
        <el-form-item label="IP 地址"><el-input v-model.trim="draft.ip" maxlength="45" placeholder="IPv4 或 IPv6" /></el-form-item>
        <el-form-item label="封禁时长（分钟，0 为永久）"><el-input-number v-model="draft.minutes" :min="0" :max="525600" :precision="0" /></el-form-item>
        <el-form-item label="封禁原因"><el-input v-model="draft.reason" maxlength="160" type="textarea" show-word-limit /></el-form-item>
      </el-form>
      <template #footer><el-button @click="editing=false">取消</el-button>
        <el-button type="danger" :disabled="!draft.ip || !draft.reason?.trim() || draft.minutes == null" :loading="busy" @click="block">确认限制</el-button>
      </template>
    </el-dialog>
  </section>
</template>
<script setup>
import { computed, ref, onMounted, watch } from 'vue'
import { ElButton, ElForm, ElFormItem, ElSwitch, ElInputNumber, ElInput, ElTable, ElTableColumn, ElPagination, ElDialog, ElDivider } from 'element-plus'
import { usePermission } from '@/utils/usePermission'
import { usePageChanges } from '@/router/pageChanges'
import { MusesMessage } from '@/plugins/muses/message'
import { useTask, confirmAction } from '@/services/ops'
import api from '@/api/ops'
defineOptions({ name: 'OpsAccess' })
const has = usePermission()
const { run, busy, error } = useTask()
const data = ref()
const rule = ref({})
const editing = ref(false)
const draft = ref({})
const query = ref('')
const page = ref(1)
const dirty = computed(() => !!data.value && JSON.stringify(rule.value) !== JSON.stringify(data.value.rule))
const filtered = computed(() => (data.value?.items || []).filter(row => row.ip.includes(query.value) || row.reason.includes(query.value)))
watch(query, () => { page.value = 1 })
usePageChanges(() => dirty.value || editing.value)
async function read(keep = false) {
  const next = await api.access()
  if (keep) next.rule = data.value.rule
  else rule.value = { ...next.rule }
  data.value = next
  page.value = 1
}
const refresh = () => run(async () => {
  if (!dirty.value || await confirmAction('放弃尚未保存的防刷设置？','重新读取')) await read()
})
const save = () => run(async () => {
  await api.rule(rule.value)
  await read()
  MusesMessage.success('防刷策略已保存，约 5 秒后生效')
})
function show() {
  draft.value = { ip:'', minutes:60, reason:'' }
  editing.value = true
}
const block = () => run(async () => {
  await api.block(draft.value)
  editing.value = false
  query.value = ''
  await read(dirty.value)
})
const remove = ip => run(async () => {
  if (!await confirmAction('确认解除 ' + ip + ' 的访问限制？','解除限制')) return
  await api.unblock({ ip })
  await read(dirty.value)
})
onMounted(refresh)
</script>
<style scoped>
.controls { display:flex; align-items:flex-end; gap:16px; flex-wrap:wrap; }
h3 { margin:12px 0; font-size:16px; }
</style>
