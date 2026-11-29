import { ref } from 'vue'
import { defineStore } from 'pinia'
import api from '@/api'

/**
 * 评论状态管理
 */
export const useCommentStore = defineStore('comment', () => {
  // =========================
  // State
  // =========================

  // 表情包列表
  const emojiList = ref([])

  // 表情包加载状态
  const emojiLoading = ref(false)

  // =========================
  // Actions
  // =========================

  /**
   * 加载评论表情包
   */
  async function initEmoji() {
    if (emojiLoading.value) {
      return
    }

    emojiLoading.value = true

    try {
      const res = await api.portal.queryCommentImageList()
      emojiList.value = res.data || []
      return emojiList.value
    } finally {
      emojiLoading.value = false
    }
  }

  /**
   * 设置表情包
   */
  function setEmojiList(list) {
    emojiList.value = list || []
  }

  return {
    emojiList,
    emojiLoading,
    initEmoji,
    setEmojiList
  }
})
