<template>
  <el-empty :image="image || defaultImage" :description="description"><slot /></el-empty>
</template>
<script setup>
import defaultImage from '@/assets/images/nodata.png'
defineProps({ image: String, description: { type: String, default: ' ' } })
</script>
