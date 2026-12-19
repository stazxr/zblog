<template>
  <div class="publish-result-page">
    <div class="result-wrap">
      <div class="result-card">
        <div class="result-icon" :class="resultClass">
          <component :is="resultIcon" aria-hidden="true" />
        </div>

        <div class="result-title">
          {{ resultTitle }}
        </div>

        <div class="result-description">
          {{ resultDescription }}
        </div>

        <div v-if="articleId" class="article-info">
          <span class="article-info-label">文章编号</span>
          <span class="article-info-value">{{ articleId }}</span>
        </div>

        <div class="result-actions">
          <el-button v-if="articleId" type="primary" @click="openPreviewArticleDialog">
            {{ isPublished ? '查看文章' : '预览文章' }}
          </el-button>

          <el-button v-if="articleId" @click="reEdit"> 重新编辑 </el-button>

          <el-button v-if="articleId && isPublished" @click="copyLink"> 复制文章链接 </el-button>

          <el-button plain @click="addMore"> 再写一篇 </el-button>
        </div>

        <div class="back-link">
          <el-link type="primary" underline="never" @click="goArticlePage">
            返回文章管理
            <arrow-right-icon style="width: 16px; vertical-align: middle" />
          </el-link>
        </div>
      </div>
    </div>

    <!-- 预览 -->
    <preview-dialog
      ref="previewDialogRef"
      :dialog-visible="previewArticleDialogVisible"
      @previewDone="closePreviewArticleDialog"
    />
  </div>
</template>

<script>
import { articleUrl as portalArticleUrl } from '@/utils/portal'
import { MusesMessage } from '@/plugins/muses/message'
import { ElButton, ElLink } from 'element-plus'
import { CircleCheck, Clock, Document, ArrowRight as ArrowRightIcon } from '@element-plus/icons-vue'

import previewDialog from '@/views/admin/content/article/template/previewDialog.vue'

const ARTICLE_STATUS = {
  PENDING_REVIEW: 2,
  PUBLISHED: 5
}

