<script setup>
import { ElButton, ElResult } from 'element-plus'
import 'element-plus/es/components/button/style/css'
import 'element-plus/es/components/result/style/css'
import { useSession } from '@/stores/session'
import { useRoute } from 'vue-router'
import { Fold, Expand, FullScreen, Refresh } from '@element-plus/icons-vue'
import { computed, ref, watch, onBeforeUnmount } from 'vue'
import PageTabs from './PageTabs.vue'
import MenuBranch from './MenuBranch.vue'
import { buildMenu } from '@/router/menu'
import { redirectToLogin } from '@/utils/request'
import { logoutSession } from '@/api/auth'
import settings from '@/settings'
import { MusesMessage } from '@/plugins/muses/message'
import MenuIcon from './MenuIcon.vue'

const session = useSession()
const menu = computed(() => buildMenu(session.menus))
const route = useRoute()
const viewport = window.matchMedia('(max-width:760px)')
const mobile = ref(viewport.matches)
const showMenu = ref(!mobile.value)
const revision = ref(0)
function resize() {
  mobile.value = viewport.matches
  showMenu.value = !mobile.value
}
function closeMobile() {
  if (mobile.value) showMenu.value = false
}
watch(() => route.fullPath, closeMobile)
viewport.addEventListener('change',resize)
onBeforeUnmount(() => viewport.removeEventListener('change',resize))
function fullscreen() {
  if (document.fullscreenElement) document.exitFullscreen()
  else document.documentElement.requestFullscreen()
}
const reload = () => location.reload()
const leaving = ref(false)
async function logout() {
  leaving.value = true
  try {
    await logoutSession()
    session.$reset()
    redirectToLogin()
  } catch (error) {
    MusesMessage.error(error.message)
  } finally {
    leaving.value = false
  }
}
</script>

<template>
  <el-result v-if="session.error" icon="warning" title="暂时无法进入后台" :sub-title="session.error">
    <template #extra><el-button @click="reload">重试</el-button></template>
  </el-result>
  <template v-else-if="session.user">
    <div class="workspace" @keydown.esc="closeMobile">
      <button v-if="mobile && showMenu" class="scrim" aria-label="关闭菜单" @click="closeMobile" />
      <aside v-show="showMenu" class="sidebar" @click="$event.target.closest('a') && closeMobile()">
        <RouterLink class="brand" to="/"><img src="../assets/images/sidebar-logo.png" alt="">{{ settings.title }}</RouterLink>
        <RouterLink class="home" to="/"><MenuIcon name="icon-home" />首页</RouterLink>
        <MenuBranch :entries="menu" />
      </aside>
      <main :inert="mobile && showMenu">
        <header class="topbar">
          <button :aria-expanded="showMenu" aria-label="切换菜单" @click="showMenu = !showMenu"><Fold v-if="showMenu"/><Expand v-else /></button>
          <strong v-if="mobile">{{ route.meta.trail?.at(-1) || '首页' }}</strong>
          <RouterLink v-else to="/">首页</RouterLink>
          <span v-for="(part,i) in route.meta.trail" :key="i" class="crumb">{{ part }}</span>
          <div class="tools">
            <button title="刷新页面" @click="reload"><Refresh /></button>
            <button title="切换全屏" @click="fullscreen"><FullScreen /></button>
            <RouterLink class="profile-link" to="/user/center" aria-label="个人中心" title="个人中心">
              <img v-if="session.user.headImgUrl" class="avatar" :src="session.user.headImgUrl" alt="">
              <span v-else class="avatar">{{ session.user.username?.slice(0,1).toUpperCase() }}</span>
              <span v-if="!mobile">{{ session.user.nickname || session.user.username }}</span>
            </RouterLink>
            <ElButton link :loading="leaving" @click="logout">退出登录</ElButton>
          </div>
        </header>
        <PageTabs @refresh="revision++" />
      <section v-if="$route.name === 'home'">
        <h1>欢迎回来，{{ session.user.nickname || session.user.username }}</h1>
        <p>当前账号有 {{ session.menus.length }} 个顶层菜单，{{ session.perms.length }} 项权限。</p>
      </section>
      <section v-else-if="$route.name === 'missing'"><h1>页面不可用</h1><RouterLink to="/">返回工作台</RouterLink></section>
      <RouterView v-else :key="revision + ':' + route.fullPath" />
    </main>
    </div>
  </template>
