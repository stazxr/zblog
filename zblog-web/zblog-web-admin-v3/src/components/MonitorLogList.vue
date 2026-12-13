<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElInput, ElButton, ElTable, ElTableColumn } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/table/style/css'
import { MusesMessage } from '@/plugins/muses/message'
import { request } from '@/utils/request'
import { usePermission } from '@/utils/usePermission'
import { ElDatePicker, ElSelect, ElOption, ElDrawer } from 'element-plus'
import 'element-plus/es/components/date-picker/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/drawer/style/css'
const props = defineProps({ interfaceLog: Boolean, loginLog: Boolean })
const loginTypes = ref([])
const loginNames = { LT00: '访客', LT01: '密码', LT02: 'QQ互信', LT99: '未知' }
const loginColumns = {
  username: '登录用户', loginTime: '登录时间', loginIp: '登录 IP', loginAddress: '登录地址',
  loginPlatform: '登录平台', loginType: '登录方式', loginBrowser: '浏览器', loginBrowserVersion: '浏览器版本'
}
const dates = props.loginLog
  ? { loginStartTime: '开始时间', loginEndTime: '结束时间' }
  : { eventStartTime: '开始时间', eventEndTime: '结束时间' }
const resultField = props.loginLog ? 'loginResult' : 'execResult'
const title = props.loginLog ? '登录日志' : props.interfaceLog ? '接口日志' : '操作日志'
const resource = props.loginLog ? 'UserLoginLog' : props.interfaceLog ? 'InterfaceLog' : 'OperationLog'
const permissions = props.loginLog ? { export: 'LOGLE001' } : props.interfaceLog
  ? { detail: 'LOGIQ002', remove: 'LOGID001', export: 'LOGIE001' }
  : { detail: 'LOGOQ002', remove: 'LOGOD001', export: 'LOGOE001' }

const fields = props.loginLog ? { username: '登录用户' } : { traceId: '流水号', description: '操作描述', interfaceCode: '接口编码', username: '操作用户' }
const filters = reactive({})
const can = usePermission()
const columns = { description: '操作描述', interfaceCode: '接口编码', operateUser: '操作用户', address: '请求来源', platform: '操作系统' }
const details = { id: '日志序号', traceId: '流水号', requestIp: '请求 IP', requestMethod: '请求方法', requestUri: '请求接口', requestParam: '请求参数', execMessage: '描述信息' }
const resultOptions = ref([])
const drawer = ref(false)
const stack = ref('')
const action = ref('')
let detailSequence = 0
async function showDetail(logId) {
  const sequence = ++detailSequence
  drawer.value = true
  stack.value = '正在加载…'
  try {
    const text = await request({ url: 'logs/query' + resource + 'ExpDetail', params: { logId } })
    if (sequence === detailSequence) stack.value = text || '无异常堆栈'
  } catch (cause) {
    if (sequence === detailSequence) stack.value = cause.message
  }
}

async function runAction(kind) {
  if (action.value) return
  const deleting = kind === 'delete'
  const scope = { ...query }
  const filtered = Object.values(scope).some(value => value != null && value !== '')
  const verb = deleting ? '删除' : '导出'
  action.value = kind
  try {
    await MusesMessage.confirm('确认' + verb + (filtered ? '已查询条件匹配的' : '全部') + title + '？', verb + title)
    if (deleting) {
      await request({ method: 'post', url: 'logs/delete' + resource, data: scope })
      page.value = 1
      await load()
      MusesMessage.success('日志已删除')
    } else {
      const file = await request({ url: 'logs/export' + resource, params: scope, responseType: 'blob' })
      const link = document.createElement('a')
      link.href = URL.createObjectURL(file)
      link.download = title + '列表.xlsx'
      link.click()
      MusesMessage.success('已开始下载' + title)
      setTimeout(() => URL.revokeObjectURL(link.href), 1000)
    }
  } catch (cause) {
    if (cause !== 'cancel' && cause !== 'close') MusesMessage.error(cause.message || '操作失败')
  } finally {
    action.value = ''
  }
}
const page = ref(1)
const size = ref(10)
const total = ref(0)
const rows = ref([])
const loading = ref(false)
const error = ref('')
let query = {}
let sequence = 0
async function load() {
  const current = ++sequence
  loading.value = true
  error.value = ''
  try {
    const data = await request({ url: 'logs/page' + resource + 'List', params: { ...query, page: page.value, pageSize: size.value } })
    if (current === sequence) {
      rows.value = data.records
      total.value = Number(data.total)
    }
  } catch (cause) {
    if (current === sequence) {
      rows.value = []
      total.value = 0
      error.value = cause.message
    }
  } finally {
    if (current === sequence) loading.value = false
  }
}
function search() {
  query = { ...filters }
  page.value = 1
  load()
}
function reset() {
  Object.keys(filters).forEach(key => delete filters[key])
  search()
}
onMounted(load)
async function loadOptions(target, dictKey) {
  try {
    target.value = await request({ url: 'dict/queryConfListByDictKey', params: { dictKey } })
  } catch (cause) {
    MusesMessage.error(cause.message || '筛选字典加载失败')
  }
}

