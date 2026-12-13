<template>
  <section v-if="articles.length" class="featured-section">
    <div class="section-heading">
      <div class="section-heading-title">
        <v-icon icon="mdi-star-box-outline" color="primary" />
        <h2>精选文章</h2>
      </div>

      <span class="featured-count">
        {{ articles.length }} 篇精选
      </span>
    </div>

    <div class="featured-list">
      <RouterLink
        v-for="(article, index) in articles"
        :key="article.id"
        :to="{
          name: 'Article',
          params: { id: article.id }
        }"
        class="featured-card"
      >
        <!-- 文章封面 -->
        <div class="featured-cover">
          <v-img
            v-if="getCover(article)"
            :src="getCover(article)"
            :alt="article.title"
            cover
            class="featured-cover-image"
          />

          <div
            v-else
            class="featured-cover-placeholder"
          >
            <v-icon
              icon="mdi-image-outline"
              size="42"
            />
          </div>

          <span class="featured-index">
            {{ String(index + 1).padStart(2, '0') }}
          </span>
        </div>

        <!-- 文章信息 -->
        <div class="featured-content">
          <div class="featured-meta-top">
            <span
              v-if="article.categoryName"
              class="featured-category"
            >
              {{ article.categoryName }}
            </span>

            <span class="featured-label">
              <v-icon icon="mdi-star" size="13" />
              精选
            </span>
          </div>

          <h3 class="featured-title">
            {{ article.title }}
          </h3>

          <p class="featured-summary">
            {{ article.summary || '这篇文章还没有填写概要。' }}
          </p>

          <div
            v-if="article.tagNames?.length"
            class="featured-tags"
          >
            <span
              v-for="tag in article.tagNames.slice(0, 3)"
              :key="tag"
              class="featured-tag"
            >
              {{ tag }}
            </span>
          </div>

          <div class="featured-footer">
            <div class="featured-author">
              <v-icon icon="mdi-account-outline" size="15" />
              <span>{{ article.authorName || '博主' }}</span>
            </div>

            <div class="featured-stat">
              <span v-if="article.publishTime">
                <v-icon icon="mdi-calendar-blank-outline" size="14" />
                {{ formatDate(article.publishTime) }}
              </span>

              <span>
                <v-icon icon="mdi-eye-outline" size="14" />
                {{ formatCount(article.viewCount) }}
              </span>
            </div>

            <span class="featured-read">
              阅读全文
              <v-icon icon="mdi-arrow-right" size="15" />
            </span>
          </div>
        </div>
      </RouterLink>
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import api from '@/api'

const articles = ref([])

/**
 * 查询首页精选文章
 */
async function loadFeaturedArticles() {
  try {
    const res = await api.portal.queryFeaturedArticleList()
    articles.value = Array.isArray(res.data) ? res.data : []
  } catch {
    articles.value = []
  }
}

/**
 * 获取文章封面
 *
 * 当前优先使用封面图片 URL 列表。
 */
function getCover(article) {
  return article.coverImageList?.find(url => url) || ''
}

/**
 * 格式化发布时间
 */
function formatDate(value) {
  if (!value) {
    return ''
  }

  return String(value)
    .slice(0, 10)
    .replace(/-/g, '.')
}

/**
 * 格式化统计数字
 */
function formatCount(value) {
  return Number(value || 0).toLocaleString('zh-CN')
}

onMounted(() => {
  loadFeaturedArticles()
})
</script>
