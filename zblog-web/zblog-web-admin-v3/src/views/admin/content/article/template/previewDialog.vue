<template>
  <el-dialog
    title="文章预览"
    :model-value="dialogVisible"
    :fullscreen="true"
    :append-to-body="true"
    :destroy-on-close="true"
    :close-on-click-modal="true"
    :close-on-press-escape="true"
    :before-close="handleClose"
    class="article-preview-dialog"
  >
    <div v-loading="pageLoading" class="preview-container">
      <div class="preview-paper">
        <!-- 文章头部 -->
        <header class="preview-header">
          <h1 class="preview-title">
            {{ article.title || '无标题文章' }}
          </h1>

          <div class="preview-meta">
            <span v-if="article.authorName">
              <user-icon style="width: 16px; vertical-align: middle" />
              {{ article.authorName }}
            </span>

            <span v-if="article.categoryName">
              <folder-icon style="width: 16px; vertical-align: middle" />
              {{ article.categoryName }}
            </span>

            <span>
              <document-icon style="width: 16px; vertical-align: middle" />
              {{ article.wordsCount }} 字
            </span>
          </div>

          <div v-if="article.coverImages.some((image) => image?.fileAccessUrl)" class="preview-covers">
            <img
              v-for="image in article.coverImages.filter((item) => item?.fileAccessUrl)"
              :key="image.fileAccessUrl"
              :src="previewUrl(image.fileAccessUrl)"
              alt="文章封面"
            />
          </div>
          <div v-if="article.summary" class="preview-summary">
            <div class="summary-label">文章摘要</div>
            <div class="summary-content">{{ article.summary }}</div>
          </div>
        </header>

        <!-- 文章正文 -->
        <div class="preview-body">
          <muses-markdown-preview
            v-if="article.contentMd || article.contentHtml"
            :markdown="article.contentMd"
            :html="article.contentHtml"
          />

          <muses-empty v-else description="暂无文章内容" :image-size="100" />
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script>
import api from '@/api/article'
import { previewUrl } from '@/utils/previewUrl'
import { MusesMessage } from '@/plugins/muses/message'
import { ElDialog } from 'element-plus'
import { User as UserIcon, Folder as FolderIcon, Document as DocumentIcon } from '@element-plus/icons-vue'
import { ElLoading } from 'element-plus'

export default {
  directives: { loading: ElLoading.directive },
  components: { ElDialog, UserIcon, FolderIcon, DocumentIcon },

  name: 'PreviewDialog',
  props: {
    dialogVisible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      pageLoading: false,
      article: this.createEmptyArticle(),
      requestSequence: 0
    }
  },
  methods: {
    previewUrl,
    // 创建默认文章模型
    createEmptyArticle() {
      return {
        id: null,
        title: '',
        slug: '',
        summary: '',
        contentMd: '',
        contentHtml: '',
        authorName: '',
        categoryId: null,
        categoryName: '',
        tags: [],
        seoTitle: '',
        seoKeywords: '',
        seoDescription: '',
        articleType: 1,
        articlePerm: 1,
        sourceName: '',
        sourceAuthor: '',
        sourceUrl: '',
        commentFlag: true,
        coverImageType: 1,
        coverImages: [],
        publishTime: '',
        version: 0,
        wordsCount: 0
      }
    },
    // 初始化预览数据，由父组件通过 ref 调用
    initData(articleId) {
      if (articleId === null || articleId === undefined || articleId === '') {
        MusesMessage.warning('请先选择文章')
        return
      }

      this.queryArticleDetail(articleId)
    },
    // 查询文章详情
    queryArticleDetail(articleId) {
      const sequence = ++this.requestSequence

      this.pageLoading = true
      this.article = this.createEmptyArticle()
      api
        .queryMyArticleDetail({ articleId })
        .then(({ data }) => {
          // 忽略已经过期的请求结果
          if (sequence !== this.requestSequence) {
            return
          }

          if (!data) {
            MusesMessage.error('文章不存在')
            this.doClose()
            return
          }

          this.article = this.normalizeArticleData(data)
        })
        .catch((error) => {
          if (sequence !== this.requestSequence) {
            return
          }

          console.error('Get article detail failed:', error)
          MusesMessage.error('加载文章信息失败，请刷新浏览器再试！')
          this.doClose()
        })
        .catch(() => {})
        .finally(() => {
          if (sequence === this.requestSequence) {
            this.pageLoading = false
          }
        })
    },
    // 将后端返回的数据转换为页面模型
    normalizeArticleData(data) {
      return {
        id: data.id == null ? null : data.id,
        title: data.title || '',
        slug: data.slug || '',
        summary: data.summary || '',
        contentMd: data.contentMd || '',
        contentHtml: data.contentHtml || '',
        authorName: data.authorName || '',
        categoryId: data.categoryId == null ? null : data.categoryId,
        categoryName: data.categoryName || '',
        tags: Array.isArray(data.tags) ? data.tags : [],
        seoTitle: data.seoTitle || '',
        seoKeywords: data.seoKeywords || '',
        seoDescription: data.seoDescription || '',
        articleType: data.articleType == null ? 1 : data.articleType,
        articlePerm: data.articlePerm == null ? 1 : data.articlePerm,
        sourceName: data.sourceName || '',
        sourceAuthor: data.sourceAuthor || '',
        sourceUrl: data.sourceUrl || '',
        commentFlag: data.commentFlag,
        coverImageType: data.coverImageType,
        coverImages: Array.isArray(data.coverImages) ? data.coverImages : [],
        publishTime: data.publishTime || '',
        version: data.version || 0,
        wordsCount: data.wordsCount || 0
      }
    },
    // 弹窗关闭后清理数据
    doClose() {
      this.requestSequence++
      this.pageLoading = false
      this.article = this.createEmptyArticle()
      // 通知父组件关闭预览弹窗
      this.$emit('previewDone')
    },
    // 关闭弹窗
    handleClose() {
      this.doClose()
    }
  }
}
</script>

