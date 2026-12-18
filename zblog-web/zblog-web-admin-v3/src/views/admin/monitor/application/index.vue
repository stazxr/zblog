<template>
  <section class="application">
    <div>
      <span>{{ loading ? '正在加载 Druid…' : 'Druid 应用监控' }}</span>
      <a :href="$config.druidUrl" target="_blank" rel="noopener">在新窗口打开 ↗</a>
    </div>
    <iframe title="Druid 应用监控" :src="$config.druidUrl" @load="loading = false" />
  </section>
</template>

<script setup>
import { ref } from 'vue'

defineOptions({ name: 'ApplicationMonitoring' })

const loading = ref(true)
</script>

<style scoped>
.application {
  display: flex;
  flex-direction: column;
  height: calc(100dvh - 92px);
  box-sizing: border-box;
}

.application div {
  display: flex;
  justify-content: space-between;
  padding-bottom: 10px;
}

.application a {
  color: #1973bc;
}

iframe {
  flex: 1;
  width: 100%;
  border: 0;
}
</style>
