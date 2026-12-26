<template>
  <section class="category-navigation">
    <div class="section-heading">
      <div class="section-heading-title">
        <v-icon icon="mdi-shape-outline" color="primary" />
        <h2>内容分类</h2>
      </div>

      <RouterLink to="/category" class="section-more">
        全部分类
        <v-icon icon="mdi-chevron-double-right" />
      </RouterLink>
    </div>

    <div class="category-grid">
      <RouterLink
        v-for="category in categories"
        :key="category.id"
        :to="{
          path: '/category',
          query: { categoryId: category.id }
        }"
        class="category-card"
        :class="`category-card--${category.color}`"
      >
        <div class="category-icon">
          <v-icon :icon="category.icon" />
        </div>

        <div class="category-info">
          <h3>{{ category.name }}</h3>
          <p>{{ category.articleCount }} 篇文章</p>
        </div>

        <v-icon
          class="category-arrow"
          icon="mdi-arrow-top-right"
        />
      </RouterLink>
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ items: { type: Array, required: true }})
const colors = ['blue', 'green', 'orange', 'purple', 'pink']
const icons = ['code-tags', 'book-open-page-variant-outline', 'coffee-outline', 'camera-outline', 'shape-outline']
const categories = computed(() => props.items.slice(0, 6).map((item, i) => ({
  ...item, icon: 'mdi-' + icons[i % icons.length], color: colors[i % colors.length]
})))
</script>