onMounted(() => {
  loadOptions(resultOptions, 'LOG_EXEC_RESULT_CONFIG')
  if (props.loginLog) loadOptions(loginTypes, 'LOGIN_TYPE_CONFIG')
})
</script>
<template>
  <section>

    <MusesSearchForm :item-width="160" @submit.prevent="search">
      <MusesSearchFormItem v-for="(label,key) in fields" :key="key">
        <ElInput v-model="filters[key]" :aria-label="label" :placeholder="label" clearable />
      </MusesSearchFormItem>
      <MusesSearchFormItem v-if="!loginLog"><ElInput v-model="filters.costTime" type="number" placeholder="请求耗时（ms）" /></MusesSearchFormItem>
      <MusesSearchFormItem><ElSelect v-model="filters[resultField]" :placeholder="loginLog ? '登录结果' : '操作结果'" clearable @change="search">
        <ElOption v-for="item in resultOptions" :key="item.value" :label="item.name" :value="item.value" />
      </ElSelect></MusesSearchFormItem>
      <template v-if="loginLog">
        <MusesSearchFormItem>
          <ElSelect v-model="filters.loginType" placeholder="登录方式" clearable @change="search">
            <ElOption v-for="item in loginTypes" :key="item.value" :label="item.name" :value="item.value" />
          </ElSelect>
        </MusesSearchFormItem>
        <MusesSearchFormItem><ElInput v-model="filters.loginAddress" placeholder="登录地址" clearable /></MusesSearchFormItem>
        <MusesSearchFormItem><ElInput v-model="filters.loginIp" placeholder="登录 IP" clearable /></MusesSearchFormItem>
      </template>
      <MusesSearchFormItem v-for="(label,key) in dates" :key="key">
        <ElDatePicker v-model="filters[key]" type="datetime" :placeholder="label" value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="new Date(2000,0,1,...(key.endsWith('EndTime') ? [23,59,59] : [0,0,0]))" />
      </MusesSearchFormItem>
      <MusesSearchFormItem btn><ElButton type="success" native-type="submit">查询</ElButton><ElButton type="warning" @click="reset">重置</ElButton></MusesSearchFormItem>
    </MusesSearchForm>
    <div class="toolbar">
      <ElButton v-if="can(permissions.export)" type="primary" :disabled="!!action || loading || !!error" @click="runAction('export')">导出</ElButton>
      <ElButton v-if="permissions.remove && can(permissions.remove)" type="danger" :disabled="!!action || loading || !!error" @click="runAction('delete')">删除</ElButton>
    </div>
    <p v-if="error" role="alert">{{ error }} <ElButton @click="load">重试</ElButton></p>
    <p v-if="loading" role="status">正在加载…</p>
    <ElTable border :data="rows" row-key="id">
      <template v-if="loginLog">
        <ElTableColumn v-for="(label,key) in loginColumns" :key="key" :label="label" :prop="key"
          :min-width="key === 'loginTime' ? 165 : 110" align="center" show-overflow-tooltip>
          <template #default="{row}">
            {{ key === 'loginType' ? (loginTypes.find(item => item.value === row.loginType)?.name || loginNames[row.loginType] || row.loginType) : row[key] }}
          </template>
        </ElTableColumn>
        <ElTableColumn label="登录结果" align="center" width="96">
          <template #default="{row}">
            <span class="badge" :class="row.isSuccess ? 'ok' : 'slow'">{{ row.isSuccess ? '成功' : '失败' }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="remark" label="备注" min-width="160" show-overflow-tooltip />
      </template>
      <template v-else>
      <ElTableColumn type="expand"><template #default="{row}">
        <dl><template v-if="interfaceLog"><dt>日志类型</dt><dd>{{ ({1:'接口日志',2:'操作日志'})[row.logType] || '—' }}</dd></template><template v-for="(label,key) in details" :key="key"><dt>{{ label }}</dt><dd>{{ row[key] ?? '—' }}</dd></template></dl>
      </template></ElTableColumn>
      <ElTableColumn v-for="(label,key) in columns" :key="key" :prop="key" :label="label" :min-width="key === 'description' ? 186 : 94" :align="key === 'description' ? 'left' : 'center'" show-overflow-tooltip />
      <ElTableColumn label="浏览器" min-width="146" align="center" show-overflow-tooltip><template #default="{row}">{{ row.browser }} {{ row.browserVersion }}</template></ElTableColumn>
      <ElTableColumn label="请求结果" align="center" width="96"><template #default="{row}">
        <ElButton v-if="!row.execResult && can(permissions.detail)" type="danger" link @click="showDetail(row.id)">失败详情</ElButton>
        <span v-else class="badge" :class="row.execResult ? 'ok' : 'slow'">{{ row.execResult ? '成功' : '失败' }}</span>
      </template></ElTableColumn>
      <ElTableColumn label="错误码" prop="errorCode" align="center" min-width="96" show-overflow-tooltip />
      <ElTableColumn label="请求耗时" width="100" align="center"><template #default="{row}">
        <span v-if="row.costTime != null" class="badge" :class="{ slow: row.costTime > 1000, medium: row.costTime > 100 && row.costTime <= 1000 }">{{ row.costTime }}ms</span>
        <span v-else>—</span>
      </template></ElTableColumn>
      <ElTableColumn label="请求时间" prop="eventTime" width="170" align="center" />
      </template>
      <template #empty><MusesEmpty v-if="!loading && !error" :description="'暂无' + title" /></template>
    </ElTable>
    <ElDrawer v-model="drawer" title="异常堆栈" size="min(760px, 96vw)"><pre>{{ stack }}</pre></ElDrawer>
    <MusesPagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,30,50]" layout="total, prev, pager, next, sizes" @change="load" />
  </section>
