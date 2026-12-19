<template>
  <section class="operations">
    <div class="op-head">
      <h1>首页精选</h1>
      <el-button :loading="busy" @click="load">重新读取</el-button>
    </div>
    <p v-if="!allowed">没有推荐管理权限</p>
    <template v-else>
      <p v-if="error" role="alert">{{ error }}</p>
      <el-skeleton v-if="!position && busy" animated />
      <template v-if="position">
        <div class="op-tools">
          <el-segmented v-model="position.mode" :disabled="!writable || busy" :options="modes" />
          <label
            >展示篇数 <el-input-number v-model="position.limit" :min="1" :max="12" :disabled="!writable || busy"
          /></label>
          <el-button v-if="writable" :disabled="busy || position.mode === 'auto'" @click="edit(-1)">添加推荐</el-button>
          <el-button
            @click="
              now = Date.now();
              preview = true
            "
            >首页预览</el-button
          >
          <el-button v-if="writable" type="primary" :loading="busy" :disabled="!dirty" @click="save"
            >保存配置</el-button
          >
        </div>
        <p>
          {{
            position.mode === 'auto'
              ? '按累计热度选文，暂不使用人工名单。'
              : position.mode === 'mixed'
                ? '按下方顺序优先展示有效推荐，空位由名单外的热门文章补齐。'
                : '只展示下方有效推荐，超出展示篇数的条目候补。'
          }}
        </p>
        <el-table v-if="position.mode !== 'auto'" :data="position.items" empty-text="还没有人工推荐">
          <el-table-column type="index" width="46" />
          <el-table-column label="文章" min-width="200"
            ><template #default="{ row }"
              >{{ lookup.get(row.articleId)?.title || '文章不可用' }}<small>{{ row.reason }}</small></template
            ></el-table-column
          >
          <el-table-column label="推荐时间" min-width="180"
            ><template #default="{ row }"
              >{{ row.start ? new Date(row.start).toLocaleString() : '立即' }} 至
              {{ row.end ? new Date(row.end).toLocaleString() : '长期' }}</template
            ></el-table-column
          >
          <el-table-column label="状态" width="108"
            ><template #default="{ row }">{{
              lookup.has(row.articleId) ? state(row, now) : '已失效'
            }}</template></el-table-column
          >
          <el-table-column v-if="writable" label="操作" width="220"
            ><template #default="{ row, $index: i }">
              <el-button link :icon="ArrowUp" aria-label="上移" :disabled="busy || i === 0" @click="move(i, -1)" />
              <el-button
                link
                :icon="ArrowDown"
                aria-label="下移"
                :disabled="busy || i === position.items.length - 1"
                @click="move(i, 1)"
              />
              <el-button link :disabled="busy" @click="edit(i)">编辑</el-button>
              <el-button link :disabled="busy" @click="row.enabled = !row.enabled">{{
                row.enabled ? '停用' : '启用'
              }}</el-button>
              <el-button link type="danger" :disabled="busy" @click="position.items.splice(i, 1)">移除</el-button>
            </template></el-table-column
          >
        </el-table>
      </template>
    </template>
    <muses-dialog
      v-if="editing && allowed"
      editing
      :width="560"
      :dirty="JSON.stringify(editing) !== before"
      title="推荐设置"
      @close="editing = null"
    >
      <div class="item-form">
        <label
          >已发布文章<el-select v-model="editing.articleId" fit-input-width filterable placeholder="搜索标题或作者">
            <el-option
              v-for="a in candidates"
              :key="a.id"
              :value="a.id"
              :label="a.title + (a.authorName ? ' · ' + a.authorName : '')"
              :title="a.title"
            /> </el-select
        ></label>
        <small>以下设置仅影响推荐展示。确认后还需保存配置。</small>
        <el-input v-model.trim="editing.title" placeholder="推荐标题，留空沿用原标题" maxlength="100" />
        <el-input
          v-model.trim="editing.summary"
          type="textarea"
          placeholder="推荐描述，留空沿用文章摘要"
          maxlength="300"
        />
        <el-input v-model.trim="editing.cover" placeholder="推荐封面地址，留空沿用文章封面" />
        <el-input v-model.trim="editing.reason" placeholder="推荐理由（选填）" maxlength="50" />
        <el-date-picker v-model="editing.start" type="datetime" value-format="x" placeholder="开始时间，留空立即生效" />
        <el-date-picker v-model="editing.end" type="datetime" value-format="x" placeholder="结束时间，留空长期有效" />
        <el-switch v-model="editing.enabled" active-text="启用推荐" />
      </div>
      <template #footer="{ close }"
        ><el-button @click="close">取消</el-button
        ><el-button type="primary" @click="accept">加入配置</el-button></template
      >
    </muses-dialog>
    <muses-dialog v-if="preview && allowed" title="首页精选预览" :width="900" @close="preview = false">
      <div class="featured">
        <a v-for="a in featured" :key="a.id" :href="articleUrl(a.id)" target="_blank" rel="noopener">
          <img v-if="a.cover" :src="a.cover" alt="" /><small>{{ a.reason }}</small
          ><b>{{ a.title }}</b>
          <p>{{ a.summary }}</p>
        </a>
        <p v-if="!featured.length">暂无符合条件的文章</p>
      </div>
    </muses-dialog>
  </section>
