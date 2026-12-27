<script setup>
import { useWebsiteStore } from '@/stores/website'
import { useUserStore } from '@/stores/user'
import { useTheme } from 'vuetify'
import { computed, ref, watch } from 'vue'
import { signIn } from '@/utils/login'
import portal from '@/api/portal'
import { useRoute, useRouter } from 'vue-router'
import Header from '@/components/layout/Header.vue'
import Footer from '@/components/layout/Footer.vue'
import BackTop from '@/components/layout/BackTop.vue'
import ThemeToggle from '@/components/layout/ThemeToggle.vue'

const route = useRoute()
const router = useRouter()
const notice = ref('')
async function signOut() {
  try {
    await portal.logout()
    user.logout()
    await router.push('/')
  } catch (e) {
    notice.value = e.message || '退出失败'
  }
}

const website = useWebsiteStore()
const user = useUserStore()
const theme = useTheme()
const colors = Object.entries(theme.themes.value).map(([name, item]) => [name, item.colors.primary])
const accent = computed(() => {
  const color = Object.values(website.pages).find(rows => rows?.[0]?.themeColor)?.[0].themeColor
  return /^#[0-9a-f]{6}$/i.test(color) ? color : null
})

// 明暗模式共享主题色，退出用户主题后恢复各模式原有配色。
watch(accent, color => {
  for (const [name, original] of colors) theme.themes.value[name].colors.primary = color || original
}, { immediate: true })
watch(() => user.user?.id, website.refreshPages)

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

</script>

<template>
  <div class="default-layout" :style="{ '--primary-color': accent, '--banner-color': accent }">
    <Header
      v-if="showHeader"
      @open-login="signIn"
      @open-profile="router.push('/user')"
      @open-my-articles="router.push('/user?shelf=mine')"
      @open-account-settings="router.push('/user?shelf=save')"
      @logout="signOut"
    />
    <v-snackbar :model-value="!!notice" @update:model-value="notice = ''">{{ notice }}</v-snackbar>

    <main class="layout-main">
      <RouterView />
    </main>

    <Footer v-if="showFooter" />

    <div class="floating-actions">
      <BackTop v-if="showBackTop" />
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

.default-layout:not(:has(.page-banner)) :deep(.site-header:not(.site-header--floating)) {
  background: var(--theme-surface, #fff);
  color: var(--theme-text, #263643);
}
</style>
