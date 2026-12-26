<script setup>
import PageBanner from '@/components/PageBanner.vue'
</script>

<template>
  <PageBanner label="404" title="404" />
  <div class="page-shell py-16 text-center">

    <p class="my-6">页面不存在，或链接已失效。</p>
    <v-btn to="/" color="primary">返回首页</v-btn>
  </div>
</template>
