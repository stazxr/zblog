<script setup>
import { computed, inject, onBeforeUnmount } from 'vue'
import { ElFormItem, ElButton } from 'element-plus'
import 'element-plus/es/components/form-item/style/css'
import 'element-plus/es/components/button/style/css'
const props = defineProps({
  btn: Boolean,
  btnOpenName: { type: String, default: '展开' },
  btnCloseName: { type: String, default: '收起' }
})
const { items, visible, expanded, itemSize, props: parent, count } = inject('musesSearch')
const id = Symbol()
items.value.push({ id, get btn() { return props.btn } })
onBeforeUnmount(() => { items.value = items.value.filter(item => item.id !== id) })
const shown = computed(() => visible.value.some(item => item.id === id))
const toggle = computed(() => items.value.length > count.value &&
  items.value.filter(item => visible.value.includes(item)).at(-1)?.id === id)
</script>
<template>
  <ElFormItem v-show="shown" :style="{ width: btn ? undefined : itemSize + 'px', maxWidth:'100%', marginRight:0, paddingRight: btn ? 0 : parent.itemPadding + 'px', boxSizing:'border-box' }">
    <template v-if="$slots.label" #label="scope"><slot name="label" v-bind="scope" /></template>
    <slot />
    <ElButton v-if="toggle" link :aria-label="expanded ? '收起条件' : '展开条件'" :aria-expanded="expanded" @click="expanded = !expanded">{{ expanded ? (btnCloseName || '⌃') : (btnOpenName || '⌄') }}</ElButton>
  </ElFormItem>
</template>
