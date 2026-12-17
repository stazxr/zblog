<script setup>
import { Download as btnDownload, Delete as btnDelete } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import { reactive, ref, onMounted } from 'vue'
import { ElInput, ElButton, ElTable, ElTableColumn } from 'element-plus'
import { MusesMessage } from '@/plugins/muses/message'
import api from '@/api/monitor'
import { usePermission } from '@/utils/usePermission'
import { ElDatePicker, ElSelect, ElOption, ElDrawer } from 'element-plus'
const props = defineProps({ interfaceLog: Boolean, loginLog: Boolean })
const loginTypes = ref([])
const loginNames = { LT00: '访客', LT01: '密码', LT02: 'QQ互信', LT99: '未知' }
const loginColumns = {
  username: '登录用户',
  loginTime: '登录时间',
  loginIp: '登录 IP',
  loginAddress: '登录地址',
  loginPlatform: '登录平台',
  loginType: '登录方式',
  loginBrowser: '浏览器',
  loginBrowserVersion: '浏览器版本'
}
const dates = props.loginLog
  ? { loginStartTime: '开始时间', loginEndTime: '结束时间' }
  : { eventStartTime: '开始时间', eventEndTime: '结束时间' }
const resultField = props.loginLog ? 'loginResult' : 'execResult'
const title = props.loginLog ? '登录日志' : props.interfaceLog ? '接口日志' : '操作日志'
const resource = props.loginLog ? 'UserLoginLog' : props.interfaceLog ? 'InterfaceLog' : 'OperationLog'
const permissions = props.loginLog
  ? { export: 'LOGLE001' }
  : props.interfaceLog
    ? { detail: 'LOGIQ002', remove: 'LOGID001', export: 'LOGIE001' }
    : { detail: 'LOGOQ002', remove: 'LOGOD001', export: 'LOGOE001' }

const fields = props.loginLog
  ? { username: '登录用户' }
  : { traceId: '流水号', description: '操作描述', interfaceCode: '接口编码', username: '操作用户' }
const filters = reactive({})
const can = usePermission()
const columns = {
  description: '操作描述',
  interfaceCode: '接口编码',
  operateUser: '操作用户',
  address: '请求来源',
  platform: '操作系统'
}
const details = {
  id: '日志序号',
  traceId: '流水号',
  requestIp: '请求 IP',
  requestMethod: '请求方法',
  requestUri: '请求接口',
  requestParam: '请求参数',
  execMessage: '描述信息'
}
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
    const text = await api.queryLogException(resource, { logId })
    if (sequence === detailSequence) stack.value = text || '无异常堆栈'
  } catch (cause) {
    if (sequence === detailSequence) stack.value = cause.message
  }
}

