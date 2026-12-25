<template>
  <section>
    <el-alert type="info" :closable="false" title="显示耗时达到日志管理所设阈值的接口，查询耗时可进一步提高下限。" />
    <monitor-log-list interface-log mode="slow" />
  </section>
</template>
<script setup>
import MonitorLogList from '@/components/MonitorLogList.vue'
defineOptions({ name: 'LogSlow' })
</script>

<style scoped>
.el-alert {
  margin-bottom: 16px;
}
</style>
