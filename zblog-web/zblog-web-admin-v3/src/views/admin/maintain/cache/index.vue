<template>
  <div class="cache-page">
    <header>
      <h2>缓存管理</h2>
      <span v-if="updated">
        {{ updated }} 更新
      </span>
      <el-button :loading="loading" @click="refresh">
        刷新
      </el-button>
    </header>
    <el-tabs v-model="tab">
      <el-tab-pane label="运行概览" name="overview" />
      <el-tab-pane label="缓存数据" name="data" />
    </el-tabs>
    <el-alert v-if="error && tab === 'overview'" :title="error" type="error" :closable="false" />
    <cache-overview v-if="tab === 'overview'" :data="overview" @select="selectCategory" />
    <el-alert
      v-if="tab === 'data' && stats.truncated"
      title="仅显示扫描样本，建议精确匹配完整键名"
      type="warning"
      :closable="false"
    />
    <muses-list
      v-if="opened"
      v-show="tab === 'data'"
      ref="list"
      :initial-filters="initialFilters"
      :tools="tools"
      :query="query"
      @sort="sort"
    >
      <template #filters="{ filters }">
        <muses-search-form-item>
          <el-select v-model="filters.prefix" placeholder="全部缓存分类" clearable filterable>
            <el-option
              v-for="(name, prefix) in stats.categories || overview.categories"
              :key="prefix"
              :label="name"
              :value="prefix"
            />
          </el-select>
        </muses-search-form-item>
        <muses-search-form-item>
          <el-select v-model="filters.match" placeholder="包含">
            <el-option label="包含" value="contains" />
            <el-option label="前缀" value="prefix" />
            <el-option label="精确匹配" value="exact" />
          </el-select>
        </muses-search-form-item>
        <muses-search-form-item>
          <el-input v-model="filters.key" placeholder="缓存键" maxlength="256" clearable />
        </muses-search-form-item>
      </template>
      <template #actions="{ row }">
        <el-button v-perm="'CACHQ002'" :disabled="!row || busy" type="primary" @click="show(row)">查看详情</el-button>
        <el-button
          v-perm="'CACHD001'"
          :disabled="!row?.removable || busy || expired(row)"
          type="danger"
          plain
          @click="remove(row)"
          >删除缓存</el-button
        >
        <span v-if="row?.reason && !row.removable" class="hint" role="status">
          <el-icon aria-hidden="true"><info-filled /></el-icon>
          {{ row.reason }}
        </span>
      </template>
      <el-table-column v-if="tools.show('key')" v-bind="tools.column('key')" min-width="260" show-overflow-tooltip>
        <template #default="{ row }">
          <el-button link type="primary" @click.stop="copy(row.key)">复制</el-button> {{ row.key }}
        </template>
      </el-table-column>
      <el-table-column v-if="tools.show('type')" v-bind="tools.column('type')" min-width="130" />
      <el-table-column v-if="tools.show('ttl')" v-bind="tools.column('ttl')" min-width="160" sortable="custom">
        <template #default="{ row }">
          <span :class="{ warn: row.ttl !== -1 && remaining(row) <= 60000 }">
            {{ duration(row) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column v-if="tools.show('status')" v-bind="tools.column('status')" min-width="116">
        <template #default="{ row }">
          <el-tag :type="state(row)[1]">
            {{ state(row)[0] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="tools.show('policy')" v-bind="tools.column('policy')" min-width="120">
        <template #default="{ row }">
          <el-tag :type="row.removable ? 'info' : 'warning'">
            {{ row.removable ? '允许删除' : '受保护' }}
          </el-tag>
        </template>
      </el-table-column>
    </muses-list>

    <el-drawer v-model="visible" title="缓存详情" size="min(560px,95vw)" @closed="clearDetail">
      <section v-if="selected">
        <h3>基础信息</h3>
        <dl>
          <dt>缓存 KEY</dt>
          <dd>{{ selected.key }} <el-button link type="primary" @click="copy(selected.key)">复制</el-button></dd>
          <dt>缓存引擎</dt>
          <dd>{{ stats.engine }}</dd>
          <dt>缓存分类</dt>
          <dd>{{ selected.type }}</dd>
          <dt>数据类型</dt>
          <dd>{{ selected.dataType || '—' }}</dd>
          <dt>剩余时间</dt>
          <dd>
            {{ duration(selected) }} <el-tag :type="state(selected)[1]">{{ state(selected)[0] }}</el-tag>
          </dd>
        </dl>
        <header>
          <h3>缓存内容</h3>
          <template v-if="content && !expired(selected)">
            <el-button text @click="pretty = !pretty">{{ pretty ? '压缩' : '格式化' }}</el-button>
            <el-button link type="primary" @click="copy(displayContent)">复制</el-button>
          </template>
        </header>
        <el-empty v-if="expired(selected)" description="缓存已过期或不存在" />
        <el-empty v-else-if="!selected.readable" description="仅展示元数据，原文受保护" />
        <template v-else>
          <small>仅展示允许查看的字段</small>
          <pre>{{ busy ? '加载中…' : displayContent }}</pre>
        </template>
      </section>
      <template #footer>
        <el-button :loading="busy" @click="refreshDetail">刷新</el-button>
        <el-button type="primary" @click="visible = false">关闭</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
// 定义组件名称，便于组件识别及 KeepAlive 缓存管理。
defineOptions({ name: 'Cache' })

// 页面依赖：提示图标、运行概览组件及缓存管理接口。
import { InfoFilled } from '@element-plus/icons-vue'
import CacheOverview from './CacheOverview.vue'
import { scan, cacheValue, deleteCache } from '@/services/cache'

// 初始化缓存列表工具，维护表格列标识与显示名称的映射。
const tools = useTableTools('cache', {
  key: '缓存键',
  type: '缓存分类',
  status: '状态',
  ttl: '剩余时间',
  policy: '删除策略'
})

// 缓存列表组件实例，用于主动查询、刷新及重新加载列表。
const list = ref()
// 当前选中的页签，默认展示运行概览。
const tab = ref('overview')
// 缓存扫描结果，包含列表统计、缓存分类及扫描截断标识等信息。
const stats = ref({})
// 运行概览和缓存列表各自的最近更新时间。
const overviewTime = ref('')
const listTime = ref('')
// 根据当前页签展示对应的最近更新时间。
const updated = computed(() => (tab.value === 'data' ? listTime.value : overviewTime.value))
// 缓存详情抽屉的显示状态。
const visible = ref(false)
// 当前选中的缓存记录。
const selected = ref()
// 当前缓存内容，以 JSON 字符串形式保存。
const content = ref('')
// 详情查询及删除操作的忙碌状态。
const busy = ref(false)
// 响应式当前时间，用于实时计算缓存剩余有效期。
const now = ref(Date.now())
// timer：倒计时定时器；order：列表排序方式；sequence：查询请求序号。
let timer, order, sequence = 0
// 运行概览数据。
const overview = ref({})
// 缓存数据页签是否曾被打开，用于延迟创建列表组件。
const opened = ref(false)
// 列表首次创建时使用的初始筛选条件。
const initialFilters = ref({})
// 运行概览加载状态。
const loading = ref(false)
// 运行概览加载失败时的错误提示。
const error = ref('')
// 是否以格式化形式展示缓存 JSON 内容。
const pretty = ref(true)
// 根据格式化开关返回原始格式化内容或压缩后的 JSON 字符串。
const displayContent = computed(() =>
  content.value && !pretty.value ? JSON.stringify(JSON.parse(content.value)) : content.value
)

/**
 * 获取缓存状态及对应的 Element Plus 标签类型。
 * @param {Object} row 缓存记录
 * @returns {string[]} 状态名称及标签类型
 */
function state(row) {
  if (row.ttl === -1) return ['常驻', 'info']
  if (expired(row)) return ['已过期', 'danger']
  return remaining(row) <= 60000 ? ['即将过期', 'warning'] : ['正常', 'success']
}

/**
 * 刷新当前页签的数据。
 * 缓存数据页签交由列表组件刷新，运行概览页签单独请求统计信息。
 */
async function refresh() {
  if (tab.value === 'data') {
    return list.value?.refresh()
  }
  loading.value = true
  error.value = ''
  try {
    // 请求运行概览，并在成功后记录更新时间。
    overview.value = await scan({ overview: true, pageSize: 1 })
    overviewTime.value = new Date().toLocaleTimeString()
  } catch (e) {
    error.value = e.message || '统计加载失败'
  } finally {
    loading.value = false
  }
}

// 组件首次挂载时加载当前页签的数据。
onMounted(refresh)

// 切换到缓存数据时创建列表，切回运行概览时重新加载统计信息。
watch(tab, (value) => {
  if (value === 'data') opened.value = true
  else refresh()
})

/**
 * 根据运行概览中选中的缓存分类跳转至缓存数据页签。
 * @param {string} prefix 缓存分类前缀
 */
function selectCategory(prefix) {
  // 列表已创建则直接查询，否则将分类作为首次查询的筛选条件。
  if (list.value) list.value.searchWith({ prefix })
  else initialFilters.value = { prefix }
  tab.value = 'data'
}

/**
 * 刷新当前缓存详情，通过精确匹配键名重新获取缓存元数据及内容。
 */
async function refreshDetail() {
  const row = selected.value
  busy.value = true
  try {
    // 按完整缓存键精确查询最新记录。
    const result = await scan({ match: 'exact', key: row.key })
    // 请求返回时若抽屉已关闭或选中项已变化，则不再更新当前详情。
    if (!visible.value || selected.value !== row) return
    const fresh = result.records[0]
    // 缓存已不存在时，将当前记录标记为过期并清空内容。
    if (!fresh) {
      row.ttl = 0
      row.deadline = 0
      content.value = ''
      return
    }
    // 更新原记录的元数据，将 TTL 转为数值并重新计算到期时间。
    Object.assign(row, fresh, { ttl: Number(fresh.ttl), deadline: Date.now() + Number(fresh.ttl) })
    // 使用更新后的记录重新加载可查看的缓存内容。
    await show(row)
  } catch (e) {
    MusesMessage.error(e.message)
  } finally {
    busy.value = false
  }
}

/**
 * 启动缓存剩余时间倒计时。
 * 每秒更新时间基准，并在启动前清理旧定时器，避免重复运行。
 */
function start() {
  now.value = Date.now()
  clearInterval(timer)
  timer = setInterval(() => (now.value = Date.now()), 1000)
}

// 首次挂载时启动倒计时。
onMounted(start)

// KeepAlive 组件重新激活时恢复倒计时。
onActivated(start)

// KeepAlive 组件失活时停止倒计时并关闭详情抽屉。
onDeactivated(() => {
  clearInterval(timer)
  visible.value = false
})

// 组件卸载前清理定时器，避免残留的定时任务。
onBeforeUnmount(() => clearInterval(timer))

/**
 * 查询缓存列表，供 MusesList 组件调用。
 * @param {Object} params 列表查询参数（分页、筛选等）
 * @returns {Promise<Object>} 包含总记录数及当前页记录的查询结果
 */
async function query(params) {
  // 为每次查询分配递增序号，用于识别最新发起的请求。
  const id = ++sequence
  const result = await scan({ ...params, order })
  const time = Date.now()
  // 仅允许最新发起的请求更新页面统计、列表更新时间及倒计时时间基准。
  if (id === sequence) {
    stats.value = result
    listTime.value = new Date(time).toLocaleTimeString()
    now.value = time
  }
  // 转换 TTL 为毫秒数值，并基于响应时间计算每条记录的到期时间。
  return {
    total: result.total,
    records: result.records.map((row) => ({ ...row, deadline: time + Number(row.ttl), ttl: Number(row.ttl) }))
  }
}

/**
 * 处理列表排序事件，记录排序方式并重新加载列表。
 * @param {Object} event 表格排序事件对象
 */
function sort(event) {
  order = event.order
  list.value.load()
}

/**
 * 计算缓存剩余有效时间。
 * @param {Object} row 缓存记录
 * @returns {number} 剩余毫秒数，过期后可能为非正数
 */
const remaining = (row) => row.deadline - now.value

/**
 * 判断缓存是否已过期，TTL 为 -1 的永久缓存不参与过期判断。
 * @param {Object} row 缓存记录
 * @returns {boolean} 是否已过期
 */
const expired = (row) => row.ttl !== -1 && remaining(row) <= 0

/**
 * 将缓存剩余时间转换为可读文本。
 * @param {Object} row 缓存记录
 * @returns {string} 永久、已过期或天时分秒形式的剩余时间
 */
function duration(row) {
  if (row.ttl === -1) return '永久'
  if (expired(row)) return '已过期'
  // 将剩余毫秒向上取整为秒，避免尚未过期时显示为 0 秒。
  const seconds = Math.ceil(remaining(row) / 1000)
  return [
    Math.floor(seconds / 86400) + '天',
    (Math.floor(seconds / 3600) % 24) + '时',
    (Math.floor(seconds / 60) % 60) + '分',
    (seconds % 60) + '秒'
  ]
    // 过滤数值为 0 的时间单位，使展示文本更加简洁。
    .filter((v) => !v.startsWith('0'))
    .join(' ')
}

/**
 * 将指定文本复制到系统剪贴板。
 * @param {string} text 待复制的缓存键或缓存内容
 */
async function copy(text) {
  try {
    await navigator.clipboard.writeText(text)
    MusesMessage.success('已复制')
  } catch {
    MusesMessage.warning('浏览器未允许复制，请手动选择文本')
  }
}

/**
 * 详情抽屉关闭后重置选中记录、缓存内容及格式化状态。
 */
function clearDetail() {
  pretty.value = true
  selected.value = null
  content.value = ''
}

/**
 * 打开指定缓存的详情抽屉，并在允许读取且未过期时加载缓存内容。
 * @param {Object} row 缓存记录
 */
async function show(row) {
  selected.value = row
  // 保留本次选中记录的引用，用于异步响应返回后的有效性校验。
  const current = selected.value
  visible.value = true
  content.value = ''
  // 受保护或已过期的缓存仅展示元数据，不请求原始内容。
  if (!row.readable || expired(row)) return
  busy.value = true
  try {
    const value = await cacheValue(row.key)
    // 仅当抽屉仍打开且选中记录未发生变化时写入返回内容。
    if (selected.value === current && visible.value) {
      current.dataType = value.dataType
      // 接口返回状态时展示状态信息，否则展示缓存值，并使用两空格格式化 JSON。
      content.value = JSON.stringify(value.status ? { status: value.status } : value.value, null, 2)
    }
  } catch (e) {
    MusesMessage.error(e.message)
  } finally {
    busy.value = false
  }
}

/**
 * 删除指定缓存，确认删除后调用接口并刷新列表。
 * @param {Object} row 待删除的缓存记录
 */
async function remove(row) {
  // 禁止删除受保护、已过期的缓存，或在其他操作进行中重复执行。
  if (!row?.removable || expired(row) || busy.value) return
  busy.value = true
  try {
    // 删除前进行二次确认。
    await MusesMessage.confirmDelete('确认删除缓存「' + row.key + '」？', '删除缓存')
    // 确认后再次检查是否过期，并根据删除结果给出提示。
    if (expired(row) || !(await deleteCache(row.key))) MusesMessage.warning('缓存已过期或不存在')
    else MusesMessage.success('缓存已删除')
    // 删除操作完成后刷新列表，重新获取缓存状态。
    await list.value.refresh()
  } catch (e) {
    // 仅对 Error 类型的异常显示错误提示。
    if (e instanceof Error) MusesMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
</script>

<style scoped>
.cache-page {
  padding: 16px;
  min-width: 0;
}
header {
  display: flex;
  align-items: center;
  gap: 12px;
}
h2,
h3 {
  margin: 0 auto 0 0;
  font-size: 18px;
}
h3 {
  font-size: 16px;
}
.hint {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-inline-start: 16px;
  line-height: 1.5;
  vertical-align: middle;
  white-space: normal;
}
.hint .el-icon {
  flex-shrink: 0;
  color: var(--el-color-info);
}
header span,
.hint,
dt,
small {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
dl {
  display: grid;
  grid-template-columns: 90px 1fr;
  gap: 18px 10px;
  margin: 20px 0 28px;
  border-bottom: 1px solid var(--el-border-color-light);
  padding-bottom: 22px;
}
dd {
  margin: 0;
  overflow-wrap: anywhere;
}
pre {
  background: var(--el-fill-color-light);
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  padding: 16px;
  border-radius: 10px;
  line-height: 1.75;
}
.warn {
  color: var(--el-color-warning);
}
.el-alert {
  margin-bottom: 14px;
}
small {
  display: block;
  margin-top: 10px;
}
</style>