export default {
  components: {
    CircleCheck,
    Clock,
    Document,
    ElButton,
    ElLink,

    ArrowRightIcon,
    previewDialog
  },
  data() {
    return {
      articleId: '',
      articleStatus: null,
      previewArticleDialogVisible: false,
      previewInitialized: false
    }
  },

  computed: {
    isPublished() {
      return Number(this.articleStatus) === ARTICLE_STATUS.PUBLISHED
    },

    isPendingReview() {
      return Number(this.articleStatus) === ARTICLE_STATUS.PENDING_REVIEW
    },

    resultClass() {
      if (this.isPublished) {
        return 'result-icon-success'
      }
      if (this.isPendingReview) {
        return 'result-icon-pending'
      }
      return 'result-icon-default'
    },
    resultIcon() {
      if (this.isPublished) {
        return 'CircleCheck'
      }
      if (this.isPendingReview) {
        return 'Clock'
      }
      return 'Document'
    },
    resultTitle() {
      if (this.isPublished) {
        return '文章发布成功'
      }
      if (this.isPendingReview) {
        return '文章提交成功，等待审核'
      }
      return '文章操作已完成'
    },
    resultDescription() {
      if (this.isPublished) {
        return '你的文章已正式发布，可以查看文章或复制链接分享给其他人。'
      }
      if (this.isPendingReview) {
        return '审核通过后文章将对外展示，可在文章管理中查看进度。'
      }
      return '你可以返回文章管理查看文章当前状态。'
    }
  },
  created() {
    this.initPage()
  },
  methods: {
    // 初始化页面
    initPage() {
      const articleId = this.$route.params.articleId
      const status = this.$route.query.status

      if (!articleId) {
        MusesMessage.warning('文章编号不存在，请返回文章管理')
        this.goArticlePage()
        return
      }

      this.articleId = articleId

      if (status !== undefined && status !== '') {
        this.articleStatus = Number(status)
        return
      }

      // 未传递状态时，建议在此调用项目现有的文章详情接口，
      // 根据接口返回的 articleStatus 设置 this.articleStatus。
      // 不建议仅根据文章权限推断发布状态。
    },

    // 返回文章管理页面
    goArticlePage() {
      this.$router.push({
        name: 'MyArticle'
      })
    },

    // 打开文章预览
    openPreviewArticleDialog() {
      if (!this.articleId) {
        MusesMessage.warning('文章编号不存在')
        return
      }

      this.previewArticleDialogVisible = true
      this.$refs.previewDialogRef.initData(this.articleId)
    },
    // 关闭预览窗口
    closePreviewArticleDialog() {
      this.previewArticleDialogVisible = false
    },

    // 重新编辑文章
    reEdit() {
      if (!this.articleId) {
        MusesMessage.warning('文章编号不存在')
        return
      }

      this.$router.push({ name: 'AddOrEditArticle', query: { articleId: this.articleId } })
    },

    // 新建文章
    addMore() {
      this.$router.push({ name: 'AddOrEditArticle' })
    },

    // 复制文章链接
    async copyLink() {
      if (!this.articleId) {
        MusesMessage.warning('文章编号不存在')
        return
      }

      if (!this.isPublished) {
        MusesMessage.info('文章尚未正式发布，暂不提供公开访问链接。你可以通过文章预览查看内容。')
        return
      }

      const articleUrl = portalArticleUrl(this.articleId)

      try {
        if (navigator.clipboard && window.isSecureContext) {
          await navigator.clipboard.writeText(articleUrl)
        } else {
          this.copyTextFallback(articleUrl)
        }
        MusesMessage.success('文章链接已复制到剪贴板')
      } catch {
        MusesMessage.error('复制失败，请手动复制文章链接：' + articleUrl)
      }
    },
    // 兼容不支持 Clipboard API 的浏览器
    copyTextFallback(text) {
      const textArea = document.createElement('textarea')
      textArea.value = text
      textArea.readOnly = true
      textArea.style.position = 'fixed'
      textArea.style.left = '-9999px'
      textArea.style.top = '0'
      document.body.appendChild(textArea)

      try {
        textArea.focus()
        textArea.select()
        if (textArea.setSelectionRange) {
          textArea.setSelectionRange(0, textArea.value.length)
        }

        const copied = document.execCommand('copy')
        if (!copied) {
          throw new Error('浏览器复制操作失败')
        }
      } finally {
        document.body.removeChild(textArea)
      }
    }
  }
}
</script>

<style scoped>
.publish-result-page {
  padding: 16px;
  background: var(--el-bg-color-page);
  min-height: 100%;
  box-sizing: border-box;
}
.result-wrap {
  max-width: 680px;
  margin: clamp(8px, 7vh, 80px) auto 0;
}
.result-card {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  text-align: center;
  padding: clamp(24px, 5vw, 48px) 20px 24px;
}
.result-icon {
  margin: auto;
  display: grid;
  place-items: center;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}
.result-icon svg {
  width: 34px;
}
.result-icon-success {
  color: var(--el-color-success);
  background: var(--el-color-success-light-9);
}
.result-icon-pending {
  color: var(--el-color-warning);
  background: var(--el-color-warning-light-9);
}
.result-title {
  margin: 20px 0 10px;
  font-size: clamp(19px, 3vw, 24px);
  font-weight: 600;
  color: var(--el-text-color-primary);
}
.result-description {
  color: var(--el-text-color-regular);
  line-height: 1.8;
}
.article-info {
  margin-top: 14px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  overflow-wrap: anywhere;
}
.article-info-value {
  margin-left: 8px;
  font-variant-numeric: tabular-nums;
}
.result-actions {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
  margin: 28px 0;
}
.result-actions .el-button {
  margin: 0;
}
.back-link {
  border-top: 1px solid var(--el-border-color-lighter);
  padding-top: 20px;
}
</style>