</template>
<script setup>
import { ref, computed, watch, onBeforeUnmount, onActivated, onDeactivated } from 'vue'
import {
  ElButton,
  ElInput,
  ElInputNumber,
  ElSelect,
  ElOption,
  ElSwitch,
  ElSegmented,
  ElTable,
  ElTableColumn,
  ElDatePicker,
  ElSkeleton
} from 'element-plus'
import { ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import { usePermission } from '@/utils/usePermission'
import { usePageChanges } from '@/router/pageChanges'
import { MusesMessage as message } from '@/plugins/muses/message'
import MusesDialog from '@/plugins/muses/components/dialog'
import { articleStats, readPosition, writePosition } from '@/services/operations'
import { normalize, articleUrl } from '../../analytics/ranking'
import { state, selectFeatured } from './selection'

defineOptions({ name: 'RecommendationManagement' })
const has = usePermission()
const allowed = computed(() => has('RECOQ001'))
const writable = computed(() => allowed.value && has('RECOU001'))
const articles = ref([])
const position = ref()
const initial = ref('')
const dirty = computed(() => !!position.value && JSON.stringify(position.value) !== initial.value)
const editing = ref()
const index = ref(-1)
const before = ref('')
usePageChanges(() => dirty.value || !!editing.value && before.value !== JSON.stringify(editing.value))
const preview = ref(false)
const busy = ref(false)
const error = ref('')
const modes = [
  { label: '手动', value: 'manual' },
  { label: '混合', value: 'mixed' },
  { label: '自动', value: 'auto' }
]
const now = ref(Date.now())
let timer
function start() {
  now.value = Date.now()
  timer ??= setInterval(() => (now.value = Date.now()), 15000)
}
function stop() {
  clearInterval(timer)
  timer = null
}
start()
onActivated(() => {
  start()
  if (position.value && !dirty.value && !editing.value) load()
})
onDeactivated(stop)
onBeforeUnmount(stop)
function protect(event) {
  if (dirty.value || (editing.value && before.value !== JSON.stringify(editing.value))) {
    event.preventDefault()
    event.returnValue = ''
  }
}
window.addEventListener('beforeunload', protect)
onBeforeUnmount(() => window.removeEventListener('beforeunload', protect))
const lookup = computed(() => new Map(articles.value.map((a) => [a.id, a])))
const candidates = computed(() =>
  articles.value.filter((a) => !position.value.items.some((row, i) => i !== index.value && row.articleId === a.id))
)
const featured = computed(() => selectFeatured(position.value, articles.value, now.value))
async function load() {
  if (!allowed.value || busy.value) return
  if (dirty.value) {
    try {
      await message.confirm('重新读取会放弃未保存的推荐修改，继续吗？', '重新读取')
    } catch {
      return
    }
  }
  busy.value = true
  error.value = ''
  try {
    const [settings, rows] = await Promise.all([readPosition(), articleStats({ range: 'all' }, 'RECOQ001')])
    articles.value = normalize(rows)
    position.value = settings
    initial.value = JSON.stringify(settings)
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
watch(
  allowed,
  (ok) => {
    if (ok) load()
  },
  { immediate: true }
)
function edit(i) {
  index.value = i
  editing.value = {
    articleId: '',
    title: '',
    summary: '',
    cover: '',
    reason: '',
    enabled: true,
    start: null,
    end: null,
    ...position.value.items[i]
  }
  before.value = JSON.stringify(editing.value)
}
function accept() {
  const item = editing.value
  if (!writable.value || !candidates.value.some((a) => a.id === item.articleId))
    return message.warning('请选择可用的已发布文章')
  item.start = Number(item.start) || null
  item.end = Number(item.end) || null
  if (item.start && item.end && item.start >= item.end) return message.warning('结束时间必须晚于开始时间')
  if (item.cover && !/^(https?:\/\/|\/(?!\/))/i.test(item.cover))
    return message.warning('封面请使用 HTTP、HTTPS 或站内绝对路径')
  const items = position.value.items
  if (index.value < 0) items.push(item)
  else items[index.value] = item
  editing.value = null
}
function move(i, step) {
  const items = position.value.items
  items.splice(i + step, 0, items.splice(i, 1)[0])
}
async function save() {
  if (!writable.value || busy.value) return
  if (!Number.isInteger(position.value.limit)) return message.warning('请填写展示数量')
  busy.value = true
  try {
    try {
      await message.confirm('保存后将更新首页精选配置，确认继续？', '保存推荐')
    } catch {
      return
    }
    if (!writable.value) return
    position.value = await writePosition(position.value)
    initial.value = JSON.stringify(position.value)
    error.value = ''
    message.success('推荐配置已保存')
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.item-form {
  display: grid;
  gap: 14px;
  grid-template-columns: minmax(0, 1fr);
}
.item-form > label { min-width: 0; }
.item-form :deep(.el-select),
.item-form :deep(.el-date-editor) {
  width: 100%;
}
.featured {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(210px, 100%), 1fr));
  gap: 16px;
}
.featured a {
  padding: 14px;
  background: var(--el-fill-color-light);
  border-radius: 10px;
  text-decoration: none;
  color: inherit;
  overflow-wrap: anywhere;
}
.featured img {
  width: 100%;
  aspect-ratio: 16/9;
  object-fit: cover;
  border-radius: 6px;
}
small {
  display: block;
  color: var(--admin-active);
  margin: 6px 0;
}
</style>
