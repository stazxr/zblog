<template>
  <aside class="sidebar">
    <v-card class="profile-card">
      <div class="profile-art">
        <div class="profile-avatar"><v-icon icon="mdi-feather" size="42" /></div>
        <h2>ZBLOG</h2>
        <p>代码 · 生活 · 记录</p>
      </div>
      <div class="profile-stats">
        <div><strong>128</strong><span>文章</span></div>
        <div><strong>12</strong><span>分类</span></div>
        <div><strong>32.8k</strong><span>访问</span></div>
      </div>
      <div class="profile-social">
        <v-btn icon="mdi-github" variant="text" size="small" />
        <v-btn icon="mdi-email-outline" variant="text" size="small" />
        <v-btn icon="mdi-rss" variant="text" size="small" />
      </div>
    </v-card>

    <v-card class="side-card">
      <div class="side-title"><v-icon icon="mdi-tag-multiple-outline" color="primary" />热门标签</div>
      <div class="tag-cloud">
        <v-chip v-for="tag in hotTags" :key="tag" size="small" variant="tonal" color="secondary">{{ tag }}</v-chip>
      </div>
    </v-card>

    <v-card class="side-card">
      <div class="side-title"><v-icon icon="mdi-message-text-outline" color="primary" />最新评论</div>
      <div v-for="comment in comments" :key="comment.name" class="comment-item">
        <v-avatar color="secondary" size="34"><v-icon icon="mdi-account" color="white" /></v-avatar>
        <div><strong>{{ comment.name }}</strong><p>{{ comment.text }}</p><small>{{ comment.date }}</small></div>
      </div>
    </v-card>
  </aside>
</template>

<script setup>
import { comments, hotTags } from '@/data/articles'
</script>
