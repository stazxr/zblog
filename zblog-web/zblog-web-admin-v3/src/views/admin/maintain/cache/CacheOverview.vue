<template>
  <section class="overview" v-if="data.engine">
    <div class="cards">
      <article v-for="(card, i) in cards" :key="card[0]">
        <el-icon :style="{ color: colors[i] }">
          <component :is="card[3]" />
        </el-icon>
        <span>{{ card[0] }}</span>
        <strong>{{ card[1] }}</strong>
        <small>{{ card[2] }}</small>
      </article>
    </div>
    <el-alert
      v-if="data.truncated"
      type="warning"
      :closable="false"
      title="以下分布和分类统计仅代表扫描样本，最多扫描 5,000 个键，收集 1,000 条记录。"
    />

    <div class="charts">
      <article>
        <h3>缓存分类分布</h3>
        <div class="split">
          <div class="ring" :style="{ background: ring }">
            <div>
              <strong>{{ data.total }}</strong><small>可管理记录</small>
            </div>
          </div>
          <div class="legend">
            <button v-for="row in rows" :key="row.prefix" @click="emit('select', row.prefix)">
              <i :style="{ background: row.color }" />{{ row.name }}<b>{{ row.count }}</b>
            </button>
          </div>
        </div>
      </article>
      <article>
        <h3>剩余时间分布</h3>
        <div class="bars">
          <div v-for="(label, i) in labels" :key="label">
            <b>{{ data.distribution[i] }}</b>
            <i
              :style="{
                height: (140 * data.distribution[i]) / Math.max(1, ...data.distribution) + 'px',
                background: i === 0 ? '#e99b37' : 'var(--el-color-primary)'
              }"
            />
            <small>{{ label }}</small>
          </div>
        </div>
      </article>
    </div>

    <article>
      <h3>
        缓存分类统计 <small>扫描 {{ data.scanned }} 个键 · 匹配 {{ data.total }} 条</small>
      </h3>
      <el-table :data="rows" stripe>
        <el-table-column label="缓存名称" min-width="145">
          <template #default="{ row }">
            <i :style="{ background: row.color }" />{{ row.name }}
          </template>
        </el-table-column>
        <el-table-column label="Key 前缀" min-width="200">
          <template #default="{ row }">
            {{ row.prefix === '*' ? '未登记前缀' : row.prefix }}
          </template>
        </el-table-column>
        <el-table-column label="数量" prop="count" width="100" sortable />
        <el-table-column label="占比" min-width="150">
          <template #default="{ row }">
            <el-progress :color="row.color" :percentage="Number(row.percent.toFixed(1))" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="emit('select', row.prefix)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </article>
  </section>
</template>

<script setup>
import { Coin, Cpu, DataAnalysis, Histogram } from '@element-plus/icons-vue'

const props = defineProps({ data: { type: Object, required: true } })
const emit = defineEmits(['select'])
const colors = ['#2864df', '#16a38a', '#8764d8', '#e99b37', '#cf6271', '#429fd3', '#66758f', '#84929e']
const labels = ['≤1分钟', '1分–1时', '1时–1天', '>1天', '永久']
const cards = computed(() => {
  const d = props.data
  const redis = d.engine === 'Redis'
  return [
    ['缓存引擎', d.engine, redis ? '共享缓存' : '当前 JVM 节点', Cpu],
    [
      d.databaseSize != null ? '缓存键数' : '可管理记录',
      d.databaseSize ?? d.total,
      d.databaseSize != null ? '当前数据库' : '本次扫描样本',
      Coin
    ],
    ['已用内存', d.usedMemory ?? '—', d.usedMemory ? 'Redis 实例' : '未获取内存指标', Histogram],
    [
      '缓存命中率',
      d.hitRate == null ? '—' : Number(d.hitRate).toFixed(2) + '%',
      d.hitRate == null ? '暂无可用统计' : 'Redis 实例累计',
      DataAnalysis
    ]
  ]
})
const rows = computed(() =>
  Object.entries(props.data.categories).map(([prefix, name], i) => {
    const count = props.data.counts[prefix] || 0
    return {
      prefix,
      name,
      count,
      color: colors[i % colors.length],
      percent: (count * 100) / (props.data.total || 1)
    }
  })
)
const ring = computed(() => {
  let angle = 0
  const parts = rows.value.filter((r) => r.count).map((r) => {
    const start = angle
    angle += r.percent
    return r.color + ' ' + start + '% ' + angle + '%'
  })
  return parts.length ? 'conic-gradient(' + parts.join(',') + ')' : 'var(--el-fill-color)'
})
</script>

<style scoped>
.overview,
.cards,
.charts {
  display: grid;
  gap: 16px;
}
.cards {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}
.charts {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}
article {
  min-width: 0;
  padding: 20px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 12px;
  background: var(--el-bg-color);
}
.overview {
  grid-template-columns: minmax(0, 1fr);
}
h3 {
  margin: 0 0 18px;
  font-size: 16px;
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
}
small,
.cards span {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  font-weight: 400;
}
strong {
  display: block;
  font-size: 26px;
  line-height: 1.6;
}
.el-icon {
  float: right;
  font-size: 23px;
  padding: 9px;
  background: var(--el-fill-color-light);
  border-radius: 12px;
}
.split,
.bars {
  display: flex;
  align-items: center;
  justify-content: space-around;
  gap: 16px;
  min-height: 208px;
}
.ring {
  width: min(42%, 178px);
  aspect-ratio: 1;
  display: grid;
  place-items: center;
  border-radius: 50%;
}
.ring div {
  display: grid;
  place-content: center;
  text-align: center;
  background: var(--el-bg-color);
  border-radius: 50%;
  width: 73%;
  height: 73%;
}
.legend {
  flex: 1;
  max-width: 240px;
}
.legend button {
  display: block;
  width: 100%;
  text-align: left;
  padding: 6px;
  border: none;
  background: none;
  color: inherit;
  cursor: pointer;
}
.legend button:hover {
  color: var(--el-color-primary);
}
.legend b {
  float: right;
}
i {
  display: inline-block;
  width: 9px;
  height: 9px;
  border-radius: 50%;
  margin-right: 9px;
}
.bars {
  align-items: end;
  gap: 2px;
  background: repeating-linear-gradient(to top, transparent 0 43px, var(--el-border-color-lighter) 43px 44px);
}
.bars div {
  flex: 1;
  text-align: center;
}
.bars i {
  display: block;
  margin: 8px auto;
  width: 42%;
  max-width: 46px;
  border-radius: 5px 5px 0 0;
}
@media (max-width: 1100px) {
  .charts {
    grid-template-columns: minmax(0, 1fr);
  }
  .cards {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
@media (max-width: 600px) {
  article {
    padding: 12px;
  }
  .el-icon {
    display: none;
  }
  strong {
    font-size: 19px;
  }
  .bars small {
    font-size: 11px;
  }
}
</style>
