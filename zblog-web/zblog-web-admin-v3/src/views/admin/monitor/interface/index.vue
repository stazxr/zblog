<template>
  <section ref="container" class="muses-list monitor-list">
    <muses-search-form :item-width="140" @submit.prevent="search">
      <muses-search-form-item v-for="(label, key) in fields" :key="key">
        <el-input v-model="filters[key]" :placeholder="label" clearable />
      </muses-search-form-item>
      <muses-search-form-item v-for="[key, label] in selects" :key="key">
        <el-select v-model="filters[key]" :placeholder="label" clearable>
          <el-option v-for="item in options[key]" :key="item.value" :value="item.value" :label="item.name" />
        </el-select>
      </muses-search-form-item>
      <muses-search-form-item btn btn-open-name="" btn-close-name="">
        <el-button native-type="submit" type="primary">查询</el-button>
        <el-button
          @click="
            filters = {};
            search()
          "
          >重置</el-button
        >
      </muses-search-form-item>
    </muses-search-form>
    <div class="toolbar">
      <el-button
        v-if="can('INTEE001')"
        type="primary"
        :loading="exporting"
        :disabled="busy || !!error"
        @click="download"
        :icon="btnDownload"
        >导出</el-button
      >
      <muses-table-toolbar :tools="tools" @refresh="load" />
    </div>
    <p v-if="error" role="alert">{{ error }} <el-button @click="load">重试</el-button></p>
    <el-table
      :size="tools.size || undefined"
      :data="rows"
      row-key="interfaceCode"
      highlight-current-row
      :aria-busy="busy"
    >
      <el-table-column type="expand" :fixed="freeze">
        <template #default="{ row }"
          ><code>{{ row.interfaceMethod }} {{ row.interfaceUri }}</code></template
        >
      </el-table-column>
      <el-table-column
        v-if="tools.show('接口名称')"
        prop="interfaceName"
        :fixed="freeze"
        label="接口名称"
        min-width="180"
        show-overflow-tooltip
      />
      <el-table-column
        v-if="tools.show('接口编码')"
        prop="interfaceCode"
        :fixed="freeze"
        label="接口编码"
        width="110"
        align="center"
      />
      <el-table-column v-if="tools.show('接口级别')" label="接口级别" width="104" align="center">
        <template #default="{ row }">
          <el-tag v-if="levels[row.interfaceLevel]" :type="levels[row.interfaceLevel][1]">{{
            levels[row.interfaceLevel][0]
          }}</el-tag>
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column v-if="tools.show('接口状态')" label="接口状态" width="94" align="center">
        <template #default="{ row }">
          <el-tag v-if="statuses[row.interfaceStatus]" :type="statuses[row.interfaceStatus][1]">{{
            statuses[row.interfaceStatus][0]
          }}</el-tag>
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column v-for="(metrics, group) in tools.visible(groups)" :key="group" :label="group" align="center">
        <el-table-column
          v-for="(label, key) in metrics"
          :key="key"
          :label="label"
          :prop="key"
          min-width="94"
          align="center"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <span :class="{ alert: highlight(key, row[key]) }"
              >{{ row[key] ?? '—' }}{{ key === 'callSuccessRate' && row[key] != null ? '%' : '' }}</span
            >
          </template>
        </el-table-column>
      </el-table-column>
      <template #empty><muses-empty :description="busy ? '正在加载…' : error || '暂无接口'" /></template>
    </el-table>
    <muses-pagination
      v-model:current-page="page"
      v-model:page-size="size"
      :total="total"
      :page-sizes="[10, 20, 30, 50]"
      layout="total, prev, pager, next, sizes"
      @size-change="page = 1"
      @change="load"
    />
  </section>
</template>
<script setup>
import { Download as btnDownload } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElInput, ElSelect, ElOption, ElTable, ElTableColumn, ElButton, ElTag } from 'element-plus'
import monitorApi from '@/api/monitor'
const { getOptions, getInterfaces, exportInterfaces } = monitorApi
import { MusesMessage } from '@/plugins/muses/message'
import { usePermission } from '@/utils/usePermission'
defineOptions({ name: 'InterfaceMonitor' })

