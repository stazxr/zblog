<template>
  <el-result v-if="session.error" icon="warning" title="暂时无法进入后台" :sub-title="session.error">
    <template #extra>
      <div style="display:flex;justify-content:center;align-items:center;gap:12px;flex-wrap:wrap">
        <el-button type="primary" @click="reload">重试</el-button>
        <el-button tag="a" style="margin:0;text-decoration:none" :href="$config.baseUrl">返回工作台</el-button>
      </div>
    </template>
  </el-result>
  <template v-else-if="session.user">
    <assistant-host admin :key="session.user.id" :account="String(session.user.id)" />
    <div class="workspace" :data-size="size" @keydown.esc="closeMobile">
      <button v-if="mobile && showMenu" class="scrim" aria-label="关闭菜单" @click="closeMobile"/>
      <admin-sidebar
        ref="sidebar"
        :entries="navigation"
        :badge="badge"
        :mobile="mobile"
        :expanded="showMenu"
        @expand="showMenu = true"
        @navigate="closeMobile"
      />
      <div class="admin-body" :inert="mobile && showMenu">
        <header class="topbar">
          <button
            v-if="mobile || prefs.layout !== 'double' || sidebar?.hasGroup"
            :aria-expanded="showMenu"
            aria-label="切换菜单"
            @click="showMenu = !showMenu"
          >
            <fold v-if="showMenu"/>
            <expand v-else/>
          </button>
          <strong v-if="mobile">{{ route.meta.trail?.at(-1) || '首页' }}</strong>
          <router-link v-else to="/">首页</router-link>
          <span v-for="(part, i) in route.meta.trail" :key="i" class="crumb">{{ part }}</span>
          <div class="tools">
            <notification-bell :to="pages.find(page => page.viewKey === 'OpsInbox')?.path" />
            <menu-finder
              ref="finder"
              :pages="pages"
              :recent="recentPages"
              :favorites="favoritePages"
              @toggle="toggle"
              @move="move"
              @clear="clearRecent"
              @open="closeMobile"
            />
            <a class="portal-link" title="门户首页" :href="$config.portalUrl" target="_blank" rel="noopener">
              <location-information />
            </a>
            <button title="刷新页面" @click="reload">
              <refresh/>
            </button>
            <button title="切换全屏" @click="fullscreen">
              <full-screen/>
            </button>
            <preference-panel/>
            <el-dropdown trigger="click" @command="$event === 'logout' ? logout() : $router.push('/user/center')">
              <button class="profile-link" aria-label="账户菜单">
                <img v-if="session.user.headImgUrl" class="avatar" :src="session.user.headImgUrl" alt=""/>
                <span v-else class="avatar">{{ session.user.username?.slice(0, 1).toUpperCase() }}</span>
                <arrow-down/>
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item disabled>{{ session.user.nickname || session.user.username }}</el-dropdown-item>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided :disabled="leaving">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </header>
        <page-tabs ref="pageTabs" v-model="tabs"/>
        <el-watermark
          v-if="config.watermark"
          class="admin-watermark"
          aria-hidden="true"
          :content="config.watermarkText || session.user.nickname || session.user.username"
          :font="{ color: 'rgba(128,138,154,.16)', fontSize: 14 }"
        />

        <main ref="content" class="page-content">
          <dashboard
            v-if="$route.name === 'home'"
            :key="activeTab?.revision"
            :menu="menu"
            :recent="recentPages"
            :favorites="favoritePages"
          />
          <route-fallback v-else-if="$route.meta.status" :status="$route.meta.status" :recent="recentPages" @search="finder?.open()" />
          <router-view v-slot="{ Component }">
            <!-- 每个缓存标签独立持有一个实例，关闭或刷新只销毁对应页面 -->
            <keep-alive v-for="tab in cachedTabs" :key="[tab.url, tab.revision].join(':')">
              <component :is="Component" v-if="tab.path === route.path"/>
            </keep-alive>
            <component :is="Component" v-if="!activeTab?.cache" :key="route.fullPath + ':' + activeTab?.revision"/>
          </router-view>
        </main>
        <footer v-if="prefs.footer" class="admin-footer">
          {{ config.copyright.replaceAll('{year}', String(new Date().getFullYear())) }}
          <a href="https://github.com/stazxr/zblog/blob/master/LICENSE" target="_blank" rel="noopener">MIT License</a>
          <template v-if="releaseName">
            <span aria-hidden="true"> · </span>
            <router-link v-if="versionPage" :to="versionPage.path" title="查看版本维护">{{ releaseName }}</router-link>
            <span v-else>{{ releaseName }}</span>
          </template>
          <span v-if="config.icp"> · </span>
          <a v-if="config.icp" href="https://beian.miit.gov.cn/" target="_blank" rel="noopener">{{ config.icp }}</a>
        </footer>
      </div>
    </div>
  </template>
</template>

