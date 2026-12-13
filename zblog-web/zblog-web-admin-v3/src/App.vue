<script setup>
import AdminLayout from './layouts/AdminLayout.vue'
import { ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
</script>
<template>
  <ElConfigProvider :locale="zhCn">
    <AdminLayout />
  </ElConfigProvider>
</template>
