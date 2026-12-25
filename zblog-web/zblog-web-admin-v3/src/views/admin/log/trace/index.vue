<template>
  <section class="muses-list" style="padding: 20px">
    <h2 style="margin: 0 0 12px">请求链路</h2>
    <log-inspect tab="trace" />
  </section>
</template>
<script setup>
import LogInspect from '../LogInspect.vue'

defineOptions({ name: 'LogTrace' })
</script>
