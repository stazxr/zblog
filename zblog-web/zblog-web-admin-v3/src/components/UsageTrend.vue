<script setup>
import { computed } from 'vue'
const props = defineProps({ title: String, samples: Array, field: String })
const points = computed(() =>
  props.samples.map((sample, index) => ({
    x: 6 + (88 * index) / Math.max(1, props.samples.length - 1),
    y: 100 - sample[props.field],
    value: sample[props.field],
    time: sample.time
  }))
)
</script>
<template>
  <figure>
    <figcaption>{{ title }}使用率</figcaption>
    <div class="plot">
      <span v-for="n in [100, 50, 0]" :key="n" :style="{ top: 100 - n + '%' }">{{ n }}%</span>
      <svg viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true">
        <polyline
          :points="points.map((p) => p.x + ',' + p.y).join(' ')"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          vector-effect="non-scaling-stroke"
        />
      </svg>
      <i
        v-for="p in points"
        :key="p.x"
        :style="{ left: p.x + '%', top: p.y + '%' }"
        :title="p.time + ' · ' + p.value + '%'"
      />
    </div>
    <footer>
      <span>{{ points[0]?.time }}</span><span v-if="points.length > 1">{{ points.at(-1).time }}</span>
    </footer>
  </figure>
</template>
<style scoped>
figure {
  margin: 0;
  padding: 16px;
  border: 1px solid #e2e8ee;
  border-radius: 8px;
}
.plot {
  position: relative;
  margin: 24px 4px 12px 38px;
  height: 130px;
  color: #2681ce;
}
.plot span {
  position: absolute;
  width: 100%;
  border-top: 1px dashed #dce4ef;
  text-indent: -38px;
  line-height: 0;
  color: #627187;
  font-size: 12px;
}
svg {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: visible;
}
i {
  position: absolute;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: currentColor;
  transform: translate(-50%, -50%);
}
footer {
  display: flex;
  justify-content: space-between;
  margin-left: 38px;
  color: #627187;
  font-size: 12px;
}
</style>
