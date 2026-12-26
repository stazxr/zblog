<template>
  <section
    v-if="banner.mode !== 'NONE'"
    class="page-banner"
    :class="{ 'home-banner': label === 'home', 'is-full': banner.mode === 'FULL', 'is-mini': banner.mode === 'MINI' }"
    :style="{ '--banner-size': banner.height + 'px', '--mask': banner.opacity }"
  >
    <img
      v-if="banner.images[index]"
      :key="banner.images[index]"
      :src="banner.images[index]"
      alt=""
      fetchpriority="high"
      @error="index++"
    >
    <slot>
      <h1>{{ title }}</h1>
    </slot>
  </section>
  <slot v-else name="plain">
    <h1 class="plain-title">{{ title }}</h1>
  </slot>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useWebsiteStore } from '@/stores/website'
import { resolveBanner } from '@/utils/page'

const props = defineProps({
  label: { type: String, required: true },
  title: { type: String, default: '' },
  cover: { type: String, default: '' }
})
const website = useWebsiteStore()
const index = ref(0)
const banner = computed(() => resolveBanner(website.pages, props.label, props.cover, website.websiteConfig))
watch(banner, () => { index.value = 0 })
</script>

<style scoped>
.page-banner {
  position: relative;
  isolation: isolate;
  display: grid;
  place-items: center;
  min-height: var(--banner-size);
  box-sizing: border-box;
  padding: var(--header-height, 64px) 5% 18px;
  overflow: hidden;
  text-align: center;
  color: white;
  background: linear-gradient(125deg, var(--banner-color, #286574), #65aaa1);
}
.page-banner img, .page-banner::before {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: -2;
}
.page-banner::before {
  content: '';
  z-index: -1;
  background: rgb(5 20 32 / var(--mask));
}
h1 {
  font-size: clamp(26px, 4vw, 42px);
  line-height: 1.35;
  overflow-wrap: anywhere;
  text-shadow: 0 2px 10px #0007;
}
.is-mini h1 { font-size: clamp(22px, 3vw, 30px); }
.plain-title {
  padding: calc(var(--header-height, 64px) + 30px) 5% 0;
  text-align: center;
  text-shadow: none;
}
@media (max-width: 700px) {
  .page-banner { min-height: clamp(140px, calc(var(--banner-size) * .72), 55svh); }
}
.page-banner.is-full { min-height: 100vh; min-height: 100svh; }
</style>