<script setup>
import AssistantHost from '../../../zblog-web-ai/shared/AssistantHost.vue'
import {config} from '@/services/adminConfig'
import {latestReleaseName, releaseRevision} from '@/services/version'
import {useSession} from '@/stores/session'
import {confirmChanges} from '@/router/pageChanges'
import {useRouter, useRoute} from 'vue-router'
import {Fold, Expand, FullScreen, Refresh, ArrowDown, LocationInformation} from '@element-plus/icons-vue'
import {prefs} from '@/stores/preferences'
import PreferencePanel from './PreferencePanel.vue'
import Dashboard from '@/views/admin/dashboard/index.vue'
import {useTabCache} from './useTabCache'
import PageTabs from './PageTabs.vue'
import MenuFinder from './MenuFinder.vue'
import RouteFallback from './RouteFallback.vue'
import NotificationBell from './NotificationBell.vue'
const finder = ref()
import {useMenuLinks} from './useMenuLinks'
import {useMenuBadges} from './useMenuBadges'
import AdminSidebar from './AdminSidebar.vue'
import authApi from '@/api/auth'

const {getSession} = authApi
import {registerMenu, buildMenu} from '@/router/menu'
import {redirectToLogin} from '@/utils/request'

const {logoutSession} = authApi

defineProps({size: String})

// 递归提取可见的末级页面，供收藏、最近访问和页脚跳转使用
function destinations(nodes) {
  return nodes
    .filter((node) => !node.hidden)
    .flatMap((node) => (node.children.length ? destinations(node.children) : node.component ? [node] : []))
}

const pages = computed(() => destinations(menu.value))
const session = useSession()
const menu = computed(() => buildMenu(session.menus, session.perms))
// 版本号可公开展示，只有菜单中存在版本维护入口时才提供跳转
const versionPage = computed(() => pages.value.find(page => page.name === 'Version'))
const releaseName = ref('')

// 登录、开启页脚或版本保存成功时查询最新发布记录，关闭页脚时清空展示值
watch([() => prefs.footer && session.user?.id, releaseRevision], async ([enabled], previous, onCleanup) => {
  if (!enabled) {
    releaseName.value = ''
    return
  }
  let active = true
  // 上次请求可能晚于新请求返回，监听失效后忽略旧结果
  onCleanup(() => { active = false })
  const name = await latestReleaseName().catch(() => '')
  if (active) releaseName.value = name
}, { immediate: true })

const route = useRoute()
const badge = useMenuBadges(menu, route)
const navigation = menu
const viewport = window.matchMedia('(max-width:760px)')
const mobile = ref(viewport.matches)
// 移动端抽屉独立开关，避免收起抽屉时覆盖桌面端的折叠偏好
const showMenu = computed({
  get: () => (mobile.value ? mobileOpen.value : !prefs.collapsed),
  set: (value) => {
    if (mobile.value) mobileOpen.value = value
    else prefs.collapsed = !value
  }
})
const mobileOpen = ref(false)
// 首页固定在首位。path 标识标签，url 保留查询参数和锚点，revision 用于重建页面实例
const tabs = ref([{path: '/', title: '首页', url: '/', pinned: true, revision: 0}])
const activeTab = computed(() => tabs.value.find((tab) => tab.path === route.path))
const {content, cachedTabs} = useTabCache(tabs, activeTab)
const pageTabs = ref()
const sidebar = ref()
const {favoritePages, recentPages, toggle, move, clearRecent} = useMenuLinks(pages, session, route)
const router = useRouter()
// 按用户隔离当前浏览器标签页内的工作区记录
const storageKey = () => 'admin-tabs:' + session.user.id
let restored = false

// 从当前路由表重新获取标题和缓存策略，跳过已失效或无菜单信息的地址
function resolveTab({url, pinned}) {
  if (typeof url !== 'string' || !/^\/(?!\/)/.test(url)) return
  const {path, meta} = router.resolve(url)
  if (!meta.trail) return
  return {path, url, pinned: !!pinned, title: meta.trail.at(-1), cache: meta.cache, revision: 0}
}

// 等首次导航和动态路由注册完成后再恢复标签，当前地址优先于存储的旧参数
router.isReady().then(() => {
  if (!session.user) return
  const restoredTabs = [tabs.value[0]]
  try {
    for (const saved of prefs.restore ? JSON.parse(sessionStorage.getItem(storageKey()) || '[]') : []) {
      const tab = resolveTab(saved)
      if (!tab || restoredTabs.some((item) => item.path === tab.path)) continue
      if (tab.path === route.path) tab.url = route.fullPath
      restoredTabs.push(tab)
    }
  } catch {
    /* 浏览器禁用存储时仍可使用标签 */
  }
  if (activeTab.value && !restoredTabs.some((tab) => tab.path === route.path)) restoredTabs.push(activeTab.value)
  restored = true
  tabs.value = restoredTabs
}).catch(() => { /* 首次导航失败由 router.onError 提示 */ })
watch(
  // 恢复完成后才允许写回，避免用初始首页覆盖已保存的标签
  [tabs, () => prefs.restore],
  ([items, restore]) => {
    if (!restored || !session.user) return
    try {
      if (!restore) return sessionStorage.removeItem(storageKey())
      sessionStorage.setItem(storageKey(), JSON.stringify(items.slice(1).map(({url, pinned}) => ({url, pinned}))))
    } catch {
      /* 存储不可用 */
    }
  },
  {deep: true}
)

