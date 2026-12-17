<script setup>
import { ElEmpty } from 'element-plus'
import defaultImage from '@/assets/images/nodata.png'
defineProps({ image: String, description: { type: String, default: ' ' } })
</script>
<template>
  <el-empty :image="image || defaultImage" :description="description"><slot /></el-empty>
</template>
