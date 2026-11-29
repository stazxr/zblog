import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import api from '@/api'

/**
 * 用户状态管理
 */
export const useUserStore = defineStore('user', () => {
  // =========================
  // State
  // =========================

  // 是否登录
  const authenticated = ref(false)

  // 用户信息
  const user = ref({
    id: null,
    nickname: null,
    avatar: null,
    gender: null,
    intro: null,
    webSite: null,
    email: null
  })

  // 三方登录跳转地址
  const loginUrl = ref('')

  // 用户点赞记录
  const commentLikeSet = ref([])
  const articleLikeSet = ref([])
  const talkLikeSet = ref([])

  // =========================
  // Getters
  // =========================

  const isAuthenticated = computed(() => authenticated.value)

  // =========================
  // Actions
  // =========================

  /**
   * 获取当前登录用户信息
   */
  async function getUserInfo() {
    try {
      const res = await api.portal.webLoginId()
      setUserInfo(res.data)
      return res.data
    } catch (error) {
      // 获取失败时不直接清空已有状态，
      // 避免临时网络错误导致用户界面闪烁。
      throw error
    }
  }

  /**
   * 设置用户信息
   */
  function setUserInfo(loginUser) {
    const loginInfo = loginUser?.user

    authenticated.value = !!(loginUser && loginUser.authenticated)

    if (!loginInfo || !authenticated.value) {
      clearUserInfo()
      return
    }

    user.value = {
      id: loginInfo.id ?? null,
      nickname: loginInfo.nickname ?? null,
      avatar: loginInfo.avatar ?? null,
      gender: loginInfo.gender ?? null,
      intro: loginInfo.signature ?? null,
      webSite: loginInfo.webSite ?? null,
      email: loginInfo.email ?? null
    }
  }

  /**
   * 清空用户信息
   */
  function clearUserInfo() {
    authenticated.value = false

    user.value = {
      id: null,
      nickname: null,
      avatar: null,
      gender: null,
      intro: null,
      webSite: null,
      email: null
    }
  }

  /**
   * 登录成功后更新用户点赞记录
   */
  function setUserLikes(data = {}) {
    commentLikeSet.value = data.commentLikeSet || []
    articleLikeSet.value = data.articleLikeSet || []
    talkLikeSet.value = data.talkLikeSet || []
  }

  /**
   * 登录成功
   */
  function login(data = {}) {
    setUserLikes(data)
  }

  /**
   * 用户退出登录
   */
  function logout() {
    clearUserInfo()

    commentLikeSet.value = []
    articleLikeSet.value = []
    talkLikeSet.value = []

    loginUrl.value = ''
  }

  /**
   * 保存三方登录跳转地址
   */
  function saveLoginUrl(url) {
    loginUrl.value = url || ''
  }

  /**
   * 切换点赞状态
   */
  function toggleLike(list, id) {
    const index = list.indexOf(id)

    if (index !== -1) {
      list.splice(index, 1)
    } else {
      list.push(id)
    }
  }

  /**
   * 点赞评论
   */
  function commentLike(commentId) {
    toggleLike(commentLikeSet.value, commentId)
  }

  /**
   * 点赞文章
   */
  function articleLike(articleId) {
    toggleLike(articleLikeSet.value, articleId)
  }

  /**
   * 点赞说说
   */
  function talkLike(talkId) {
    toggleLike(talkLikeSet.value, talkId)
  }

  return {
    authenticated,
    isAuthenticated,
    user,
    loginUrl,
    commentLikeSet,
    articleLikeSet,
    talkLikeSet,
    getUserInfo,
    setUserInfo,
    clearUserInfo,
    setUserLikes,
    login,
    logout,
    saveLoginUrl,
    commentLike,
    articleLike,
    talkLike
  }
})
