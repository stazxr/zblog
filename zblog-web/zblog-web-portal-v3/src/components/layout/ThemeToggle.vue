<script setup>
import { computed } from 'vue'
import { useTheme } from 'vuetify'
import storage from '@/utils/storage'
import { STORAGE_KEYS } from '@/constants/storage'

const theme = useTheme()

/**
 * 当前是否为深色主题
 */
const isDark = computed(() => theme.global.name.value === 'dark')

/**
 * 切换主题
 */
function toggleTheme() {
  const nextTheme = isDark.value ? 'light' : 'dark'

  theme.change(nextTheme)
  storage.set(STORAGE_KEYS.THEME, nextTheme)
}
</script>

<template>
  <button
    class="theme-toggle"
    :class="{ 'is-dark': isDark }"
    type="button"
    :aria-label="isDark ? '切换到浅色主题' : '切换到深色主题'"
    :title="isDark ? '切换到浅色主题' : '切换到深色主题'"
    @click="toggleTheme"
  >
    <svg
      class="theme-scene"
      viewBox="0 0 64 64"
      xmlns="http://www.w3.org/2000/svg"
      aria-hidden="true"
    >
      <!-- 天空 -->
      <circle class="scene-sky" cx="32" cy="32" r="28" />

      <!-- 太阳光芒 -->
      <g class="sun-rays">
        <path
          d="M32 9V14 M32 50V55 M9 32H14 M50 32H55
             M15.7 15.7L19.2 19.2 M44.8 44.8L48.3 48.3
             M48.3 15.7L44.8 19.2 M19.2 44.8L15.7 48.3"
        />
      </g>

      <!-- 太阳 -->
      <circle class="sun" cx="32" cy="32" r="9" />

      <!-- 月亮 -->
      <path
        class="moon"
        d="M43.5 14.5C42.1 16.1 41.2 18.3 41.2 20.7
           C41.2 26.4 45.8 31 51.5 31
           C53 31 54.4 30.7 55.7 30.1
           C54.8 37.7 48.3 43.5 40.5 43.5
           C32.1 43.5 25.3 36.7 25.3 28.3
           C25.3 20.7 30.9 14.3 38.3 13.3
           C40.2 13.1 42 13.5 43.5 14.5Z"
        fill-rule="evenodd"
      />

      <!-- 星星 -->
      <g class="stars">
        <path d="M16 23L17.5 26.5L21 28L17.5 29.5L16 33L14.5 29.5L11 28L14.5 26.5Z" />
        <path d="M47 38L48 40.5L50.5 41.5L48 42.5L47 45L46 42.5L43.5 41.5L46 40.5Z" />
        <circle cx="19" cy="43" r="1.2" />
        <circle cx="48" cy="19" r="1.1" />
      </g>

      <!-- 远处山丘 -->
      <path
        class="hill hill-back"
        d="M4 43C13 35 19 37 27 43
           C35 49 43 38 51 39
           C56 40 60 43 60 43V60H4Z"
      />

      <!-- 近处山丘 -->
      <path
        class="hill hill-front"
        d="M4 49C13 42 22 45 30 49
           C39 54 48 44 60 48V60H4Z"
      />

      <!-- 地平线 -->
      <path class="horizon" d="M7 49H57" />
    </svg>
  </button>
</template>

<style scoped>
.theme-toggle {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  color: var(--theme-text);
  background: transparent;
  cursor: pointer;
  -webkit-tap-highlight-color: transparent;
}

.theme-toggle:hover {
  background: var(--theme-hover-background);
}

.theme-scene {
  display: block;
  width: 38px;
  height: 38px;
  overflow: visible;
}

.scene-sky {
  fill: #e9f5ff;
  transition: fill 0.55s ease;
}

.sun {
  fill: #f5ae48;
  transform-origin: 32px 32px;
  transition:
    transform 0.6s cubic-bezier(0.22, 1, 0.36, 1),
    opacity 0.4s ease;
}

.sun-rays {
  fill: none;
  stroke: #efa943;
  stroke-width: 2.2;
  stroke-linecap: round;
  transform-origin: 32px 32px;
  transition:
    transform 0.6s ease,
    opacity 0.3s ease;
}

.moon {
  fill: #f5e6a8;
  opacity: 0;
  transform: rotate(-35deg) scale(0.5);
  transform-origin: 40px 29px;
  transition:
    transform 0.6s cubic-bezier(0.22, 1, 0.36, 1),
    opacity 0.4s ease;
}

.stars {
  fill: #f5e6a8;
  opacity: 0;
  transform: translateY(5px);
  transition:
    opacity 0.4s ease,
    transform 0.5s ease;
}

.hill {
  transition: fill 0.55s ease;
}

.hill-back {
  fill: #91c9bc;
}

.hill-front {
  fill: #62a99e;
}

.horizon {
  fill: none;
  stroke: rgba(255, 255, 255, 0.65);
  stroke-width: 1;
  stroke-linecap: round;
}

/* 深色主题：日落进入夜晚 */
.is-dark .scene-sky {
  fill: #263b55;
}

.is-dark .sun {
  opacity: 0;
  transform: translateY(17px) scale(0.55);
}

.is-dark .sun-rays {
  opacity: 0;
  transform: rotate(45deg) scale(0.5);
}

.is-dark .moon {
  opacity: 1;
  transform: rotate(0) scale(1);
}

.is-dark .stars {
  opacity: 1;
  transform: translateY(0);
}

.is-dark .hill-back {
  fill: #466477;
}

.is-dark .hill-front {
  fill: #294b55;
}

.is-dark .horizon {
  stroke: rgba(205, 222, 235, 0.4);
}

/* 键盘焦点 */
.theme-toggle:focus-visible {
  outline: 2px solid var(--primary-color);
  outline-offset: 3px;
}

/* 减少动态效果 */
@media (prefers-reduced-motion: reduce) {
  .theme-toggle *,
  .theme-toggle *::before,
  .theme-toggle *::after {
    transition: none !important;
  }
}
</style>