const container = ref()
const freeze = ref(false)
const observer = new ResizeObserver(([entry]) => {
  if (entry.contentRect.width) freeze.value = entry.contentRect.width >= 680
})
onMounted(() => observer.observe(container.value))
onBeforeUnmount(() => observer.disconnect())

const can = usePermission()
const fields = { interfaceName: '接口名称', interfaceCode: '接口编码', interfaceUri: '请求地址' }
const selects = [
  ['interfaceMethod', '请求方式', 'REQUEST_METHOD_CONFIG'],
  ['interfaceLevel', '接口级别', 'INTERFACE_LEVEL_CONFIG'],
  ['interfaceStatus', '接口状态', 'INTERFACE_STATUS_CONFIG']
]
const levels = {
  1: ['公开访问', 'warning'],
  2: ['登录访问', 'primary'],
  4: ['授权访问', 'success'],
  8: ['禁止访问', 'danger']
}
const statuses = { 0: ['禁用', 'danger'], 1: ['启用', 'success'], 2: ['默认', 'info'] }
const groups = {
  调用统计: {
    dailyCallCount: '今日调用',
    totalCallCount: '累计调用',
    totalFailureCount: '失败次数',
    callSuccessRate: '成功率'
  },
  响应时间: { avgResponseTime: '平均 (ms)', maxResponseTime: '最大 (ms)' },
  QPS: { historyMaxQps: '历史峰值', todayMaxQps: '今日峰值', todayAvgQps: '今日平均' }
}
const options = reactive({})
const filters = ref({})
const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const busy = ref(false)
const exporting = ref(false)
const error = ref('')
let applied = {}
let sequence = 0

function highlight(key, value) {
  if (value == null) return false
  return (
    (key === 'totalFailureCount' && value > 0) ||
    (key === 'callSuccessRate' && value < 99.9999) ||
    (key === 'avgResponseTime' && value > 100)
  )
}
async function load() {
  const current = ++sequence
  busy.value = true
  error.value = ''
  try {
    const data = await getInterfaces({ ...applied, page: page.value, pageSize: size.value })
    if (current !== sequence) return
    rows.value = data.records
    total.value = Number(data.total)
  } catch (cause) {
    if (current !== sequence) return
    rows.value = []
    total.value = 0
    error.value = cause.message
  } finally {
    if (current === sequence) busy.value = false
  }
}
function search() {
  applied = { ...filters.value }
  page.value = 1
  load()
}
async function download() {
  const params = { ...applied }
  exporting.value = true
  try {
    await MusesMessage.confirm('确认导出当前查询条件下的接口列表？', '导出接口列表')
    const file = await exportInterfaces(params)
    const link = document.createElement('a')
    link.href = URL.createObjectURL(file)
    link.download = '接口列表.xlsx'
    link.click()
    setTimeout(() => URL.revokeObjectURL(link.href), 1000)
    MusesMessage.success('已开始下载接口列表')
  } catch (cause) {
    if (cause !== 'cancel' && cause !== 'close') MusesMessage.error(cause.message || '导出失败')
  } finally {
    exporting.value = false
  }
}
onMounted(() => {
  load()
  for (const [key, label, dict] of selects) {
    getOptions(dict)
      .then((items) => {
        options[key] = items
      })
      .catch(() => MusesMessage.error(label + '加载失败'))
  }
})

const tools = useTableTools('interface-metrics', [
  ...['接口名称', '接口编码', '接口级别', '接口状态'],
  ...Object.keys(groups)
])
</script>
<style scoped>
.alert {
  color: #cc3939;
}
code {
  display: block;
  padding: 8px 20px;
  overflow-wrap: anywhere;
}
.el-table {
  margin: 12px 0;
  font-size: 12px;
  --el-table-header-bg-color: #f8fafc;
}
.el-pagination {
  overflow: auto;
}
</style>
