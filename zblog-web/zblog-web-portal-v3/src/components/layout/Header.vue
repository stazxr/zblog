<script setup>
import { ref } from 'vue'
import ThemeToggle from '@/components/layout/ThemeToggle.vue'

const drawer = ref(false)

/**
 * 关闭移动端导航菜单。
 */
function closeDrawer() {
  drawer.value = false
}
</script>

<template>
  <header class="site-header">
    <div class="header-inner">
      <!-- 网站品牌 -->
      <RouterLink class="brand" to="/">
        <span class="brand-mark">
          <v-icon icon="mdi-feather" />
        </span>
        <span>
          <strong>ZBLOG</strong>
          <small>记录生活与热爱</small>
        </span>
      </RouterLink>

      <!-- 桌面端导航 -->
      <nav class="desktop-nav">
        <RouterLink to="/">
          <v-icon icon="mdi-home-variant" />
          首页
        </RouterLink>

        <RouterLink to="/category">
          <v-icon icon="mdi-folder-multiple" />
          分类
        </RouterLink>

        <a href="#latest">
          <v-icon icon="mdi-notebook-edit-outline" />
          随笔
        </a>

        <RouterLink to="/about">
          <v-icon icon="mdi-account-circle-outline" />
          关于
        </RouterLink>
      </nav>

      <!-- 右侧操作区 -->
      <div class="header-actions">
        <ThemeToggle />

        <v-btn
          icon="mdi-magnify"
          variant="text"
          color="inherit"
          aria-label="搜索"
        />

        <v-btn
          icon="mdi-menu"
          variant="text"
          color="inherit"
          class="mobile-menu"
          aria-label="打开菜单"
          @click="drawer = !drawer"
        />
      </div>
    </div>

    <!-- 移动端导航抽屉 -->
    <v-navigation-drawer
      v-model="drawer"
      location="right"
      temporary
      :scrim="true"
    >
      <v-list nav>
        <v-list-item
          to="/"
          prepend-icon="mdi-home-variant"
          title="首页"
          @click="closeDrawer"
        />

        <v-list-item
          to="/category"
          prepend-icon="mdi-folder-multiple"
          title="分类"
          @click="closeDrawer"
        />

        <v-list-item
          to="/about"
          prepend-icon="mdi-account-circle-outline"
          title="关于本站"
          @click="closeDrawer"
        />
      </v-list>
    </v-navigation-drawer>
  </header>
</template>
