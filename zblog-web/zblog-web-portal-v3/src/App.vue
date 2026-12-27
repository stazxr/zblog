<script setup>
import XiaoyuAssistant from '../../zblog-web-ai/shared/AssistantHost.vue'
import { useRoute, useRouter } from 'vue-router'
import { computed, onMounted, onBeforeUnmount } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const router = useRouter()
const route = useRoute()
const currentId = computed(() => route.name === 'Article' ? String(route.params.id) : undefined)

const userStore = useUserStore()

let userInfoTimer = null

/**
 * 获取当前登录用户信息
 */
async function getUserInfo() {
  try {
    await userStore.getUserInfo()
  } catch (error) {
    console.error('获取用户信息失败：', error)
  }
}

/**
 * 记录访客信息
 */
async function recordVisitor() {
  try {
    await api.portal.recordVisitor()
  } catch (error) {
    console.error('记录访客信息失败：', error)
  }
}

/**
 * 初始化应用
 */
onMounted(() => {
  getUserInfo().then(() => {
    const path = sessionStorage.getItem('portal:return')
    sessionStorage.removeItem('portal:return')
    if (userStore.authenticated && route.path === '/' && path?.startsWith('/') && !path.startsWith('//')) router.replace(path)
  })

  // 每分钟刷新一次用户登录状态
  userInfoTimer = window.setInterval(getUserInfo, 60000)

  recordVisitor()
})

onBeforeUnmount(() => {
  if (userInfoTimer !== null) {
    window.clearInterval(userInfoTimer)
    userInfoTimer = null
  }
})
</script>

<template>
  <v-app>
    <RouterView />
    <XiaoyuAssistant :key="userStore.user.id || 'guest'" :current-id="currentId" :account="String(userStore.user.id || 'guest')" />
  </v-app>
</template>
