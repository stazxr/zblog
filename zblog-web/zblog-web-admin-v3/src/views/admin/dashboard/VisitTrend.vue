<script setup>
import { computed, ref } from 'vue'
import { ElSegmented } from 'element-plus'
import { dailyVisits } from './visits'
const props = defineProps({ log: Object, now: Date })
const days = ref(7)
const options = [7, 30].map((value) => ({ value, label: value + ' 天' }))
const series = computed(() => dailyVisits(props.log, days.value, props.now))
const max = computed(() => Math.max(1, ...series.value.map((item) => item.count || 0)))
</script>
<template>
  <h2>访问趋势<el-segmented v-model="days" :options="options" size="small" aria-label="统计周期" /></h2>
  <div class="chart">
    <div
      v-for="(day, i) in series"
      :key="day.key"
      :title="day.key + ' · ' + day.label"
      :aria-label="day.key + ' ' + day.label"
      role="img"
    >
      <small v-if="days === 7 && day.count !== null">{{ day.count }}</small>
      <i v-if="day.count !== null" :style="{ height: (day.count / max) * 78 + '%' }" />
      <em v-else>·</em>
      <time v-if="days === 7 || i % 7 === 0">{{ day.key.slice(5).replace('-', '/') }}</time>
    </div>
  </div>
  <small>{{
    log.partial
      ? '仅统计最近 ' + log.dates.length + ' 条日志，最早一天为下限，点号表示未覆盖。'
      : '按访问日志条数统计，含今日。'
  }}</small>
</template>
<style scoped>
h2 {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-size: 16px;
  margin: 0 0 14px;
}
small {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
.chart {
  display: flex;
  height: 180px;
  margin: 8px 0 34px;
  background: repeating-linear-gradient(to top, var(--el-border-color-lighter) 0 1px, transparent 1px 25%);
}
.chart div {
  position: relative;
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  align-items: center;
  color: var(--el-text-color-secondary);
}
.chart i {
  width: 58%;
  max-width: 36px;
  min-height: 2px;
  background: var(--admin-active);
  border-radius: 4px 4px 0 0;
}
.chart div:hover i {
  opacity: 0.78;
}
time {
  position: absolute;
  top: 104%;
  font-size: 11px;
}
em {
  font-style: normal;
}
</style>
