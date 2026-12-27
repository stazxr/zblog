<template>
  <PageBanner label="user" title="个人中心" />
  <section class="page-shell py-8">
    <v-card v-if="!session.authenticated" class="pa-8 text-center">
      <p class="mb-4">登录后可以查看自己的文章、点赞和收藏。</p>
      <v-btn color="primary" @click="signIn">去登录</v-btn>
    </v-card>
    <template v-else>
      <v-card class="pa-6 mb-6">
        <v-avatar v-if="session.user.avatar" :image="session.user.avatar" />
        <strong class="ml-2">{{ session.user.nickname }}</strong>
        <p class="mt-3">{{ session.user.intro }}</p>
      </v-card>
      <v-tabs class="mb-5" color="primary" :model-value="shelf">
        <v-tab v-for="(label,key) in tabs" :key="key" :value="key" :to="{ path: '/user', query: { shelf: key } }">{{ label }}</v-tab>
      </v-tabs>
      <ArticleFeed :key="shelf" :filters="{ shelf }" />
    </template>
  </section>
</template>
<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { signIn } from '@/utils/login'
import { useUserStore } from '@/stores/user'
import ArticleFeed from '@/components/ArticleFeed.vue'
import PageBanner from '@/components/PageBanner.vue'
defineOptions({ name: 'PortalReader' })
const route = useRoute()
const session = useUserStore()
const tabs = { mine: '我的文章', save: '我的收藏', like: '我的点赞' }
const shelf = computed(() => Object.keys(tabs).includes(route.query.shelf) ? route.query.shelf : 'mine')
</script>
