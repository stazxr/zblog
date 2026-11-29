<template>
  <div class="page-shell inner-page">
    <div class="inner-heading"><span>ARTICLE ARCHIVE</span><h1>文章分类</h1><p>按主题整理，慢慢回看每一次思考。</p></div>
    <v-chip-group v-model="selected" selected-class="selected-category" class="mb-6">
      <v-chip v-for="category in categories" :key="category" :value="category" filter>{{ category }}</v-chip>
    </v-chip-group>
    <div class="article-grid">
      <ArticleCard v-for="article in filteredArticles" :key="article.id" :article="article" />
    </div>
    <v-alert v-if="!filteredArticles.length" type="info" variant="tonal">这个分类暂时还没有文章。</v-alert>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import ArticleCard from '@/components/ArticleCard.vue'
import { articles, categories } from '@/data/articles'

const route = useRoute()
const selected = ref(route.params.name || '全部')
watch(() => route.params.name, value => { selected.value = value || '全部' })
const filteredArticles = computed(() => selected.value === '全部'
  ? articles
  : articles.filter(article => article.category === selected.value))
</script>