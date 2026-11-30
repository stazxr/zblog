<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Header from '@/components/layout/Header.vue'
import Footer from '@/components/layout/Footer.vue'
import BackTop from '@/components/layout/BackTop.vue'
import ThemeToggle from '@/components/layout/ThemeToggle.vue'

const route = useRoute()

/**
 * 是否显示顶部导航
 */
const showHeader = computed(() => route.meta.showHeader !== false)

/**
 * 是否显示页脚
 */
const showFooter = computed(() => route.meta.showFooter !== false)

/**
 * 是否显示回到顶部按钮
 */
const showBackTop = computed(() => route.meta.showBackTop !== false)

/**
 * 回到页面顶部
 */
function toTop() {
  window.scrollTo({
    top: 0,
    behavior: 'smooth'
  })
}
</script>

<template>
  <div class="default-layout">
    <Header v-if="showHeader" />

    <main class="layout-main">
      <RouterView />
    </main>

    <Footer v-if="showFooter" />

    <div class="floating-actions">
      <BackTop />
      <ThemeToggle />
    </div>
  </div>
</template>

<style scoped>
.default-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.layout-main {
  flex: 1 0 auto;
  width: 100%;
  min-width: 0;
}

.site-footer {
  flex-shrink: 0;
}
</style>
