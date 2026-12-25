<template>
  <aside
    v-show="expanded || split"
    class="sidebar"
    :class="{ split, compact }"
    @click="$event.target.closest('a') && emit('navigate')"
  >
    <router-link class="brand" to="/" :aria-label="config.title + '首页'">
      <img :src="logoFailed ? defaultLogo : imageUrl(config.logo) || defaultLogo" alt="" @error="logoFailed = true" />
      <span v-if="!compact"
        >{{ config.title }}<small v-if="config.subtitle">{{ config.subtitle }}</small></span
      >
    </router-link>
    <el-scrollbar v-if="!split" class="menu-scroll">
      <router-link class="home" to="/"><menu-icon name="icon-home" />首页</router-link>
      <menu-branch :badge="badge" :entries="sidebarEntries" />
    </el-scrollbar>
    <div v-else class="columns">
      <nav ref="rail" class="rail" aria-label="一级导航">
        <router-link
          to="/"
          class="module"
          active-class="rail-route"
          :exact-active-class="active ? 'rail-route' : 'chosen'"
          @click="currentPath === '/' && (selected = '')"
          ><menu-icon name="icon-home" />首页</router-link
        >
        <template v-for="entry in roots" :key="entry.path">
          <button
            v-if="groups.includes(entry)"
            class="module"
            :title="entry.title"
            :aria-pressed="active?.path === entry.path"
            @click="selectGroup(entry)"
          >
            <menu-icon :name="entry.icon" group /><span>{{ entry.title }}</span
            ><small v-if="badge(entry)" class="menu-badge" :aria-label="badge(entry) + '项待办'">{{
              badge(entry) > 99 ? '99+' : badge(entry)
            }}</small>
          </button>
          <a
            v-else-if="entry.href"
            class="module"
            :href="entry.href"
            target="_blank"
            rel="noopener noreferrer"
            :title="entry.title"
          >
            <menu-icon :name="entry.icon" /><span>{{ entry.title }}</span>
          </a>
          <router-link
            v-else-if="entry.component"
            class="module"
            active-class="rail-route"
            :exact-active-class="active ? 'rail-route' : 'chosen'"
            :to="entry.path"
            @click="currentPath === entry.path && (selected = '')"
            :title="entry.title"
          >
            <menu-icon :name="entry.icon" /><span>{{ entry.title }}</span>
          </router-link>
          <span v-else class="module" aria-disabled="true"><menu-icon :name="entry.icon" />{{ entry.title }}</span>
        </template>
      </nav>
      <nav v-if="expanded && active" class="submenu" :aria-label="active.title">
        <strong>{{ active.title }}</strong>
        <el-scrollbar :key="active.path" class="menu-scroll">
          <menu-branch :badge="badge" :entries="active.children" />
        </el-scrollbar>
      </nav>
    </div>
  </aside>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { config, imageUrl } from '@/services/adminConfig'
import { prefs } from '@/stores/preferences'
import defaultLogo from '@/assets/images/sidebar-logo.png'
import { groupLogEntries } from './groupLogEntries'
import MenuBranch from './MenuBranch.vue'
import MenuIcon from './MenuIcon.vue'

const props = defineProps({
  entries: { type: Array, required: true },
  mobile: Boolean,
  expanded: Boolean,
  badge: { type: Function, required: true }
})
const emit = defineEmits(['expand', 'navigate'])
const route = useRoute()
const router = useRouter()
// 动态路由首次注册时，当前路由仍是起始页，先按地址栏定位模块。
const currentPath = computed(() =>
  route.matched.length ? route.path : router.options.history.location.split(/[?#]/)[0]
)
const split = computed(() => !props.mobile && prefs.layout === 'double')
const logoFailed = ref(false)
watch(
  () => config.logo,
  () => {
    logoFailed.value = false
  }
)
const sidebarEntries = computed(() => props.entries.map(groupLogEntries))
const roots = computed(() => sidebarEntries.value.filter((entry) => !entry.hidden && entry.path !== '/'))
const selected = ref('')
const groups = computed(() => roots.value.filter((entry) => entry.children.some((child) => !child.hidden)))
const active = computed(() => groups.value.find((entry) => entry.path === selected.value))
const compact = computed(() => split.value && (!props.expanded || !active.value))
defineExpose({ hasGroup: computed(() => !!active.value) })
const rail = ref(null)

function containsRoute(entry) {
  return entry.path === currentPath.value || entry.children.some(containsRoute)
}

watch(
  [currentPath, roots, split, () => route.fullPath],
  () => {
    const match = roots.value.find(containsRoute)
    selected.value = groups.value.includes(match) ? match.path : ''
  },
  { immediate: true }
)

watch(
  [active, split, () => route.path],
  () => {
    const target =
      rail.value?.querySelector('[aria-pressed="true"]') || rail.value?.querySelector('[aria-current="page"]')
    target?.scrollIntoView({ block: 'nearest' })
  },
  { flush: 'post' }
)

function selectGroup(entry) {
  selected.value = entry.path
  emit('expand')
}
</script>

<style scoped>
.split {
  width: 246px;
  --rail-width: 68px;
  --rail-bg: #192c43;
}
.split.compact {
  width: var(--rail-width);
}
.split .brand {
  padding-inline: 18px;
  gap: 18px;
}
.columns {
  display: flex;
  min-height: 0;
  flex: 1;
}
.rail {
  width: var(--rail-width);
  flex: none;
  overflow-y: auto;
  scrollbar-width: none;
  background: var(--rail-bg);
  padding: 6px;
  box-sizing: border-box;
  overscroll-behavior: contain;
}
.rail::-webkit-scrollbar {
  display: none;
}
.rail .module {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  box-sizing: border-box;
  width: 100%;
  min-height: 60px;
  margin: 3px 0;
  padding: 6px 2px;
  font: inherit;
  font-size: 12px;
  line-height: 1.3;
  color: inherit;
  background: none;
  border: 0;
  border-radius: 8px;
  cursor: pointer;
}
.module span {
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.module :deep(.menu-icon) {
  width: 19px;
  height: 19px;
}
.module:hover {
  background: #ffffff0d;
}
.module[aria-disabled] {
  opacity: 0.55;
  cursor: default;
}
.rail .module[aria-pressed='true'],
.rail .module.chosen {
  background: #ffffff17;
  color: #fff;
  box-shadow: inset 3px 0 #91bfff;
}
.module:focus-visible {
  outline: 2px solid #a6caff;
  outline-offset: 1px;
}
.submenu {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
}
.submenu strong {
  padding: 18px 16px 12px;
  font-size: 14px;
  overflow-wrap: anywhere;
}
.submenu :deep(li > :is(a, button, span)) {
  gap: 8px;
  padding-left: max(12px, calc(var(--indent) - 4px));
  overflow-wrap: anywhere;
}
:global(html.dark .sidebar.split) {
  --rail-bg: #22272e;
}
@media (max-width: 1000px) {
  .split:not(.compact) {
    width: 224px;
  }
}
</style>