</template>

<style>
body { margin:0; color:#303b4b; font:14px/1.5 var(--admin-font) }
:root { --admin-font:"Helvetica Neue",Helvetica,"PingFang SC","Hiragino Sans GB","Microsoft YaHei","Noto Sans CJK SC",Arial,sans-serif; --el-font-family:var(--admin-font) }
button,input,textarea,select { font-family:inherit }
body .search-form { --el-font-size-base:13px; --el-text-color-placeholder:#919bad }
.search-form .el-input__inner,.search-form .el-select__wrapper { font-size:13px; font-weight:400 }
.search-form .el-input__wrapper,.search-form .el-select__wrapper { padding-inline:12px }
.search-form .el-button:not(.is-link),.actions .el-button { font-size:12px; font-weight:600; letter-spacing:.04em }
.search-form .el-button + .el-button,.actions .el-button + .el-button { margin-left:6px }
.el-pagination.el-pagination { --el-pagination-font-size:13px; font-size:13px }
.el-pagination .el-select__wrapper,.el-pagination .el-pagination__total { font-size:13px }
@media(max-width:760px) {
  .search-form .el-input__inner,.search-form .el-select__wrapper { font-size:14px }
}
.workspace { display:flex; height:100dvh }
.sidebar { scrollbar-color:#51647a transparent; background:#304156; color:#dae5f1; width:224px; flex:none; overflow:auto; scrollbar-width:thin }
.workspace a { color:inherit; text-decoration:none }
.brand,.home,.topbar,.tools,.tabs,.tabs div { display:flex; align-items:center }
.brand { justify-content:center; gap:10px; height:54px; color:white!important; font-weight:600; font-size:16px }
.brand img { width:34px; height:34px }
.home { padding:15px 20px; gap:14px }
.home svg,.topbar button svg { width:18px }
.home.router-link-exact-active { background:#26374c; color:#65d5ad }
.workspace main { flex:1; min-width:0; overflow:auto }
.topbar { height:50px; padding:0 16px; border-bottom:1px solid #eef1f5 }
.topbar button:not(.el-button),.tabs button { background:none; cursor:pointer; color:inherit; border:0; display:flex; padding:5px }
.topbar > button { margin-right:14px }
.crumb { color:#718299 }
.crumb::before { content:'/'; margin:0 10px; color:#b2bfce }
.tools { margin-left:auto; gap:10px }
.profile-link { display:flex; align-items:center; gap:8px }
.profile-link img { height:30px; object-fit:cover }
.avatar { background:#d9f1e9; color:#146a56; width:30px; text-align:center; line-height:30px; border-radius:50%; font-weight:bold }
.tabs { gap:6px; padding:5px 16px; box-shadow:0 2px 5px #27364a20; overflow:auto }
.tabs div { border:1px solid #dce3ec; font-size:12px; white-space:nowrap }
.tabs a { padding:3px 9px }
.tabs .active { background:#39b985; border-color:#39b985; color:white }
.tabs .active a::before { content:''; display:inline-block; width:7px; height:7px; border-radius:50%; background:white; margin-right:6px }
.workspace main > section { padding:20px 16px }
@media(max-width:760px) {
  .sidebar { position:fixed; inset:0 auto 0 0; z-index:2002; width:min(82vw,300px); overscroll-behavior:contain; padding-bottom:env(safe-area-inset-bottom) }
  .scrim { position:fixed; inset:0; z-index:2001; background:#0d203966; border:0; touch-action:none }
  .workspace main[inert] { overflow:hidden }
  .topbar { position:sticky; top:0; z-index:20; background:white; padding:0 10px }
  .topbar > button { width:40px; height:40px; align-items:center; margin-right:0 }
  .workspace .search-form .el-form-item { width:100%!important; padding:0!important; margin-bottom:9px }
  .workspace .search-form .el-date-editor { width:100% }
  .workspace .el-pagination { flex-wrap:wrap; gap:4px; justify-content:center; white-space:normal }
  .workspace .el-pagination .el-pagination__sizes { margin-left:0 }
  .workspace .el-pagination .el-pager { flex-wrap:wrap }
  .workspace main > section { min-width:0 }
  .workspace .el-table .cell { padding-inline:7px }
  .crumb,.tools > button[title] { display:none!important }
  .workspace main > section { padding:14px 10px }
}
</style>
