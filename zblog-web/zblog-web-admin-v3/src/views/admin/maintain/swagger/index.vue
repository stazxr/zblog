<template>
  <section>
    <p>接口文档将在新标签页中打开。</p>
    <a :href="url" target="_blank" rel="noopener">打开接口文档 ↗</a>
  </section>
</template>
<script setup>
defineOptions({ name: 'Swagger' })
const url = import.meta.env.VITE_DOC_URL || '/doc.html'
onMounted(() => window.open(url, '_blank', 'noopener'))
</script>
<style scoped>
a {
  color: #1973bc;
}
</style>
