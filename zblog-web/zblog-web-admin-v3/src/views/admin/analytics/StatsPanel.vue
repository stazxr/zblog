<template>
  <section class="operations">
    <div class="op-head">
      <h1>{{ title }}</h1>
      <el-button :disabled="!rows.length" @click="download">导出 CSV</el-button>
    </div>
    <p v-if="!allowed">缺少查询权限</p>
    <template v-else>
      <div class="op-tools">
        <el-select v-model="range" aria-label="统计周期">
          <el-option
            v-for="(label, key) in { all: '累计', today: '今日', week: '近 7 天', month: '近 30 天', custom: '自定义' }"
            :key="key"
            :label="label"
            :value="key"
          />
        </el-select>
        <el-date-picker
          v-if="range === 'custom'"
          v-model="dates"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
        <slot name="filters" />
        <el-select v-model="sort" aria-label="排序指标"
          ><el-option v-for="(label, key) in fields" :key="key" :label="label + '排行'" :value="key"
        /></el-select>
        <el-button :loading="loading" @click="$emit('reload')">刷新</el-button>
      </div>
      <p class="op-note">热度 = 浏览 + 点赞 × 3 + 评论 × 5 + 收藏 × 4</p>
      <el-skeleton v-if="loading" animated :rows="6" />
      <p v-else-if="error" role="alert">{{ error }}</p>
      <template v-else>
        <div class="totals">
          <div v-for="t in totals" :key="t.label">
            {{ t.label }}<strong>{{ t.value.toLocaleString() }}</strong>
          </div>
        </div>
        <p v-if="readTime !== null">平均阅读时长 {{ readTime }} 秒</p>
        <div v-if="ranked.length" class="bars">
          <h2>{{ fields[sort] }}前 {{ Math.min(10, ranked.length) }} 名</h2>
          <div v-for="r in ranked.slice(0, 10)" :key="r.id">
            <span :title="r.title">{{ r.title }}</span>
            <i :style="{ width: (100 * r[sort]) / (ranked[0][sort] || 1) + '%' }" /><b>{{ r[sort] }}</b>
          </div>
        </div>
        <el-table :data="ranked.slice((page - 1) * 10, page * 10)" empty-text="暂无符合条件的记录">
          <el-table-column label="排名" type="index" :index="(page - 1) * 10 + 1" width="64" />
          <slot />
          <el-table-column v-for="(label, key) in fields" :key="key" :label="label" :prop="key" min-width="114" />
          <el-table-column v-if="category && range !== 'all'" label="热度趋势" min-width="110">
            <template #default="{ row }">
              <svg
                v-if="row.trend?.length > 1"
                width="90"
                height="30"
                viewBox="0 0 90 30"
                role="img"
                aria-label="每日热度"
              >
                <polyline
                  fill="none"
                  stroke="var(--admin-active)"
                  stroke-width="2"
                  :points="
                    row.trend
                      .map((n, i) =>
                        [(i * 90) / (row.trend.length - 1), 28 - (26 * n) / Math.max(1, ...row.trend)].join(',')
                      )
                      .join(' ')
                  "
                />
              </svg>
              <span v-else>—</span>
            </template>
          </el-table-column>
          <el-table-column v-if="range !== 'all'" label="名次变化" width="100">
            <template #default="{ row, $index }">{{
              row.previousRanks?.[sort] == null ? '—' : row.previousRanks[sort] - ((page - 1) * 10 + $index + 1)
            }}</template>
          </el-table-column>
        </el-table>
        <muses-pagination
          v-if="ranked.length > 10"
          v-model:current-page="page"
          :page-size="10"
          :total="ranked.length"
          layout="total,prev,pager,next"
        />
      </template>
    </template>
  </section>
</template>
<script setup>
import { computed, ref, watch } from 'vue'
import { ElButton, ElDatePicker, ElOption, ElSelect, ElSkeleton, ElTable, ElTableColumn } from 'element-plus'
import { metrics, exportRows } from './ranking'
const props = defineProps({
  title: String,
  rows: Array,
  loading: Boolean,
  error: String,
  allowed: Boolean,
  category: Boolean
})
const range = defineModel('range')
const dates = defineModel('dates')
defineEmits(['reload'])
const readTime = computed(() => {
  if (!props.rows.length || props.rows.some((r) => !Number.isFinite(r.readSeconds) || !Number.isFinite(r.readSessions)))
    return null
  const sessions = props.rows.reduce((n, r) => n + r.readSessions, 0)
  return sessions ? Math.round(props.rows.reduce((n, r) => n + r.readSeconds, 0) / sessions) : null
})
const sort = ref('score')
const page = ref(1)
const fields = computed(() =>
  props.category ? { ...metrics, count: '文章数', average: '篇均热度', share: '浏览占比 %' } : metrics
)
const ranked = computed(() => [...props.rows].sort((a, b) => b[sort.value] - a[sort.value]))
const totals = computed(() =>
  Object.keys(metrics)
    .slice(1)
    .map((key) => ({ label: metrics[key], value: props.rows.reduce((sum, r) => sum + r[key], 0) }))
)
watch(ranked, () => (page.value = 1))
function download() {
  const keys = Object.keys(fields.value)
  exportRows(
    props.title,
    ['排名', '名称', ...Object.values(fields.value)],
    ranked.value.map((r, i) => [i + 1, r.title, ...keys.map((k) => r[k])])
  )
}
</script>
<style scoped>
.totals {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(4, 1fr);
  margin-block: 18px;
}
.totals div,
.bars {
  padding: 14px;
  border-radius: 10px;
  background: var(--el-fill-color-light);
  color: var(--el-text-color-secondary);
}
strong {
  display: block;
  font-size: 21px;
  color: var(--el-text-color-primary);
  margin-top: 5px;
}
.bars {
  margin-bottom: 20px;
}
h2 {
  font-size: 15px;
  margin: 0 0 10px;
  color: var(--el-text-color-primary);
}
.bars div {
  display: grid;
  grid-template-columns: minmax(0, 30%) 1fr auto;
  align-items: center;
  gap: 12px;
  min-height: 28px;
  font-size: 13px;
}
span {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
i {
  height: 8px;
  background: var(--admin-active);
  border-radius: 4px;
  opacity: 0.75;
}
@media (max-width: 680px) {
  .totals {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  strong {
    overflow-wrap: anywhere;
    font-size: 17px;
  }
}
</style>
