<template>
  <section class="muses-list" style="padding: 20px">
    <h2 style="margin: 0 0 12px">告警管理</h2>
    <el-tabs v-model="tab"
      ><el-tab-pane label="告警规则" name="alerts" /><el-tab-pane
        v-if="has('LOGCQ008')"
        label="告警历史"
        name="events" /></el-tabs
    ><log-operations v-if="tab === 'alerts'" tab="alerts" /><log-inspect v-else tab="events" />
  </section>
</template>
<script setup>
import LogInspect from '../LogInspect.vue'
import LogOperations from '../settings/LogOperations.vue'
import { usePermission } from '@/utils/usePermission'
const has = usePermission()
const tab = ref('alerts')
defineOptions({ name: 'LogAlerts' })
</script>
