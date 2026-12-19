import { config, initConfig } from '@/services/adminConfig'
import { createRouter, createWebHistory } from 'vue-router'
import { buildMenu, registerMenu } from './menu'
import { useSession } from '@/stores/session'
import authApi from '@/api/auth'
const { getSession } = authApi
import { redirectToLogin } from '@/utils/request'
import { finishNavigation, navigationError, takeReturnPath } from './recovery'
import { watchEffect } from 'vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/dashboard', redirect: '/' },
    { path: '/login', redirect: '/' },
    { path: '/forceUpdatePass', name: 'forceUpdatePass', component: { render: () => null } },
    { path: '/redirect/:path(.*)', redirect: to => {
      const path = '/' + String(to.params.path).replace(/^\/+/, '')
      if (path.startsWith('/redirect/') || /[?#\\]/.test(path)) return '/404'
      return { path, query: to.query, hash: to.hash }
    } },
    { path: '/403', name: 'forbidden', meta: { status: 403 }, component: { render: () => null } },
    { path: '/', name: 'home', component: { render: () => null } },
    {
      path: '/article/publish/success/:articleId',
      name: 'PublishSuccess',
      component: () => import('@/views/admin/content/article/template/publishSuccess.vue'),
      meta: { trail: ['发布完成'] }
    },
    {
      path: '/user/center',
      name: 'UserCenter',
      component: () => import('@/views/admin/components/userCenter/index.vue'),
      meta: { trail: ['个人中心'] }
    },
    {
      path: '/user/search',
      name: 'UserSearch',
      component: () => import('@/views/admin/components/userSearch/index.vue'),
      meta: { trail: ['系统管理', '角色用户'] }
    },
    { path: '/:pathMatch(.*)*', name: 'missing', meta: { status: 404 }, component: { render: () => null } }
  ]
})

let initializing
router.beforeEach(async (to) => {
  document.documentElement.classList.add('admin-navigating')
  if (to.name === 'forceUpdatePass') return redirectToLogin('forceUpdatePass', null)
  const session = useSession()
  if (session.user) return
  try {
    initializing ??= getSession().finally(() => { initializing = null })
    const { user, menus, perms, adminConfig } = await initializing
    if (!user) return redirectToLogin('', to.fullPath)
    if (user.passwordExpireTime == null) {
      return redirectToLogin('forceUpdatePass', to.fullPath)
    }
    if (!session.user) {
      if (!Array.isArray(menus) || (perms != null && !Array.isArray(perms))) throw new Error('菜单或权限数据异常，请联系管理员')
      const entries = buildMenu(menus, perms || [])
      initConfig(adminConfig)
      registerMenu(router, entries)
      session.$patch({ user, menus, perms: perms || [], error: '' })
    }
    const target = takeReturnPath(router)
    if (to.name === 'home' && target) return target
    if (to.name === 'missing' && router.resolve(to.fullPath).name !== 'missing') {
      return { path: to.path, query: to.query, hash: to.hash, replace: true }
    }
  } catch (error) {
    if (error.response?.status === 401) return redirectToLogin('', to.fullPath)
    session.error = error.message || '动态菜单加载失败，请重试'
  }
})
router.afterEach((to, from, failure) => finishNavigation(to, failure))
router.onError((error, to, from) => {
  navigationError(error, to && router.resolve(to.fullPath))
  if (!from?.matched?.length) useSession().error = '页面资源加载失败，请重试或返回工作台'
})
watchEffect(() => {
  const { meta } = router.currentRoute.value
  const page = meta.status || meta.trail?.at(-1) || '首页'
  document.title = [page, config.title, config.subtitle].filter(Boolean).join(' · ')
})
export default router
