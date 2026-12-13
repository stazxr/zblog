import { createRouter, createWebHistory } from 'vue-router'
import { defineComponent, h } from 'vue'
import DefaultLayout from '@/layouts/DefaultLayout.vue'

/**
 * 尚未开发页面的统一占位组件。
 *
 * 后续对应页面开发完成后，直接替换为实际页面组件即可。
 */
const PlaceholderView = defineComponent({
  name: 'PlaceholderView',

  setup(props, { attrs }) {
    return () => h(
      'div',
      {
        class: 'page-shell placeholder-page',
        ...attrs
      },
      [
        h('div', { class: 'placeholder-content' }, [
          h('h1', '页面建设中'),
          h('p', '该页面正在开发中，敬请期待。')
        ])
      ]
    )
  }
})

/**
 * 创建预留页面路由。
 *
 * @param {string} path 路由路径
 * @param {string} name 路由名称
 * @param {string} title 页面标题
 */
function createPlaceholderRoute(path, name, title) {
  return {
    path,
    name,
    component: PlaceholderView,
    meta: {
      title
    }
  }
}

const routes = [
  {
    path: '/',
    component: DefaultLayout,
    children: [
      // =========================
      // 首页
      // =========================

      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/Home.vue'),
        meta: {
          title: '博客'
        }
      },

      createPlaceholderRoute('explore', 'Explore', '探索'),

      createPlaceholderRoute('column', 'Column', '专栏'),

      createPlaceholderRoute('home', 'PersonalHome', '家'),

      // =========================
      // 文章
      // =========================

      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/Category.vue'),
        meta: {
          title: '分类'
        }
      },

      createPlaceholderRoute('tag', 'Tag', '标签'),

      createPlaceholderRoute('archive', 'Archive', '归档'),

      // 文章详情
      {
        path: 'article/:id',
        name: 'Article',
        component: () => import('@/views/Article.vue'),
        meta: {
          title: '文章详情'
        }
      },

      // =========================
      // 生活
      // =========================

      createPlaceholderRoute('album', 'Album', '相册'),

      createPlaceholderRoute('notes', 'Notes', '随笔'),

      // =========================
      // 工具
      // =========================

      createPlaceholderRoute('treasure', 'Treasure', '藏宝阁'),

      // =========================
      // 社交
      // =========================

      createPlaceholderRoute('links', 'Links', '友链'),

      createPlaceholderRoute('message', 'Message', '留言'),

      createPlaceholderRoute('feedback', 'Feedback', '反馈'),

      // =========================
      // 关于
      // =========================

      {
        path: 'about',
        name: 'About',
        component: () => import('@/views/About.vue'),
        meta: {
          title: '关于本站'
        }
      },

      createPlaceholderRoute('changelog', 'Changelog', '版本'),

      createPlaceholderRoute('statistics', 'Statistics', '统计'),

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
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,

  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }

    return {
      top: 0
    }
  }
})

export default router
