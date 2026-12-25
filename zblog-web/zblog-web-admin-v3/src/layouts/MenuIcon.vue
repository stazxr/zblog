<template>
  <component v-if="lineIcons[name]?.component" :is="lineIcons[name].component" class="menu-icon" aria-hidden="true" :stroke-width="1.8" />
  <img v-else-if="src" :src="src" alt="" class="menu-icon" />
  <component v-else :is="group ? Folder : Document" aria-hidden="true" class="menu-icon" />
</template>
<script setup>
import { lineIcons, svgIcons } from './menuIcons'
import { Folder, Document } from '@element-plus/icons-vue'

const props = defineProps({ name: String, group: Boolean })
const src = computed(() => svgIcons[props.name])
</script>
<style scoped>
.menu-icon {
  width: var(--menu-icon-size, 18px);
  height: var(--menu-icon-size, 18px);
  flex: none;
  vertical-align: middle;
  object-fit: contain;
}
</style>