async function runAction(kind) {
  if (action.value) return
  const deleting = kind === 'delete'
  const scope = { ...query }
  const filtered = Object.values(scope).some((value) => value != null && value !== '')
  const verb = deleting ? '删除' : '导出'
  action.value = kind
  try {
    const confirmAction = verb === '删除' ? MusesMessage.confirmDelete : MusesMessage.confirm
    await confirmAction('确认' + verb + (filtered ? '已查询条件匹配的' : '全部') + title + '？', verb + title)
    if (deleting) {
      await api.deleteLogs(resource, scope)
      page.value = 1
      await load()
      MusesMessage.success('日志已删除')
    } else {
      const file = await api.exportLogs(resource, scope)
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
    const data = await api.pageLogs(resource, { ...query, page: page.value, pageSize: size.value })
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
  Object.keys(filters).forEach((key) => delete filters[key])
  search()
}
onMounted(load)
async function loadOptions(target, dictKey) {
  try {
    target.value = await api.getOptions(dictKey)
  } catch (cause) {
    MusesMessage.error(cause.message || '筛选字典加载失败')
  }
}

onMounted(() => {
  loadOptions(resultOptions, 'LOG_EXEC_RESULT_CONFIG')
  if (props.loginLog) loadOptions(loginTypes, 'LOGIN_TYPE_CONFIG')
})

const tools = useTableTools(
  props.loginLog ? 'login-log' : props.interfaceLog ? 'interface-log' : 'operation-log',
  props.loginLog
    ? { ...loginColumns, 登录结果: '登录结果', 备注: '备注' }
    : {
        ...columns,
        浏览器: '浏览器',
        请求结果: '请求结果',
        错误码: '错误码',
        请求耗时: '请求耗时',
        请求时间: '请求时间'
      }
)
</script>
<template>
  <section class="muses-list monitor-list">
    <muses-search-form :item-width="160" @submit.prevent="search">
      <muses-search-form-item v-for="(label, key) in fields" :key="key">
        <el-input v-model="filters[key]" :aria-label="label" :placeholder="label" clearable />
      </muses-search-form-item>
      <muses-search-form-item v-if="!loginLog"
        ><el-input v-model="filters.costTime" type="number" placeholder="请求耗时（ms）"
      /></muses-search-form-item>
      <muses-search-form-item
        ><el-select
          v-model="filters[resultField]"
          :placeholder="loginLog ? '登录结果' : '操作结果'"
          clearable
          @change="search"
        >
          <el-option
            v-for="item in resultOptions"
            :key="item.value"
            :label="item.name"
            :value="item.value"
          /> </el-select
      ></muses-search-form-item>
      <template v-if="loginLog">
        <muses-search-form-item>
          <el-select v-model="filters.loginType" placeholder="登录方式" clearable @change="search">
            <el-option v-for="item in loginTypes" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </muses-search-form-item>
        <muses-search-form-item
          ><el-input v-model="filters.loginAddress" placeholder="登录地址" clearable
        /></muses-search-form-item>
        <muses-search-form-item
          ><el-input v-model="filters.loginIp" placeholder="登录 IP" clearable
        /></muses-search-form-item>
      </template>
      <muses-search-form-item v-for="(label, key) in dates" :key="key">
        <el-date-picker
          v-model="filters[key]"
          type="datetime"
          :placeholder="label"
          value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="new Date(2000, 0, 1, ...(key.endsWith('EndTime') ? [23, 59, 59] : [0, 0, 0]))"
        />
      </muses-search-form-item>
      <muses-search-form-item btn
        ><el-button native-type="submit" type="primary">查询</el-button
        ><el-button @click="reset">重置</el-button></muses-search-form-item
      >
    </muses-search-form>
    <div class="toolbar">
      <el-button
        v-if="can(permissions.export)"
        type="primary"
        :disabled="!!action || loading || !!error"
        @click="runAction('export')"
        :icon="btnDownload"
        >导出</el-button
      >
      <el-button
        v-if="permissions.remove && can(permissions.remove)"
        :disabled="!!action || loading || !!error"
        @click="runAction('delete')"
        type="danger"
        plain
        :icon="btnDelete"
        >删除</el-button
      >
      <muses-table-toolbar :tools="tools" @refresh="load" />
    </div>
    <p v-if="error" role="alert">{{ error }} <el-button @click="load">重试</el-button></p>
    <p v-if="loading" role="status">正在加载…</p>
    <el-table :size="tools.size || undefined" :data="rows" row-key="id">
      <template v-if="loginLog">
        <el-table-column
          v-for="(label, key) in tools.visible(loginColumns)"
          :key="key"
          :label="label"
          :prop="key"
          :min-width="key === 'loginTime' ? 165 : 110"
          align="center"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            {{
              key === 'loginType'
                ? loginTypes.find((item) => item.value === row.loginType)?.name ||
                  loginNames[row.loginType] ||
                  row.loginType
                : row[key]
            }}
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('登录结果')" label="登录结果" align="center" width="96">
          <template #default="{ row }">
            <span class="badge" :class="row.isSuccess ? 'ok' : 'slow'">{{ row.isSuccess ? '成功' : '失败' }}</span>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('备注')" prop="remark" label="备注" min-width="160" show-overflow-tooltip />
      </template>
      <template v-else>
        <el-table-column type="expand"
          ><template #default="{ row }">
            <dl>
              <template v-if="interfaceLog"
                ><dt>日志类型</dt>
                <dd>{{ { 1: '接口日志', 2: '操作日志' }[row.logType] || '—' }}</dd></template
              ><template v-for="(label, key) in details" :key="key"
                ><dt>{{ label }}</dt>
                <dd>{{ row[key] ?? '—' }}</dd></template
              >
            </dl>
          </template></el-table-column
        >
        <el-table-column
          v-for="(label, key) in tools.visible(columns)"
          :key="key"
          :prop="key"
          :label="label"
          :min-width="key === 'description' ? 186 : 94"
          :align="key === 'description' ? 'left' : 'center'"
          show-overflow-tooltip
        />
        <el-table-column v-if="tools.show('浏览器')" label="浏览器" min-width="146" align="center" show-overflow-tooltip
          ><template #default="{ row }">{{ row.browser }} {{ row.browserVersion }}</template></el-table-column
        >
        <el-table-column v-if="tools.show('请求结果')" label="请求结果" align="center" width="96"
          ><template #default="{ row }">
            <el-button v-if="!row.execResult && can(permissions.detail)" type="danger" link @click="showDetail(row.id)"
              >失败详情</el-button
            >
            <span v-else class="badge" :class="row.execResult ? 'ok' : 'slow'">{{
              row.execResult ? '成功' : '失败'
            }}</span>
          </template></el-table-column
        >
        <el-table-column
          v-if="tools.show('错误码')"
          label="错误码"
          prop="errorCode"
          align="center"
          min-width="96"
          show-overflow-tooltip
        />
        <el-table-column v-if="tools.show('请求耗时')" label="请求耗时" width="100" align="center"
          ><template #default="{ row }">
            <span
              v-if="row.costTime != null"
              class="badge"
              :class="{ slow: row.costTime > 1000, medium: row.costTime > 100 && row.costTime <= 1000 }"
              >{{ row.costTime }}ms</span
            >
            <span v-else>—</span>
          </template></el-table-column
        >
        <el-table-column v-if="tools.show('请求时间')" label="请求时间" prop="eventTime" width="170" align="center" />
      </template>
      <template #empty><muses-empty v-if="!loading && !error" :description="'暂无' + title" /></template>
    </el-table>
    <el-drawer v-model="drawer" title="异常堆栈" size="min(760px, 96vw)">
      <pre>{{ stack }}</pre>
    </el-drawer>
    <muses-pagination
      v-model:current-page="page"
      v-model:page-size="size"
      :total="total"
      :page-sizes="[10, 20, 30, 50]"
      layout="total, prev, pager, next, sizes"
      @change="load"
    />
  </section>
</template>
<style scoped>
.toolbar {
  display: flex;
  gap: 6px;
  margin: 6px 0 12px;
}
.toolbar .el-button {
  margin: 0;
}
.toolbar .el-button--danger {
  order: -1;
}
:deep(.el-table) {
  font-size: 12px;
  --el-table-header-bg-color: #f8fafc;
  --el-table-header-text-color: #68798d;
  --el-table-text-color: #3e526a;
}
:deep(.el-table .cell) {
  padding: 0 8px;
  line-height: 23px;
}
:deep(.el-form-item) {
  margin-bottom: 12px;
}
:deep(.el-form-item__content .el-date-editor) {
  width: 100%;
}
.badge {
  display: inline-block;
  padding: 0 8px;
  border-radius: 4px;
  background: #ecf5ff;
  color: #247bd3;
  border: 1px solid #d3e8ff;
  line-height: 21px;
}
.ok {
  background: #eef9ed;
  color: #388845;
  border-color: #d1edcf;
}
.medium {
  background: #fff6e6;
  color: #af6810;
  border-color: #ffe3b5;
}
.slow {
  background: #fff0ef;
  color: #d34545;
  border-color: #ffd8d6;
}
:deep(.el-pagination) {
  padding-top: 16px;
  overflow-x: auto;
}
dl {
  display: grid;
  grid-template-columns: 7em 1fr;
  gap: 8px;
  margin: 16px;
}
dd,
pre {
  margin: 0;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}
</style>
