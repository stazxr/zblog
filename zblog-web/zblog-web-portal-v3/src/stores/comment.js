import { ref } from 'vue'
import { defineStore } from 'pinia'
import api from '@/api'

/**
 * 评论状态管理。
 */
export const useCommentStore = defineStore('comment', () => {
  // =========================
  // State
  // =========================

  // 表情包列表
  const emojiList = ref([])

  // 表情包加载状态
  const emojiLoading = ref(false)

  // 表情包请求任务
  let emojiPromise = null

  // =========================
  // Actions
  // =========================

  /**
   * 加载评论表情包。
   *
   * @returns {Promise<Array>} 表情包列表
   */
  function initEmoji() {
    if (emojiPromise) {
      return emojiPromise
    }

    emojiLoading.value = true

    emojiPromise = api.portal.queryCommentImageList()
      .then((res) => {
        emojiList.value = res.data || []
        return emojiList.value
      })
      .finally(() => {
        emojiLoading.value = false
        emojiPromise = null
      })

    return emojiPromise
  }

  /**
   * 设置表情包。
   *
   * @param {Array} list 表情包列表
   */
  function setEmojiList(list) {
    emojiList.value = Array.isArray(list) ? list : []
  }

  return {
    emojiList,
    emojiLoading,
    initEmoji,
    setEmojiList
  }
})
