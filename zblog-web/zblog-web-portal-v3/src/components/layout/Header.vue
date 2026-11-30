<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { storeToRefs } from 'pinia'
import { useUserStore } from '@/stores/user'

const emit = defineEmits([
  'open-login',
  'open-search',
  'open-profile',
  'open-my-articles',
  'open-account-settings',
  'logout'
])

const route = useRoute()
const userStore = useUserStore()
const { authenticated, user } = storeToRefs(userStore)

// =========================================================
// 菜单配置
// =========================================================

const navMenus = [
  {
    title: '首页',
    icon: 'mdi-home-outline',
    children: [
      { title: '博客', icon: 'mdi-notebook-outline', to: '/' },
      { title: '探索', icon: 'mdi-compass-outline', to: '/explore' },
      { title: '搜索', icon: 'mdi-magnify', action: 'search' },
      { title: '专栏', icon: 'mdi-bookshelf', to: '/column' }
    ]
  },
  {
    title: '家',
    icon: 'mdi-home-heart',
    to: '/home'
  },
  {
    title: '文章',
    icon: 'mdi-file-document-outline',
    children: [
      { title: '分类', icon: 'mdi-shape-outline', to: '/category' },
      { title: '标签', icon: 'mdi-tag-outline', to: '/tag' },
      { title: '归档', icon: 'mdi-archive-outline', to: '/archive' }
    ]
  },
  {
    title: '生活',
    icon: 'mdi-flower-outline',
    children: [
      { title: '相册', icon: 'mdi-image-multiple-outline', to: '/album' },
      { title: '随笔', icon: 'mdi-feather', to: '/notes' }
    ]
  },
  {
    title: '工具',
    icon: 'mdi-toolbox-outline',
    children: [
      { title: '藏宝阁', icon: 'mdi-treasure-chest', to: '/treasure' }
    ]
  },
  {
    title: '社交',
    icon: 'mdi-account-group-outline',
    children: [
      { title: '友链', icon: 'mdi-link-variant', to: '/links' },
      { title: '留言', icon: 'mdi-message-text-outline', to: '/message' },
      { title: '反馈', icon: 'mdi-comment-alert-outline', to: '/feedback' }
    ]
  },
  {
    title: '关于',
    icon: 'mdi-information-outline',
    children: [
      { title: '版本', icon: 'mdi-history', to: '/changelog' },
      { title: '统计', icon: 'mdi-chart-box-outline', to: '/statistics' }
    ]
  }
]

// =========================================================
// 用户信息
// =========================================================

const drawer = ref(false)
const userMenu = ref(false)

const userNickname = () => user.value?.nickname || '用户'
const userAvatar = () => user.value?.avatar || ''
const userIntro = () => user.value?.intro || '欢迎来到一隅藏记'

function openLogin() {
  userMenu.value = false
  drawer.value = false
  emit('open-login')
}

function openProfile() {
  userMenu.value = false
  drawer.value = false
  emit('open-profile')
}

function openMyArticles() {
  userMenu.value = false
  drawer.value = false
  emit('open-my-articles')
}

function openAccountSettings() {
  userMenu.value = false
  drawer.value = false
  emit('open-account-settings')
}

function handleLogout() {
  userMenu.value = false
  drawer.value = false
  emit('logout')
}

// =========================================================
// 菜单操作
// =========================================================

/**
 * 判断一级菜单是否包含当前路由。
 *
 * 首页博客使用精确匹配，避免首页菜单在所有页面都处于激活状态。
 */
function isMenuActive(menu) {
  if (!menu.children?.length) {
    return false
  }

  return menu.children.some((child) => {
    if (!child.to) {
      return false
    }

    if (child.to === '/') {
      return route.path === '/'
    }

    return route.path === child.to ||
      route.path.startsWith(`${child.to}/`)
  })
}

/**
 * 处理二级菜单点击。
 */
function handleMenuItem(item) {
  drawer.value = false

  if (item.action === 'search') {
    emit('open-search')
  }
}

function closeDrawer() {
  drawer.value = false
}

/**
 * 处理窗口尺寸变化。
 *
 * 当窗口从移动端切换到桌面端时，自动关闭移动端导航抽屉，
 * 避免桌面导航和移动端抽屉同时显示。
 */
function handleResize() {
  if (window.innerWidth > 1100 && drawer.value) {
    drawer.value = false
  }
}

// =========================================================
// Header 滚动控制
// 向下滚动隐藏，向上滚动显示
// =========================================================

const isVisible = ref(true)
const isScrolled = ref(false)

let lastScrollY = 0
let rafId = null

const SCROLL_THRESHOLD = 6
const TOP_THRESHOLD = 80

