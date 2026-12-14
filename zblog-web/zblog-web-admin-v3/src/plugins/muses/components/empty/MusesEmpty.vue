<script setup>
import { ElEmpty } from 'element-plus'
import 'element-plus/es/components/empty/style/css'
import defaultImage from '@/assets/images/nodata.png'
defineProps({ image: String, description: { type: String, default: ' ' } })
</script>
<template><ElEmpty :image="image || defaultImage" :description="description"><slot /></ElEmpty></template>
