<script setup>
import { applyPreferences, prefs, sizes } from '@/stores/preferences'
import AdminLayout from './layouts/AdminLayout.vue'
import { ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

applyPreferences()
</script>
<template>
  <el-config-provider :locale="zhCn" :size="sizes[prefs.size]">
    <admin-layout :size="prefs.size" />
  </el-config-provider>
</template>
