import { createRouter, createWebHistory } from 'vue-router'
import DefaultLayout from '@/layouts/DefaultLayout.vue'

const routes = [
  {
    path: '/',
    component: DefaultLayout,
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/Home.vue'),
        meta: {
          title: '首页'
        }
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/Category.vue'),
        meta: {
          title: '分类'
        }
      },
      {
        path: 'about',
        name: 'About',
        component: () => import('@/views/About.vue'),
        meta: {
          title: '关于本站'
        }
      },
      {
        path: 'article/:id',
        name: 'Article',
        component: () => import('@/views/Article.vue'),
        meta: {
          title: '文章详情'
        }
      },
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

    return { top: 0 }
  }
})

export default router
