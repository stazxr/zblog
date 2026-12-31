<template>
  <section>
    <div class="tools">
      <el-radio-group v-model="mode" @change="load">
        <el-radio-button value="list">失败明细</el-radio-button>
        <el-radio-button v-perm="'LOGCQ006'" value="groups">异常聚合</el-radio-button>
      </el-radio-group>
      <template v-if="mode === 'groups'">
        <el-select v-model="days" style="width: 120px" @change="load"
          ><el-option v-for="n in [1, 7, 30]" :key="n" :label="'近' + n + '天'" :value="n"
        /></el-select>
        <el-button @click="load">刷新</el-button>
      </template>
    </div>
    <monitor-log-list v-if="mode === 'list'" interface-log mode="errors" :initial-code="code" />
    <div v-else class="muses-list">
      <p>按接口和错误码聚合，最多显示 200 组。已解决的异常再次发生时自动回到待处理。</p>
      <el-alert v-if="error" :title="error" type="error" />
      <el-table v-loading="busy" :data="rows" stripe>
        <el-table-column label="接口" min-width="165"
          ><template #default="{ row }"
            >{{ row.title }}<br /><small>{{ row.code }}</small></template
          ></el-table-column
        >
        <el-table-column prop="errorCode" label="错误码" min-width="115" />
        <el-table-column prop="hits" label="次数" width="82" sortable />
        <el-table-column prop="users" label="账号数" width="80" />
        <el-table-column label="首次 / 最近" width="180"
          ><template #default="{ row }">{{ row.firstTime }}<br />{{ row.lastTime }}</template></el-table-column
        >
        <el-table-column label="状态" width="100"
          ><template #default="{ row }"
            ><el-tag :type="tones[row.state]">{{ row.state }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="owner" label="处理人" width="100" />
        <el-table-column prop="note" label="上次备注" show-overflow-tooltip />
        <el-table-column label="操作" width="165" fixed="right"
          ><template #default="{ row }">
            <el-button link type="primary" @click="showRows(row)">接口明细</el-button>
            <el-button v-perm="'LOGCU002'" link type="primary" @click="editState(row)">处理</el-button>
          </template></el-table-column
        >
      </el-table>
    </div>
    <el-dialog v-model="visible" title="处理异常" width="min(460px,95vw)">
      <el-radio-group v-model="form.state"
        ><el-radio-button v-for="(_, name) in tones" :key="name" :value="name">{{
          name
        }}</el-radio-button></el-radio-group
      >
      <el-input
        v-model="form.note"
        type="textarea"
        :rows="4"
        maxlength="300"
        show-word-limit
        placeholder="处理说明，请勿录入密钥或个人信息"
        style="margin-top: 16px"
      />
      <template #footer
        ><el-button @click="visible = false">取消</el-button
        ><el-button type="primary" :loading="saving" @click="save">保存</el-button></template
      >
    </el-dialog>
  </section>
</template>
<script setup>
import MonitorLogList from '@/components/MonitorLogList.vue'
import logApi from '@/api/log'
defineOptions({ name: 'LogErrors' })
const tones = { 待处理: 'danger', 处理中: 'warning', 已解决: 'success', 已忽略: 'info' }
const mode = ref('list')
const code = ref('')
const days = ref(7)
const busy = ref(false)
const error = ref('')
const rows = ref([])
const visible = ref(false)
const form = ref({})
const saving = ref(false)
let seq = 0
async function load() {
  code.value = ''
  if (mode.value !== 'groups') return
  const id = ++seq
  busy.value = true
  error.value = ''
  try {
    const data = await logApi.logCenter('incidents', { days: days.value })
    if (id === seq) rows.value = data
  } catch (e) {
    if (id === seq) error.value = e.message
  } finally {
    if (id === seq) busy.value = false
  }
}
function showRows(row) {
  code.value = row.code
  mode.value = 'list'
}
function editState(row) {
  form.value = { logId: row.logId, state: row.state, note: row.note || '' }
  visible.value = true
}
async function save() {
  saving.value = true
  try {
    await logApi.handleIncident(form.value)
    visible.value = false
    await load()
  } catch (e) {
    MusesMessage.error(e.message)
  } finally {
    saving.value = false
  }
}
</script>
<style scoped>
.tools {
  display: flex;
  gap: 12px;
  padding: 0 0 16px;
  align-items: center;
  flex-wrap: wrap;
}
p,
small {
  color: var(--el-text-color-secondary);
}
</style>
