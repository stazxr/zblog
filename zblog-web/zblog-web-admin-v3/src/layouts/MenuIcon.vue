<template>
  <img v-if="src" :src="src" alt="" class="menu-icon" />
  <component v-else :is="group ? Folder : Document" aria-hidden="true" class="menu-icon" />
</template>
<script setup>
import { computed } from 'vue'
import { Folder, Document } from '@element-plus/icons-vue'

const props = defineProps({ name: String, group: Boolean })
const icons = import.meta.glob('../assets/icons/*.svg', { eager: true, query: '?url&no-inline', import: 'default' })
const src = computed(() => icons['../assets/icons/' + props.name + '.svg'])
</script>
<style scoped>
.menu-icon {
  width: 16px;
  height: 16px;
  flex: none;
  object-fit: contain;
}
</style>
