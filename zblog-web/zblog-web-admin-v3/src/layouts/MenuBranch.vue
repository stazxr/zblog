<template>
  <ul :style="{ '--indent': 18 + depth * 20 + 'px', '--menu-icon-size': (depth > 1 ? 16 : depth ? 18 : 20) + 'px' }" :class="{ nested: depth, deep: depth > 1 }">
    <li v-for="entry in entries.filter((item) => !item.hidden)" :key="entry.path">
      <template v-if="entry.children.length">
        <button :aria-expanded="open === entry.path" @click="open = open === entry.path ? '' : entry.path">
          <menu-icon :name="entry.icon" group />{{ entry.title
          }}<small v-if="badge(entry)" class="menu-badge" :aria-label="badge(entry) + '项待办'">{{
            badge(entry) > 99 ? '99+' : badge(entry)
          }}</small
          ><arrow-down class="arrow" />
        </button>
        <menu-branch :badge="badge" v-show="open === entry.path" :depth="depth + 1" :entries="entry.children" />
      </template>
      <a v-else-if="entry.href" :href="entry.href" target="_blank" rel="noopener noreferrer">
        <menu-icon :name="entry.icon" />{{ entry.title }}
      </a>
      <router-link v-else-if="entry.component" :to="entry.path">
        <menu-icon :name="entry.icon" />{{ entry.title
        }}<small v-if="badge(entry)" class="menu-badge" :aria-label="badge(entry) + '项待办'">{{
          badge(entry) > 99 ? '99+' : badge(entry)
        }}</small>
      </router-link>
      <span v-else title="待迁移"
        ><menu-icon :name="entry.icon" />{{ entry.title
        }}<small v-if="badge(entry)" class="menu-badge" :aria-label="badge(entry) + '项待办'">{{
          badge(entry) > 99 ? '99+' : badge(entry)
        }}</small></span
      >
    </li>
  </ul>
</template>

<script setup>
import { ArrowDown } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'
import MenuIcon from './MenuIcon.vue'

const props = defineProps({
  entries: Array,
  badge: { type: Function, required: true },
  depth: { type: Number, default: 0 }
})
const route = useRoute()
const open = ref('')
function containsPath(entry) {
  return entry.path === route.path || entry.children.some(containsPath)
}
watch(
  [() => route.path, () => props.entries],
  () => {
    open.value = props.entries.find(containsPath)?.path || ''
  },
  { immediate: true }
)
</script>

<style scoped>
ul {
  list-style: none;
  padding: 0;
  margin: 0;
}
button,
a,
span {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px 10px var(--indent);
  width: 100%;
  box-sizing: border-box;
  min-height: var(--menu-height, 50px);
  font: inherit;
  text-align: left;
  color: inherit;
  background: none;
  border: 0;
  cursor: pointer;
}
.arrow {
  margin-left: auto;
  width: 12px;
  flex: none;
  color: #adbdce;
}
button[aria-expanded='true'] .arrow {
  transform: rotate(180deg);
}
.nested {
  background: #1d3047;
}
.deep {
  background: #192a3f;
}
.nested button,
.nested a,
.nested span {
  min-height: var(--child-height, 44px);
}
span {
  color: #afc1d4;
  cursor: default;
}
button:hover,
a:hover,
button[aria-expanded='true'] {
  background: #15243755;
  color: white;
}
a.router-link-active {
  background: #304e74;
  color: white;
  box-shadow: inset 3px 0 #79b9ff;
}
.menu-icon { color: #b5c7dc; }
a.router-link-active .menu-icon, button[aria-expanded='true'] .menu-icon { color: var(--el-color-primary-light-5); }
</style>
