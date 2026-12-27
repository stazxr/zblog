import { createRouter, createWebHistory } from 'vue-router'
import { updateMeta, shareMeta } from '@/utils/website'
import { recordVisitorLog } from '@/utils/visitor'
import { useWebsiteStore } from '@/stores/website'
import DefaultLayout from '@/layouts/DefaultLayout.vue'

// 各入口共用分页列表，筛选条件保存在地址栏。
function readingRoute(path, name, title) {
  return { path, name, meta: { title, pageLabel: path }, component: () => import('@/views/category/Category.vue') }
}

const routes = [
  {
    path: '/',
    component: DefaultLayout,
    children: [
      { path: 'barrage', redirect: '/message' },
      { path: '', name: 'Home', component: () => import('@/views/home/Home.vue'), meta: { title: '博客' }},
      readingRoute('articles', 'Articles', '全部文章'),
      readingRoute('category', 'Category', '分类'),
      readingRoute('column', 'Column', '专栏'),
      ...[
        ['releases', '更新日志', 'Releases'],
        ['link', '友人帐', 'Friends'],
        ['message', '留言', 'Guestbook'],
        ['album', '相册', 'Collections'],
        ['journal', '随笔', 'Collections'],
        ['user', '个人中心', 'Reader']
      ].map(([path, title, view]) => ({
        path, name: path, meta: { title, pageLabel: path },
        component: () => import(`@/views/community/${view}.vue`)
      })),
      readingRoute('tag', 'Tag', '标签'),
      readingRoute('archive', 'Archive', '归档'),
      readingRoute('search', 'Search', '搜索'),
      {
        path: 'article/:id',
        name: 'Article',
        component: () => import('@/views/Article.vue'),
        meta: { title: '文章详情' }
      },
      {
        path: 'about',
        name: 'About',
        component: () => import('@/views/About.vue'),
        meta: {
          title: '关于本站'
        }
      },

      // =========================
      // 法律声明
      // =========================

      {
        path: 'copyright',
        name: 'Copyright',
        component: () => import('@/views/legal/Copyright.vue'),
        meta: {
          title: '版权声明'
        }
      },

      {
        path: 'disclaimer',
        name: 'Disclaimer',
        component: () => import('@/views/legal/Disclaimer.vue'),
        meta: {
          title: '免责声明'
        }
      },

      {
        path: 'infringement',
        name: 'Infringement',
        component: () => import('@/views/legal/Infringement.vue'),
        meta: {
          title: '侵权联系'
        }
      },
      { path: ':pathMatch(.*)*', name: 'NotFound', component: () => import('@/views/NotFound.vue'), meta: { title: '页面未找到' }}
    ]
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,

  scrollBehavior(to, from, savedPosition) {
    if (to.path === from.path && to.query.page !== from.query.page && !savedPosition) return false
    if (savedPosition) {
      return savedPosition
    }

    return {
      top: 0
    }
  }
})

router.afterEach((to, from, failure) => {
  if (failure) return
  const config = useWebsiteStore().websiteConfig
  const site = config?.websiteName || '一隅藏记'
  if (to.path === from.path && to.name === 'Article') return
  updateMeta('keywords', config?.websiteKeywords)
  updateMeta('description', config?.websiteDescription)
  document.title = to.name === 'Home' ? config?.websiteTitle || site : to.meta.title + ' · ' + site
  const canonical = new URL(to.path, location.origin)
  for (const key of ['id', 'page', 'categoryId', 'tagId', 'month', 'columnId']) {
    if (typeof to.query[key] === 'string') canonical.searchParams.set(key, to.query[key])
  }
  shareMeta(canonical.pathname + canonical.search, !['user', 'Search', 'NotFound', 'Article'].includes(to.name))
  if (to.name !== 'Article' && to.path !== from.path) recordVisitorLog()
})

export default router
