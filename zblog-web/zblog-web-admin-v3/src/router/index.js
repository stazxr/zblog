import { initConfig } from '@/services/adminConfig'
import { createRouter, createWebHistory } from 'vue-router'
import { buildMenu, registerMenu } from './menu'
import { useSession } from '@/stores/session'
import authApi from '@/api/auth'
const { getSession } = authApi
import { redirectToLogin } from '@/utils/request'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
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
    { path: '/:pathMatch(.*)*', name: 'missing', component: { render: () => null } }
  ]
})

router.beforeEach(async (to) => {
  const session = useSession()
  if (session.user) return
  try {
    const { user, menus, perms, adminConfig } = await getSession()
    if (!user) throw new Error('无法获取管理端会话')
    if (user.passwordExpireTime == null) {
      return redirectToLogin('forceUpdatePass')
    }
    initConfig(adminConfig)
    session.$patch({ user, menus: menus || [], perms: perms || [] })
    registerMenu(router, buildMenu(session.menus, session.perms))
    if (to.name === 'missing' && router.resolve(to.fullPath).name !== 'missing') return to.fullPath
  } catch (error) {
    session.error = error.message
  }
})
export default router
