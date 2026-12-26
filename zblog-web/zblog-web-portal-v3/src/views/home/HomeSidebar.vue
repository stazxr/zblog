<template>
  <aside class="sidebar">
    <v-card class="profile-card">
      <div class="profile-art">
        <div class="profile-avatar"><img :src="config.websiteAuthorAvatar || config.websiteLogo || logo" alt=""></div>
        <h2>{{ config.websiteAuthorName || config.websiteName || '一隅藏记' }}</h2>
        <p>{{ config.websiteIntro || '代码 · 生活 · 记录' }}</p>
      </div>
      <div v-if="index" class="profile-stats">
        <RouterLink to="/archive"><strong>{{ count }}</strong><span>文章</span></RouterLink>
        <RouterLink to="/category"><strong>{{ index.categories.length }}</strong><span>分类</span></RouterLink>
        <RouterLink to="/tag"><strong>{{ index.tags.length }}</strong><span>标签</span></RouterLink>
      </div>
    </v-card>
    <v-skeleton-loader v-if="loading" type="article" />
    <v-alert v-else-if="error" type="warning" variant="tonal">
      侧栏读取失败 <v-btn variant="text" @click="$emit('retry')">重试</v-btn>
    </v-alert>
    <v-card v-if="index?.tags?.length" class="side-card">
      <div class="side-title"><v-icon icon="mdi-tag-multiple-outline" color="primary" />热门标签</div>
      <div class="tag-cloud">
        <v-chip
          v-for="tag in index.tags.slice(0, 12)"
          :key="tag.id"
          size="small"
          variant="tonal"
          color="secondary"
          :to="{ path: '/tag', query: { tagId: tag.id } }"
        >{{ tag.name }} · {{ tag.articleCount }}</v-chip>
      </div>
    </v-card>
    <v-card v-if="index?.popular?.length" class="side-card">
      <div class="side-title"><v-icon icon="mdi-fire" color="primary" />热门文章</div>
      <RouterLink v-for="(item, i) in index.popular" :key="item.id" class="rank" :to="'/article/' + item.id">
        <b>{{ i + 1 }}</b>{{ item.title }}
      </RouterLink>
    </v-card>
    <v-card v-if="index?.comments?.length" class="side-card">
      <div class="side-title"><v-icon icon="mdi-message-text-outline" color="primary" />最新评论</div>
      <RouterLink v-for="(item, i) in index.comments" :key="i" class="comment-item" :to="'/article/' + item.articleId">
        <v-avatar color="secondary" size="34"><v-icon icon="mdi-account" color="white" /></v-avatar>
        <div><strong>{{ item.nickname }}</strong><p>{{ item.content }}</p><small>{{ item.created }}</small></div>
      </RouterLink>
    </v-card>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useWebsiteStore } from '@/stores/website'
import logo from '@/assets/xiaoyu.png'

const props = defineProps({ index: Object, error: String, loading: Boolean })
defineEmits(['retry'])
const website = useWebsiteStore()
const config = computed(() => website.websiteConfig || {})
const count = computed(() => props.index?.months.reduce((sum, item) => sum + Number(item.articleCount), 0))
</script>

<style scoped>
.profile-avatar img { width: 100%; height: 100%; object-fit: cover; border-radius: inherit; }
.profile-stats a { display: grid; flex: 1; text-align: center; }
.rank { display: flex; gap: 12px; padding: 8px 0; }
.rank b, a:hover { color: rgb(var(--v-theme-primary)); }
.sidebar { overflow-wrap: anywhere; }
</style>
