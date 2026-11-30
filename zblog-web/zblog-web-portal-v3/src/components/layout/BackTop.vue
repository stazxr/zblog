<template>
  <v-btn
    v-if="visible"
    class="floating-action-button back-top-button"
    icon="mdi-chevron-up"
    variant="text"
    size="large"
    aria-label="回到顶部"
    title="回到顶部"
    @click="scrollToTop"
  />
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'

const visible = ref(false)

/**
 * 监听页面滚动，控制按钮显示状态。
 */
function handleScroll() {
  visible.value = window.scrollY > 300
}

/**
 * 平滑回到页面顶部。
 */
function scrollToTop() {
  window.scrollTo({
    top: 0,
    behavior: 'smooth'
  })
}

onMounted(() => {
  handleScroll()
  window.addEventListener('scroll', handleScroll, { passive: true })
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.back-top-button {
  color: inherit;
}
</style>