// 权限请求序号用于丢弃过期响应，退出登录时也会递增
let version = 0

/**
 * 同步授权变更，保留仍可访问的标签和未受影响的缓存实例
 *
 * 当前页面失去访问权限时返回首页，用户取消确认时保留现有工作区
 */
async function refreshAccess() {
  const current = ++version
  try {
    const {user, menus, perms} = await getSession()
    if (current !== version || !session.user) return
    if (!user || user.id !== session.user.id || !Array.isArray(menus)) throw new Error()
    const next = buildMenu(menus, perms || [])
    const pagesByPath = new Map()

    // 隐藏页面也可能通过站内链接打开，权限检查要遍历完整菜单树
    function collect(entry) {
      if (entry.component) pagesByPath.set(entry.path, entry)
      entry.children.forEach(collect)
    }

    next.forEach(collect)
    // 路由被移除、组件被替换或缓存策略改变时，先确认受影响页面的未保存编辑
    const affected = tabs.value.filter((tab) => {
      const {view, cache} = router.resolve(tab.url).meta
      const entry = pagesByPath.get(tab.path)
      return view && (entry?.component !== view || entry.cache !== cache)
    })
    if (!(await confirmChanges(affected.map((tab) => tab.path)))) {
      MusesMessage.warning('权限已保存，请保存页面修改后重新加载后台')
      return
    }
    if (current !== version || !session.user) return
    // 确认期间可能再次刷新权限，只有最新请求可以替换路由并重建受影响的标签
    registerMenu(router, next)
    session.$patch((state) => {
      state.user = user
      state.menus = menus
      state.perms = perms || []
    })
    tabs.value = [
      tabs.value[0],
      ...tabs.value.slice(1).flatMap((tab) => {
        const updated = resolveTab(tab)
        return updated ? [{...updated, revision: tab.revision + Number(affected.includes(tab))}] : []
      })
    ]
    if (route.meta.view) await router.replace(activeTab.value?.url || '/')
  } catch {
    MusesMessage.warning('操作已保存，权限同步失败，请重新加载后台')
  }
}

// 授权页面保存后通过注入的回调刷新当前会话，无需重新登录
provide('refreshAccess', refreshAccess)
watch(
  // 同一路径只更新完整地址，首次访问有面包屑的页面时新增标签
  () => route.fullPath,
  (url) => {
    if (activeTab.value) activeTab.value.url = url
    else if (route.meta.trail)
      tabs.value.push({
        path: route.path,
        url,
        title: route.meta.trail.at(-1),
        cache: route.meta.cache,
        revision: 0
      })
  },
  {immediate: true}
)

// 离开非缓存页面会销毁实例，需要先检查未保存的内容
const removeGuard = router.beforeEach((to, from) => {
  const paths = from.meta.cache ? [] : [from.path]
  // 同一标签打开另一篇文章时，即使原编辑页在后台也要确认
  const target = tabs.value.find((tab) => tab.path === to.path)
  if (target?.cache && target.url !== to.fullPath) paths.push(target.path)
  return confirmChanges(paths)
})
onBeforeUnmount(removeGuard)

// 跨过窄屏断点时关闭抽屉，保留桌面端侧栏偏好
function resize() {
  mobile.value = viewport.matches
  mobileOpen.value = false
}

function closeMobile() {
  if (mobile.value) showMenu.value = false
}

watch(() => route.fullPath, closeMobile)
viewport.addEventListener('change', resize)
onBeforeUnmount(() => viewport.removeEventListener('change', resize))

function fullscreen() {
  if (document.fullscreenElement) document.exitFullscreen()
  else document.documentElement.requestFullscreen()
}

// 会话初始化失败时重载整个应用，正常情况下只刷新活动标签
function reload() {
  if (session.error) return window.location.reload()
  return pageTabs.value?.refresh()
}

const leaving = ref(false)

// 服务端退出成功后清理当前用户的最近访问和标签，再重置会话
async function logout() {
  leaving.value = true
  try {
    await logoutSession()
    version++
    try {
      sessionStorage.removeItem('admin-recent:' + session.user.id)
      sessionStorage.removeItem(storageKey())
    } catch {
      /* 存储不可用 */
    }
    session.$reset()
    redirectToLogin('', null)
  } catch (error) {
    MusesMessage.error(error.message)
  } finally {
    leaving.value = false
  }
}
</script>
