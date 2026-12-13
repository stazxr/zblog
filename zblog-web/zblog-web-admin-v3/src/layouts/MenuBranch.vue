<script setup>
import { ArrowDown } from '@element-plus/icons-vue'
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import MenuIcon from './MenuIcon.vue'

const props = defineProps({ entries: Array, depth: { type: Number, default: 0 } })
const route = useRoute()
const open = ref('')
function containsPath(entry) {
  return entry.path === route.path || entry.children.some(containsPath)
}
watch([() => route.path, () => props.entries], () => {
  open.value = props.entries.find(containsPath)?.path || ''
}, { immediate: true })
</script>

<template>
  <ul :style="{ '--indent': (18 + depth * 20) + 'px' }" :class="{ nested: depth, deep: depth > 1 }">
    <li v-for="entry in entries.filter(item => !item.hidden)" :key="entry.path">
      <template v-if="entry.children.length">
        <button :aria-expanded="open === entry.path" @click="open = open === entry.path ? '' : entry.path">
          <MenuIcon :name="entry.icon" group />{{ entry.title }}<ArrowDown class="arrow" />
        </button>
        <MenuBranch v-show="open === entry.path" :depth="depth + 1" :entries="entry.children" />
      </template>
      <RouterLink v-else-if="entry.component" :to="entry.path">
        <MenuIcon :name="entry.icon" />{{ entry.title }}
      </RouterLink>
      <span v-else title="待迁移"><MenuIcon :name="entry.icon" />{{ entry.title }}</span>
    </li>
  </ul>
</template>

<style scoped>
ul { list-style:none; padding:0; margin:0 }
button,a,span { display:flex; align-items:center; gap:12px; padding:10px 12px 10px var(--indent); width:100%; box-sizing:border-box; min-height:50px; font:inherit; text-align:left; color:inherit; background:none; border:0; cursor:pointer }
.arrow { margin-left:auto; width:12px; flex:none; color:#adbdce }
button[aria-expanded=true] .arrow { transform:rotate(180deg) }
.nested { background:#26384c }
.deep { background:#1e2e40 }
.nested button,.nested a,.nested span { min-height:44px }
span { color:#afc1d4; cursor:default }
button:hover,a:hover,button[aria-expanded=true] { background:#15243755; color:white }
a.router-link-active { background:#143d48; color:#69e1bd; box-shadow:inset 3px 0 #48c99b }
</style>
