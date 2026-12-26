<template>
  <v-card class="article-card" :to="{ name: 'Article', params: { id: article.id } }">
    <div class="article-cover-wrap">
      <v-img v-if="article.cover" :src="article.cover" :alt="article.title" cover class="article-cover" />
      <div v-else class="article-cover d-flex align-center justify-center bg-surface-variant"><v-icon icon="mdi-book-open-outline" size="48" /></div>
      <span class="cover-category">{{ article.category }}</span>
    </div>
    <div class="article-body">
      <div class="article-date"><v-icon icon="mdi-calendar-blank-outline" size="15" />{{ article.date }}</div>
      <h3>{{ article.title }}</h3>
      <p class="article-summary">{{ article.summary }}</p>
      <div class="article-meta">
        <span><v-icon icon="mdi-fire" color="deep-orange" size="16" />{{ article.views }}</span>
        <span><v-icon icon="mdi-comment-text-outline" size="15" />{{ article.comments }}</span>
        <span><v-icon icon="mdi-clock-outline" size="15" />{{ article.readTime }}</span>
      </div>
      <div class="article-tags">
        <v-chip v-for="tag in article.tags" :key="tag" size="x-small" color="primary" variant="tonal">{{ tag }}</v-chip>
      </div>
    </div>
  </v-card>
</template>

<script setup>
defineProps({
  article: {
    type: Object,
    required: true
  }
})
</script>