<style>
.article-preview-dialog {
  padding: 0;
  display: flex;
  flex-direction: column;
  margin: 0 !important;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.article-preview-dialog .el-dialog__header {
  padding: 14px 22px;
  flex-shrink: 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.article-preview-dialog .el-dialog__body {
  flex: 1;
  min-height: 0;
  padding: 0;
  overflow: hidden;
  background: var(--el-bg-color-page);
}

.article-preview-dialog .preview-container {
  position: relative;
  height: 100%;
  overflow-y: auto;
  padding: 24px 16px;
  box-sizing: border-box;
  overscroll-behavior: contain;
}
.article-preview-dialog .preview-paper {
  margin: auto;
  max-width: 840px;
  padding: clamp(22px, 4vw, 48px);
  box-sizing: border-box;
  border-radius: 12px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color-light);
  overflow-wrap: anywhere;
}
.article-preview-dialog .preview-title {
  font-size: clamp(23px, 3vw, 32px);
  line-height: 1.4;
  margin: 0;
  color: var(--el-text-color-primary);
}
.article-preview-dialog .preview-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 18px;
  margin: 14px 0 22px;
  color: var(--el-text-color-regular);
  font-size: 13px;
}
.article-preview-dialog .preview-meta span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}
.article-preview-dialog .preview-covers {
  display: flex;
  gap: 8px;
  margin-bottom: 22px;
}
.article-preview-dialog .preview-covers img {
  min-width: 0;
  flex: 1 1 0;
  width: 100%;
  aspect-ratio: 16/9;
  max-height: 300px;
  object-fit: cover;
  border-radius: 8px;
}
.article-preview-dialog .preview-summary {
  padding: 14px 18px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
  line-height: 1.8;
  color: var(--el-text-color-regular);
  margin-bottom: 24px;
}
.article-preview-dialog .summary-label {
  font-weight: 600;
  color: var(--el-color-primary);
  font-size: 13px;
  margin-bottom: 4px;
}
.article-preview-dialog .preview-body .md-editor {
  background: transparent;
}
.article-preview-dialog .preview-body .md-editor-preview-wrapper {
  padding: 0;
}
.article-preview-dialog .preview-body .md-editor-preview {
  font-size: 16px;
  line-height: 1.9;
  color: var(--el-text-color-primary);
  overflow-x: auto;
}
.article-preview-dialog .preview-body img {
  display: block;
  margin: 18px auto;
  max-width: 100%;
  height: auto;
  border-radius: 8px;
}
.article-preview-dialog .preview-body :is(pre, table, iframe, video) {
  max-width: 100%;
  overflow-x: auto;
}
@media (max-width: 640px) {
  .article-preview-dialog .preview-container {
    padding: 0;
  }
  .article-preview-dialog .preview-paper {
    border: 0;
    border-radius: 0;
    padding: 22px 16px;
  }
}
</style>
