<template>
  <section
    class="home-banner"
    :class="{
      'home-banner--full': displayMode === 'FULL',
      'home-banner--banner': displayMode === 'BANNER'
    }"
    :style="homeBackground"
  >
    <!-- 背景遮罩 -->
    <div class="home-overlay" />

    <!-- 内容 -->
    <div class="home-content">
      <h1 class="home-title">
        {{ websiteName }}
      </h1>

      <!-- 今日诗词 -->
      <div class="home-poem">
        <p class="home-subtitle">
          {{ typedText }}
          <span v-if="typing" class="typing-caret">|</span>
        </p>

        <p v-if="poemAuthor" class="home-poem-author">
          {{ poemAuthor }}
        </p>
      </div>

      <!-- 向下浏览 -->
      <a class="scroll-cue" href="#latest" aria-label="向下浏览">
        <v-icon icon="mdi-chevron-down" />
      </a>
    </div>

    <!-- 底部波浪装饰 -->
    <div class="home-bottom-wave" aria-hidden="true">
      <svg viewBox="0 0 1440 100" preserveAspectRatio="none">
        <path
          d="M0,45 C240,100 480,10 720,45 C960,80 1200,10 1440,45 L1440,100 L0,100 Z"
        />
      </svg>
    </div>
  </section>
</template>

<script setup>
import {
  computed,
  getCurrentInstance,
  onBeforeUnmount,
  onMounted,
  ref
} from 'vue'

import { useWebsiteStore } from '@/stores/website'

const websiteStore = useWebsiteStore()
const instance = getCurrentInstance()

/**
 * 今日诗词 SDK 地址
 */
const JINRISHICI_SDK_URL = 'https://sdk.jinrishici.com/v2/browser/jinrishici.js'

/**
 * 备用诗句
 */
const FALLBACK_POEM = '且将新火试新茶，诗酒趁年华。'

/**
 * 页面配置
 *
 * 由 main.js 注册的全局 $page 方法获取随机封面。
 */
const pageConfig = ref({})

/**
 * 首页展示模式
 */
const displayMode = computed(() => {
  return pageConfig.value.displayMode || 'BANNER'
})

/**
 * 首页背景图片
 */
const homeBackground = computed(() => {
  const cover = String(pageConfig.value.pageCover || '').trim()
  if (!cover) {
    return {}
  }

  return {
    backgroundImage: `url("${cover}")`
  }
})

/**
 * 网站配置
 */
const websiteConfig = computed(() => websiteStore.websiteConfig || {})

/**
 * 网站名称
 */
const websiteName = computed(() => {
  return String(websiteConfig.value.websiteName || '').trim()
})

/**
 * 今日诗词内容
 */
const poemText = ref('')

/**
 * 诗词出处
 */
const poemAuthor = ref('')

/**
 * 打字动画显示内容
 */
const typedText = ref('')

/**
 * 是否正在打字
 */
const typing = ref(false)

let timer = null
let charIndex = 0

/**
 * 加载今日诗词 SDK
 *
 * @returns {Promise<void>}
 */
function loadJinrishiciSdk() {
  if (window.jinrishici) {
    return Promise.resolve()
  }

  return new Promise((resolve, reject) => {
    const existingScript = document.getElementById('jinrishici-sdk')

    if (existingScript) {
      existingScript.addEventListener('load', resolve, { once: true })
      existingScript.addEventListener('error', reject, { once: true })
      return
    }

    const script = document.createElement('script')

    script.id = 'jinrishici-sdk'
    script.src = JINRISHICI_SDK_URL
    script.encode = 'utf-8'
    script.async = true

    script.onload = resolve
    script.onerror = () => {
      reject(new Error('今日诗词 SDK 加载失败'))
    }

    document.head.appendChild(script)
  })
}

/**
 * 获取今日诗词
 *
 * @returns {Promise<Object>} 诗词信息
 */
async function fetchTodayPoem() {
  await loadJinrishiciSdk()

  const jinrishici = window.jinrishici
  if (!jinrishici || typeof jinrishici.load !== 'function') {
    throw new Error('今日诗词 SDK 初始化失败')
  }

  return new Promise((resolve, reject) => {
    const timeout = window.setTimeout(() => {
      reject(new Error('今日诗词请求超时'))
    }, 12000)

    jinrishici.load(
      (result) => {
        window.clearTimeout(timeout)
        if (result?.status === 'success' && result.data?.content) {
          resolve(result.data)
        } else {
          reject(new Error('今日诗词数据格式异常'))
        }
      },
      (error) => {
        window.clearTimeout(timeout)
        reject(error || new Error('今日诗词请求失败'))
      }
    )
  })
}

/**
 * 设置诗词信息
 *
 * @param {Object} data 诗词数据
 */
function setPoem(data) {
  poemText.value = String(data.content || FALLBACK_POEM)

  const origin = data.origin || {}
  if (origin.author || origin.title) {
    const dynasty = origin.dynasty ? `${origin.dynasty} · ` : ''
    const author = origin.author || ''
    const title = origin.title ? `《${origin.title}》` : ''
    poemAuthor.value = `—— ${dynasty}${author}${title}`
  } else {
    poemAuthor.value = ''
  }
}

/**
 * 启动打字动画
 */
function startTyping() {
  const text = poemText.value
  if (!text) {
    return
  }

  const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  if (reducedMotion) {
    typedText.value = text
    typing.value = false
    return
  }

  typedText.value = ''
  charIndex = 0
  typing.value = true

  function tick() {
    charIndex += 1
    typedText.value = text.slice(0, charIndex)
    if (charIndex >= text.length) {
      typing.value = false
      timer = null
      return
    }

    timer = window.setTimeout(tick, 85)
  }

  timer = window.setTimeout(tick, 500)
}

/**
 * 初始化首页 Banner
 */
async function initBanner() {
  // 获取首页随机封面配置
  const getPage = instance?.appContext.config.globalProperties.$page
  if (typeof getPage === 'function') {
    pageConfig.value = getPage(websiteStore.pages, 'home') || {}
  }

  // 获取今日诗词
  try {
    const data = await fetchTodayPoem()
    setPoem(data)
  } catch (error) {
    console.warn('[HomeBanner] 今日诗词加载失败：', error)

    // 接口异常时使用备用诗句
    setPoem({
      content: FALLBACK_POEM
    })
  }

  // 播放打字动画
  startTyping()
}

onMounted(() => {
  initBanner()
})

onBeforeUnmount(() => {
  if (timer !== null) {
    window.clearTimeout(timer)
    timer = null
  }
})
</script>