</template>
<style scoped>
.toolbar { display:flex; gap:6px; margin:6px 0 12px }
.toolbar .el-button { margin:0 }
.toolbar .el-button--danger { order:-1 }
:deep(.el-table) { font-size:12px; --el-table-header-bg-color:#f8fafc; --el-table-header-text-color:#68798d; --el-table-text-color:#3e526a }
:deep(.el-table .el-table__cell) { padding:8px 0 }
:deep(.el-table .cell) { padding:0 8px; line-height:23px }
:deep(.el-form-item) { margin-bottom:12px }
:deep(.el-form-item__content .el-date-editor) { width:100% }
.badge { display:inline-block; padding:0 8px; border-radius:4px; background:#ecf5ff; color:#247bd3; border:1px solid #d3e8ff; line-height:21px }
.ok { background:#eef9ed; color:#388845; border-color:#d1edcf }
.medium { background:#fff6e6; color:#af6810; border-color:#ffe3b5 }
.slow { background:#fff0ef; color:#d34545; border-color:#ffd8d6 }
:deep(.el-pagination) { padding-top:16px; overflow-x:auto }
dl { display:grid; grid-template-columns:7em 1fr; gap:8px; margin:16px }
dd, pre { margin:0; white-space:pre-wrap; overflow-wrap:anywhere }
</style>
