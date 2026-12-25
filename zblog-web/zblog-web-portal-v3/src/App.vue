<script setup>
import XiaoyuAssistant from '../../zblog-web-ai/shared/AssistantHost.vue'
import { useRoute } from 'vue-router'
import { articles } from '@/data/articles'
import { computed, onMounted, onBeforeUnmount } from 'vue'
import { useUserStore } from '@/stores/user'
import { useCommentStore } from '@/stores/comment'
import api from '@/api'

const route = useRoute()
const currentId = computed(() => {
  if (route?.name !== 'Article') return
  const id = String(route.params.id)
  if (route.query.source === 'blog' || !articles.some(item => String(item.id) === id)) return id
})

const userStore = useUserStore()
const commentStore = useCommentStore()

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
 * 初始化 WebSocket
 */
async function initWebSocket() {
  try {
    await window.$ws?.connect()
  } catch (error) {
    console.error('WebSocket 初始化失败：', error)
  }
}

/**
 * 加载评论表情包
 */
async function loadCommentImage() {
  try {
    await commentStore.initEmoji()
  } catch (error) {
    console.error('评论表情包加载失败：', error)
  }
}

/**
 * 初始化应用
 */
onMounted(() => {
  getUserInfo()

  // 每分钟刷新一次用户登录状态
  userInfoTimer = window.setInterval(getUserInfo, 60000)

  recordVisitor()
  initWebSocket()
  loadCommentImage()
})

onBeforeUnmount(() => {
  if (userInfoTimer !== null) {
    window.clearInterval(userInfoTimer)
    userInfoTimer = null
  }

  // 如果 WebSocket 实例支持断开连接，则在应用销毁时处理
  const stomp = window.$ws?.stomp

  if (stomp) {
    stomp.disconnect()
    console.log('WebSocket 断开连接')
  }
})
</script>

<template>
  <v-app>
    <RouterView />
    <xiaoyu-assistant :current-id="currentId" :key="userStore.user.id || 'guest'" :account="String(userStore.user.id || 'guest')" />
  </v-app>
</template>
