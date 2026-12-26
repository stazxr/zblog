<template>
  <PageBanner label="about" title="关于本站" />
  <div class="page-shell inner-page about-page">
    <div class="inner-heading"><span>ABOUT THIS BLOG</span><p>记录技术，也记录生活。</p></div>
    <v-card class="about-card">
      <div class="about-avatar"><img :src="config.websiteAuthorAvatar || logo" width="80" alt=""></div>
      <h2>你好，欢迎来到 {{ config.websiteName || '一隅藏记' }}</h2>
      <p>{{ config.websiteIntro || '这是一个用于分享技术实践、学习笔记和生活片段的个人空间。' }}</p>
      <p>希望这里既有代码的严谨，也有生活的温度。</p>
    </v-card>
  </div>
</template>

<script setup>
import PageBanner from '@/components/PageBanner.vue'
defineOptions({ name: 'PortalAbout' })

import { computed } from 'vue'
import { useWebsiteStore } from '@/stores/website'
import logo from '@/assets/xiaoyu.png'

const website = useWebsiteStore()
const config = computed(() => website.websiteConfig || {})
</script>

<style scoped>
.about-page { padding: calc(var(--header-height) + 50px) 0; text-align: center; }
.about-card { padding: 42px 20px; margin: 32px auto; max-width: 760px; line-height: 2; }
</style>
