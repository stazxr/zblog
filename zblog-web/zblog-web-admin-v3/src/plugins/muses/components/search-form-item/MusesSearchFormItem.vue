<template>
  <el-form-item
    v-show="shown"
    :style="{
      width: btn ? undefined : itemSize + 'px',
      maxWidth: '100%',
      marginRight: 0,
      paddingRight: btn ? 0 : parent.itemPadding + 'px',
      boxSizing: 'border-box'
    }"
  >
    <template v-if="$slots.label" #label="scope"><slot name="label" v-bind="scope" /></template>
    <slot />
    <el-button
      v-if="toggle"
      class="search-toggle"
      type="primary"
      link
      :aria-label="expanded ? '收起条件' : '展开条件'"
      :aria-expanded="expanded"
      @click="expanded = !expanded"
    >
      <template v-if="expanded ? btnCloseName : btnOpenName">{{ expanded ? btnCloseName : btnOpenName }}</template>
      <svg
        v-else
        width="14"
        height="14"
        viewBox="0 0 16 16"
        fill="none"
        stroke="currentColor"
        stroke-linecap="round"
        stroke-linejoin="round"
        aria-hidden="true"
      >
        <path d="M3 4l5 5 5-5M3 8l5 5 5-5" />
      </svg>
    </el-button>
  </el-form-item>
</template>
<script setup>
defineOptions({ name: 'MusesSearchFormItem' })
import { computed, inject, onBeforeUnmount } from 'vue'
import { ElFormItem, ElButton } from 'element-plus'
const props = defineProps({
  btn: Boolean,
  btnOpenName: { type: String, default: '' },
  btnCloseName: { type: String, default: '' }
})
const { items, visible, expanded, itemSize, props: parent, count } = inject('musesSearch')
const id = Symbol()
items.value.push({
  id,
  get btn() {
    return props.btn
  }
})
onBeforeUnmount(() => {
  items.value = items.value.filter((item) => item.id !== id)
})
const shown = computed(() => visible.value.some((item) => item.id === id))
const toggle = computed(
  () => items.value.length > count.value && items.value.filter((item) => visible.value.includes(item)).at(-1)?.id === id
)
</script>

<style scoped>
.search-toggle {
  min-width: 24px;
  min-height: 32px;
}
.search-toggle svg {
  transition: transform 0.16s;
}
.search-toggle[aria-expanded='true'] svg {
  transform: rotate(180deg);
}
@media (max-width: 760px) {
  .search-toggle {
    min-width: 36px;
  }
}
</style>
