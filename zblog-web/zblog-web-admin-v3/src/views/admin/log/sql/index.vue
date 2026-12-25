<template>
  <section class="muses-list" style="padding: 20px">
    <h2 style="margin: 0 0 12px">慢 SQL</h2>
    <log-inspect tab="sql" />
  </section>
</template>
<script setup>
import LogInspect from '../LogInspect.vue'

defineOptions({ name: 'LogSql' })
</script>
