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
/**
 * 首页内容分类导航
 *
 * 当前使用本地 Mock 数据，后续替换为后端分类接口即可。
 */
const categories = [
  {
    id: 1,
    name: '技术分享',
    articleCount: 12,
    icon: 'mdi-code-tags',
    color: 'blue'
  },
  {
    id: 2,
    name: '学习笔记',
    articleCount: 8,
    icon: 'mdi-book-open-page-variant-outline',
    color: 'green'
  },
  {
    id: 3,
    name: '生活随笔',
    articleCount: 6,
    icon: 'mdi-coffee-outline',
    color: 'orange'
  },
  {
    id: 4,
    name: '摄影记录',
    articleCount: 5,
    icon: 'mdi-camera-outline',
    color: 'purple'
  },
  {
    id: 5,
    name: '资源分享',
    articleCount: 3,
    icon: 'mdi-lightbulb-outline',
    color: 'pink'
  }
]
</script>
