<script setup>
import { computed, onMounted, onBeforeUnmount, provide, ref } from 'vue'
import { ElForm } from 'element-plus'
import 'element-plus/es/components/form/style/css'

const props = defineProps({
  itemWidth: { type: Number, default: 100 },
  itemPadding: { type: Number, default: 10 },
  offset: { type: Number, default: 0 },
  labelWidth: { type: [String, Number], default: 0 }
})
const form = ref()
const expanded = ref(false)
const containerWidth = ref(0)
const itemSize = computed(() => props.itemWidth + props.itemPadding +
  (props.labelWidth === 'auto' ? 80 : parseInt(props.labelWidth) || 0))
const count = computed(() => {
  if (containerWidth.value <= 760) return items.value.some(item => item.btn) ? 2 : 1
  return Math.max(1, Math.floor((containerWidth.value - props.offset) / Math.max(1,itemSize.value)))
})
const items = ref([])
const visible = computed(() => {
  const buttons = items.value.filter(item => item.btn)
  const fields = items.value.filter(item => !item.btn)
  return expanded.value ? items.value : [...buttons, ...fields.slice(0, Math.max(0, count.value - buttons.length))]
})
provide('musesSearch', { items, visible, expanded, itemSize, props, count })
let observer
onMounted(() => {
  observer = new ResizeObserver(([entry]) => { containerWidth.value = entry.contentRect.width })
  observer.observe(form.value.$el)
})
onBeforeUnmount(() => observer?.disconnect())
defineExpose({ resetFields: (...args) => form.value.resetFields(...args), validate: (...args) => form.value.validate(...args) })
</script>
<template><ElForm ref="form" class="search-form" :label-width="labelWidth"><slot /></ElForm></template>
<style scoped>.search-form { display:flex; flex-wrap:wrap }</style>