watch(drawer, (opened) => {
  if (opened) {
    isVisible.value = true
  } else {
    lastScrollY = window.scrollY
  }
})

function handleScroll() {
  if (rafId !== null) {
    return
  }

  rafId = window.requestAnimationFrame(() => {
    rafId = null

    const currentScrollY = Math.max(window.scrollY, 0)

    if (currentScrollY <= TOP_THRESHOLD) {
      isScrolled.value = false
      isVisible.value = true
      lastScrollY = currentScrollY
      return
    }

    isScrolled.value = true

    if (drawer.value) {
      isVisible.value = true
      lastScrollY = currentScrollY
      return
    }

    const distance = currentScrollY - lastScrollY

    if (Math.abs(distance) < SCROLL_THRESHOLD) {
      return
    }

    isVisible.value = distance <= 0
    lastScrollY = currentScrollY
  })
}

onMounted(() => {
  lastScrollY = window.scrollY
  window.addEventListener('scroll', handleScroll, {
    passive: true
  })

  window.addEventListener('resize', handleResize, {
    passive: true
  })
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
  window.removeEventListener('resize', handleResize)

  if (rafId !== null) {
    window.cancelAnimationFrame(rafId)
  }
})
</script>

<template>
  <header
    class="site-header"
    :class="{
      'site-header--floating': isScrolled,
      'site-header--hidden': !isVisible,
      'site-header--scrolled': isScrolled && isVisible
    }"
  >
    <div class="header-inner">
      <!-- Logo -->
      <RouterLink
        class="brand"
        to="/"
        aria-label="返回博客首页"
        @click="closeDrawer"
      >
        <span class="brand-mark">
          <v-icon icon="mdi-feather" />
        </span>

        <span class="brand-info">
          <strong>ZBLOG</strong>
          <small>记录生活与热爱</small>
        </span>
      </RouterLink>

      <!-- 桌面端导航 -->
      <nav class="desktop-nav" aria-label="主导航">
        <template
          v-for="menu in navMenus"
          :key="menu.title"
        >
          <!-- 有二级菜单 -->
          <v-menu
            v-if="menu.children?.length"
            location="bottom center"
            origin="top center"
            :offset="10"
            transition="slide-y-transition"
            open-on-hover
            open-on-click
            :close-on-content-click="true"
          >
            <template #activator="{ props }">
              <button
                v-bind="props"
                type="button"
                class="desktop-nav-trigger"
                :class="{ 'is-active': isMenuActive(menu) }"
              >
                <span>{{ menu.title }}</span>
              </button>
            </template>

            <v-list
              class="header-dropdown"
              density="comfortable"
            >
              <v-list-item
                v-for="child in menu.children"
                :key="child.title"
                :to="child.to || undefined"
                class="header-dropdown-item"
                @click="handleMenuItem(child)"
              >
                <template
                  v-if="child.icon"
                  #prepend
                >
                  <v-icon
                    :icon="child.icon"
                    size="18"
                  />
                </template>

                <v-list-item-title>
                  {{ child.title }}
                </v-list-item-title>
              </v-list-item>
            </v-list>
          </v-menu>

          <!-- 没有二级菜单 -->
          <RouterLink
            v-else
            class="desktop-nav-link"
            :to="menu.to"
          >
            {{ menu.title }}
          </RouterLink>
        </template>
      </nav>

      <!-- 用户入口 -->
      <div class="header-actions">
        <v-menu
          v-model="userMenu"
          location="bottom end"
          :offset="12"
          :close-on-content-click="true"
        >
          <template #activator="{ props }">
            <button
              v-bind="props"
              type="button"
              class="header-user"
              aria-label="用户菜单"
            >
              <v-avatar
                size="34"
                class="header-user-avatar"
              >
                <v-img
                  v-if="userAvatar()"
                  :src="userAvatar()"
                  alt="用户头像"
                  cover
                />

                <v-icon
                  v-else
                  icon="mdi-account"
                  size="21"
                />
              </v-avatar>
            </button>
          </template>

          <v-card
            class="header-user-menu"
            min-width="220"
          >
            <template v-if="authenticated">
              <div class="user-menu-profile">
                <v-avatar size="42">
                  <v-img
                    v-if="userAvatar()"
                    :src="userAvatar()"
                    alt="用户头像"
                    cover
                  />

                  <v-icon
                    v-else
                    icon="mdi-account"
                  />
                </v-avatar>

                <div class="user-menu-info">
                  <strong>{{ userNickname() }}</strong>
                  <span>{{ userIntro() }}</span>
                </div>
              </div>

              <v-divider />

              <v-list
                nav
                density="comfortable"
                class="py-1"
              >
                <v-list-item
                  prepend-icon="mdi-account-circle-outline"
                  title="个人中心"
                  @click="openProfile"
                />

                <v-list-item
                  prepend-icon="mdi-file-document-outline"
                  title="我的文章"
                  @click="openMyArticles"
                />

                <v-list-item
                  prepend-icon="mdi-cog-outline"
                  title="账号设置"
                  @click="openAccountSettings"
                />
              </v-list>

              <v-divider />

              <v-list
                nav
                density="comfortable"
                class="py-1"
              >
                <v-list-item
                  prepend-icon="mdi-logout"
                  title="退出登录"
                  base-color="error"
                  @click="handleLogout"
                />
              </v-list>
            </template>

            <v-list
              v-else
              nav
              density="comfortable"
              class="py-1"
            >
              <v-list-item
                prepend-icon="mdi-login"
                title="登录"
                @click="openLogin"
              />

              <v-list-item
                prepend-icon="mdi-account-plus-outline"
                title="注册"
                @click="openLogin"
              />
            </v-list>
          </v-card>
        </v-menu>
      </div>

      <!-- 移动端菜单按钮 -->
      <button
        type="button"
        class="mobile-menu"
        aria-label="打开导航菜单"
        :aria-expanded="drawer"
        @click="drawer = !drawer"
      >
        <v-icon
          :icon="drawer ? 'mdi-close' : 'mdi-menu'"
          size="24"
        />
      </button>
    </div>
  </header>

  <!--
    移动端导航抽屉：
    必须放在 header 外部，避免受到 Header transform 的影响。
  -->
  <v-navigation-drawer
    v-model="drawer"
    location="right"
    temporary
    :scrim="true"
    :width="300"
    class="header-mobile-drawer"
  >
    <div class="mobile-drawer">
      <!-- 移动端用户信息 -->
      <div class="mobile-user-section">
        <template v-if="authenticated">
          <v-avatar size="48">
            <v-img
              v-if="userAvatar()"
              :src="userAvatar()"
              alt="用户头像"
              cover
            />

            <v-icon
              v-else
              icon="mdi-account"
            />
          </v-avatar>

          <div class="mobile-user-info">
            <strong>{{ userNickname() }}</strong>
            <span>{{ userIntro() }}</span>
          </div>
        </template>

        <template v-else>
          <v-avatar size="48">
            <v-icon
              icon="mdi-account-outline"
              size="28"
            />
          </v-avatar>

          <div class="mobile-user-info">
            <strong>欢迎来到一隅藏记</strong>

            <button
              type="button"
              class="mobile-login-link"
              @click="openLogin"
            >
              登录 / 注册
            </button>
          </div>
        </template>
      </div>

      <v-divider class="my-2" />

      <!-- 移动端菜单 -->
      <v-list
        nav
        density="comfortable"
        class="mobile-nav-list"
      >
        <template
          v-for="menu in navMenus"
          :key="menu.title"
        >
          <!-- 有二级菜单 -->
          <v-list-group
            v-if="menu.children?.length"
            :value="menu.title"
          >
            <template #activator="{ props }">
              <v-list-item
                v-bind="props"
                :prepend-icon="menu.icon"
                :title="menu.title"
                rounded="lg"
              />
            </template>

            <v-list-item
              v-for="child in menu.children"
              :key="child.title"
              :to="child.to || undefined"
              :prepend-icon="child.icon"
              :title="child.title"
              rounded="lg"
              class="mobile-submenu-item"
              @click="handleMenuItem(child)"
            />
          </v-list-group>

          <!-- 没有二级菜单 -->
          <v-list-item
            v-else
            :to="menu.to"
            :prepend-icon="menu.icon"
            :title="menu.title"
            rounded="lg"
            @click="closeDrawer"
          />
        </template>
      </v-list>

      <!-- 移动端用户操作 -->
      <template v-if="authenticated">
        <v-divider class="my-2" />

        <v-list
          nav
          density="comfortable"
        >
          <v-list-item
            prepend-icon="mdi-account-circle-outline"
            title="个人中心"
            @click="openProfile"
          />

          <v-list-item
            prepend-icon="mdi-file-document-outline"
            title="我的文章"
            @click="openMyArticles"
          />

          <v-list-item
            prepend-icon="mdi-cog-outline"
            title="账号设置"
            @click="openAccountSettings"
          />

          <v-list-item
            prepend-icon="mdi-logout"
            title="退出登录"
            base-color="error"
            @click="handleLogout"
          />
        </v-list>
      </template>
    </div>
  </v-navigation-drawer>
</template>
