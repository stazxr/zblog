<template>
  <div class="app-container site-list">
    <div class="head-container">
      <div class="head-nav-tabs">
        <span v-show="!isMobile" class="article-status">状态</span>
        <ul class="nav nav-pills">
          <li v-for="tab in statusTabs" :key="tab.key" class="nav-item">
            <span
              :ref="'tab-' + tab.field"
              class="nav-link"
              :class="{ active: filters.tagStatus === tab.key }"
              @click="statusTabChange(tab.key)"
            >
              {{ tab.label }}({{ articleCountInfo[tab.field] || 0 }})
            </span>
          </li>
        </ul>
      </div>
      <div class="search-opts">
        <muses-search-form
          ref="searchForm"
          :model="filters"
          label-position="right"
          label-width="0"
          :offset="0"
          :item-width="140"
        >
          <muses-search-form-item label="" prop="search-title">
            <el-input
              id="search-title"
              v-model="filters.title"
              clearable
              placeholder="文章标题"
              @keyup.enter="search"
            />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-slug">
            <el-input
              id="search-slug"
              v-model="filters.slug"
              clearable
              placeholder="SLUG（精确匹配）"
              @keyup.enter="search"
            />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-categoryId">
            <el-select
              id="search-categoryId"
              v-model="filters.categoryId"
              placeholder="文章分类"
              clearable
              filterable
              @change="search"
            >
              <el-option-group v-for="group in categoryList" :key="group.id" :label="group.name">
                <el-option v-for="item in group.children" :key="item.id" :value="item.id" :label="item.name" />
              </el-option-group>
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-tagId">
            <el-select
              id="search-tagId"
              v-model="filters.tagId"
              placeholder="文章标签"
              clearable
              filterable
              @change="search"
            >
              <el-option v-for="item in tagList" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-articleType">
            <el-select
              id="search-articleType"
              v-model="filters.articleType"
              placeholder="文章类型"
              clearable
              @change="search"
            >
              <el-option v-for="item in articleTypeList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-articleStatus">
            <el-select
              id="search-articleStatus"
              v-model="filters.articleStatus"
              placeholder="文章状态"
              clearable
              @change="search"
            >
              <el-option v-for="item in articleStatusList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-articlePerm">
            <el-select
              id="search-articlePerm"
              v-model="filters.articlePerm"
              placeholder="文章权限"
              clearable
              @change="search"
            >
              <el-option v-for="item in articlePermList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-commentFlag">
            <el-select
              id="search-commentFlag"
              v-model="filters.commentFlag"
              placeholder="评论状态"
              clearable
              @change="search"
            >
              <el-option v-for="item in commentFlagList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item btn btn-open-name="" btn-close-name="">
            <el-button @click="search()" type="primary">查询</el-button>
            <el-button @click="resetSearch()">重置</el-button>
          </muses-search-form-item>
        </muses-search-form>
      </div>
      <div class="crud-opts">
        <span class="crud-opts-left">
          <el-button
            v-if="checkPerm('ARTIQ007')"
            type="info"
            :disabled="row === null"
            @click="previewArticle"
            :icon="btnView"
            >预览</el-button
          >
          <el-button v-if="checkPerm('ARTIQ007')" type="info" :disabled="row === null" @click="showArticleLog"
            >操作日志</el-button
          >
          <el-button
            v-show="filters.tagStatus === '2'"
            v-if="checkPerm('ARTIU005')"
            type="primary"
            :disabled="row === null"
            @click="reviewArticle"
          >
            审核
          </el-button>
          <muses-table-toolbar :tools="tools" @refresh="listTableData" />
        </span>
      </div>
    </div>
    <div class="components-container">
      <el-table
        :size="tools.size || undefined"
        ref="articleTable"
        v-loading="tableLoading"
        :data="tableData"
        highlight-current-row
        row-key="id"
        @current-change="handleCurrentChange"
      >
        <el-table-column v-if="tools.show('文章封面')" label="文章封面" align="center" width="180" fixed="left">
          <template v-slot="scope">
            <div class="article-cover-wrapper">
              <el-image
                class="article-cover"
                :src="getArticleCoverImage(scope.row.coverImageType, scope.row['coverImageList'])"
                preview-teleported
                :preview-src-list="scope.row['coverImageList']"
                fit="cover"
              >
                <template #error
                  ><div class="image-slot">
                    <span v-if="scope.row.coverImageType === 1">默认封面</span>
                    <span v-else-if="scope.row.coverImageType === 5">无封面</span>
                    <span v-else-if="!scope.row['coverImageList'] || scope.row['coverImageList'].length === 0"
                      >未配置</span
                    >
                    <span v-else>加载失败</span>
                  </div></template
                >
              </el-image>
            </div>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('文章标题')" label="文章标题" align="left" width="200" fixed="left">
          <template v-slot="scope">
            <div class="article-text-wrapper">
              <div class="article-title" :title="scope.row.title">
                {{ scope.row.title || '未命名文章' }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('文章摘要')" label="文章摘要" align="left" width="250">
          <template v-slot="scope">
            <div class="article-text-wrapper">
              <div class="article-summary" :title="scope.row.summary">
                {{ scope.row.summary }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('文章类型')" label="文章类型" align="center" width="100">
          <template v-slot="scope">
            <span v-if="scope.row.articleType === 1">原创</span>
            <span v-else-if="scope.row.articleType === 2">转载</span>
            <span v-else-if="scope.row.articleType === 3">翻译</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('文章分类')"
          prop="categoryName"
          label="文章分类"
          width="100"
          align="center"
        />
        <el-table-column v-if="tools.show('文章标签')" label="文章标签" width="200" align="center">
          <template v-slot="scope">
            <el-tag
              v-for="(item, index) in scope.row['tagNames']"
              :key="index"
              type="info"
              style="margin-right: 0.2rem; margin-top: 0.2rem"
            >
              {{ item }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('文章状态')" label="文章状态" width="100" align="center">
          <template v-slot="scope">
            <el-tag v-if="scope.row.articleStatus === 1" type="info" effect="dark">草稿</el-tag>
            <el-tag v-else-if="scope.row.articleStatus === 2" type="primary" effect="dark">待审核</el-tag>
            <el-tag v-else-if="scope.row.articleStatus === 3" type="primary" effect="dark">待发布</el-tag>
            <el-tag v-else-if="scope.row.articleStatus === 4" type="danger" effect="dark">审核未通过</el-tag>
            <el-tag v-else-if="scope.row.articleStatus === 5" type="success" effect="dark">已发布</el-tag>
            <el-tag v-else-if="scope.row.articleStatus === 91" type="warning" effect="dark">已下线</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('文章权限')" label="文章权限" width="100" align="center">
          <template v-slot="scope">
            <span v-if="scope.row.articlePerm === 1">公开访问</span>
            <span v-else-if="scope.row.articlePerm === 2">登录可见</span>
            <span v-else-if="scope.row.articlePerm === 3">仅作者可见</span>
            <span v-else-if="scope.row.articlePerm === 4">公众号验证</span>
            <span v-else-if="scope.row.articlePerm === 5">密码访问</span>
            <span v-else-if="scope.row.articlePerm === 6">付费访问</span>
            <span v-else-if="scope.row.articlePerm === 7">指定用户</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('评论状态')" label="评论状态" width="100" align="center">
          <template v-slot="scope">
            <el-tag v-if="scope.row.commentFlag" effect="dark">开启评论</el-tag>
            <el-tag v-else type="warning" effect="dark">关闭评论</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('字数')" prop="wordsCount" label="字数" width="70" align="center" />
        <el-table-column v-if="tools.show('浏览量')" prop="viewCount" label="浏览量" width="70" align="center" />
        <el-table-column v-if="tools.show('评论数')" prop="commentCount" label="评论数" width="70" align="center" />
        <el-table-column v-if="tools.show('作者')" prop="authorName" label="作者" width="100" align="center" />
        <el-table-column v-if="tools.show('版本')" prop="version" label="版本" width="70" align="center">
          <template v-slot="{ row }">
            <span v-if="row.version !== null && row.version !== undefined && row.version !== 0">
              V{{ row.version }}
            </span>
            <span v-else />
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('发布时间')" prop="publishTime" label="发布时间" width="160" align="center" />
        <el-table-column v-if="tools.show('更新时间')" prop="updateTime" label="更新时间" width="160" align="center" />
        <template #empty
          ><div>
            <muses-empty /></div
        ></template>
      </el-table>
      <div class="pagination-container">
        <muses-pagination
          :total="total"
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 15, 20, 25]"
          layout="total, prev, pager, next, sizes"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 预览 -->
    <preview-dialog ref="previewDialogRef" :dialog-visible="previewDialogVisible" @previewDone="previewDone" />

    <!-- 操作日志 -->
    <operation-log-dialog
      ref="operationLogDialog"
      :dialog-visible="operationLogDialogVisible"
      @showOperationLogDone="showOperationLogDone"
    />

    <!-- 审核 -->
    <audit-dialog ref="auditDialogRef" :dialog-visible="auditDialogVisible" @auditDone="auditDone" />
  </div>
</template>

<script>
import { View as btnView } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import api from '@/api/article'
import managementApi from '@/api/management'
const { queryConfListByDictKey } = managementApi
import { MusesMessage } from '@/plugins/muses/message'
import {
  ElInput,
  ElSelect,
  ElOptionGroup,
  ElOption,
  ElButton,
  ElTable,
  ElTableColumn,
  ElImage,
  ElTag
} from 'element-plus'
import { ElLoading } from 'element-plus'
import { usePermission } from '@/utils/usePermission'
import { useDevice } from '@/utils/useDevice'

import previewDialog from '@/views/admin/content/article/template/previewDialog.vue'
import operationLogDialog from '@/views/admin/content/article/template/operationLogDialog.vue'
import auditDialog from '@/views/admin/audit/article/template/auditDialog.vue'
export default {
  setup() {
    return {
      btnView,
      tools: useTableTools('audit-article', [
        '文章封面',
        '文章标题',
        '文章摘要',
        '文章类型',
        '文章分类',
        '文章标签',
        '文章状态',
        '文章权限',
        '评论状态',
        '字数',
        '浏览量',
        '评论数',
        '作者',
        '版本',
        '发布时间',
        '更新时间'
      ]),
      checkPerm: usePermission(),
      device: useDevice()
    }
  },
  directives: { loading: ElLoading.directive },

  name: 'ArticleManagement',
  components: {
    ElInput,
    ElSelect,
    ElOptionGroup,
    ElOption,
    ElButton,
    ElTable,
    ElTableColumn,
    ElImage,
    ElTag,
    previewDialog,
    operationLogDialog,
    auditDialog
  },
  data() {
    return {
      statusTabs: [
        { key: '1', label: '已发布', field: 'publicCount' },
        { key: '2', label: '待审核', field: 'pendingAuditCount' },
        { key: '3', label: '待处理', field: 'pendingDealCount' } // 审核拒绝 / 下线待处理
      ],
      articleCountInfo: {
        // 已发布
        publicCount: 0,
        // 待审核
        pendingAuditCount: 0,
        // 待处理（比如审核不通过 / 待整改）
        pendingDealCount: 0
      },
      filters: {
        tagStatus: '1',
        title: null,
        slug: null,
        categoryId: null,
        tagId: null,
        articleType: null,
        articlePerm: null,
        articleStatus: null,
        commentFlag: null,
        authorId: null
      },
      categoryList: [],
      tagList: [],
      articleTypeList: [],
      articleStatusList: [],
      articlePermList: [],
      commentFlagList: [],
      tableData: [],
      tableLoading: false,
      row: null,
      total: 0,
      page: 1,
      pageSize: 5,
      previewDialogVisible: false,
      operationLogDialogVisible: false,
      auditDialogVisible: false
    }
  },
  computed: {
    isMobile() {
      return this.device === 'mobile'
    }
  },
  mounted() {
    if (this.$route.query._ts) this.filters.tagStatus = String(this.$route.query._ts)
    this.loadCategoryTree()
    this.loadTagList()
    this.loadArticleTypeList()
    this.loadArticleStatusList()
    this.loadArticlePermList()
    this.loadCommentFlagList()
    this.listTableData()
  },
  activated() {
    if (this.$route.query._ts && this.$route.query._ts !== '') {
      this.statusTabChange(this.$route.query._ts)
    } else {
      if (this.$route.query.refresh) {
        this.page = 1
        this.listTableData()
      }
    }
  },
  methods: {
    handleCurrentChange(row) {
      this.row = row
    },
    loadCategoryTree() {
      api
        .queryPublicCategoryTree()
        .then(({ data }) => {
          this.categoryList = data
        })
        .catch(() => {
          this.categoryList = []
        })
    },
    loadTagList() {
      api
        .queryPublicTagList()
        .then(({ data }) => {
          this.tagList = data
        })
        .catch(() => {
          this.tagList = []
        })
    },
    loadArticleTypeList() {
      queryConfListByDictKey({ dictKey: 'ARTICLE_TYPE_CONFIG' })
        .then((res) => {
          const { data } = res
          this.articleTypeList = data
        })
        .catch(() => {
          this.articleTypeList = []
        })
    },
    loadArticleStatusList() {
      queryConfListByDictKey({ dictKey: 'ARTICLE_STATUS_CONFIG' })
        .then((res) => {
          const { data } = res
          this.articleStatusList = data
        })
        .catch(() => {
          this.articleStatusList = []
        })
    },
    loadArticlePermList() {
      queryConfListByDictKey({ dictKey: 'ARTICLE_PERM_CONFIG' })
        .then((res) => {
          const { data } = res
          this.articlePermList = data
        })
        .catch(() => {
          this.articlePermList = []
        })
    },
    loadCommentFlagList() {
      queryConfListByDictKey({ dictKey: 'ARTICLE_COMMENT_FLAG_CONFIG' })
        .then((res) => {
          const { data } = res
          this.commentFlagList = data
        })
        .catch(() => {
          this.commentFlagList = []
        })
    },
    getArticleCoverImage(coverImageType, coverImageList) {
      if (coverImageType === 1 || coverImageType === 5) {
        return ''
      }
      if (Array.isArray(coverImageList) && coverImageList.length > 0) {
        return coverImageList[0]
      }
      return ''
    },
    // 查询
    statusTabChange(status) {
      this.page = 1
      this.filters.tagStatus = status
      this.listTableData()
    },
    search() {
      this.page = 1
      this.listTableData()
    },
    resetSearch() {
      Object.keys(this.filters).forEach((key) => {
        this.filters[key] = null
      })
      this.filters.tagStatus = 1
      this.page = 1
      this.listTableData()
    },
    handleSizeChange(size) {
      this.page = 1
      this.pageSize = size
      this.listTableData()
    },
    handlePageChange(page) {
      this.page = page
      this.listTableData()
    },
    listTableData() {
      const param = {
        ...this.filters,
        page: this.page,
        pageSize: this.pageSize
      }
      this.tableLoading = true
      api
        .pageAuditAndPublishList(param)
        .then((res) => {
          const { data } = res
          this.total = data.total
          this.tableData = data.records
        })
        .catch(() => {
          this.total = 0
          this.tableData = []
        })
        .finally(() => {
          this.tableLoading = false
          this.row = null
          this.$refs.articleTable?.setCurrentRow()
          this.loadArticleCountInfo()
        })
    },
    loadArticleCountInfo() {
      api.queryAuditAndPublishCountInfo().then((res) => {
        const { data } = res
        Object.keys(this.articleCountInfo).forEach((key) => {
          this.articleCountInfo[key] = data[key] || 0
        })
      })
    },
    // 预览
    previewArticle() {
      this.previewDialogVisible = true
      this.$nextTick(() => {
        this.$refs.previewDialogRef.initData(this.row.id)
      })
    },
    previewDone() {
      this.previewDialogVisible = false
    },
    // 查看操作日志
    showArticleLog() {
      if (this.row === null) {
        MusesMessage.error('请选择要查看的文章')
        return
      }

      this.operationLogDialogVisible = true
      this.$refs.operationLogDialog.initData(this.row.id)
    },
    showOperationLogDone() {
      this.operationLogDialogVisible = false
    },
    // 审核文章
    reviewArticle() {
      if (this.row === null) {
        MusesMessage.error('请选择要审核的文章')
        return
      }
      this.auditDialogVisible = true
      this.$refs.auditDialogRef.initData(this.row.id)
    },
    auditDone(result = false) {
      this.auditDialogVisible = false
      if (result) {
        this.listTableData()
      }
    }
  }
}
</script>

<style scoped>
.head-nav-tabs {
  position: relative;
  display: -webkit-box;
  display: -ms-flexbox;
  display: flex;
  -webkit-box-align: center;
  -ms-flex-align: center;
  align-items: center;
  height: 30px;
  margin-top: -10px;
  margin-bottom: 15px;
}
.head-nav-tabs .article-status {
  font-size: 14px;
  color: #999aaa;
  line-height: 36px;
  height: 30px;
  margin-right: 24px;
  font-weight: bold;
}
.head-nav-tabs .nav {
  display: -webkit-box;
  display: -ms-flexbox;
  display: flex;
  -ms-flex-wrap: wrap;
  flex-wrap: wrap;
  padding-left: 0;
  margin-bottom: 0;
  list-style: none;
  color: #555666;
}
.head-nav-tabs .nav li {
  padding: 0;
  margin: 0;
  list-style: none;
}
.head-nav-tabs .nav-link.active {
  color: #222226;
  background-color: transparent;
  border-radius: 0;
  font-weight: 500;
  position: relative;
}
.head-nav-tabs .nav-link:hover {
  color: #222226;
  background-color: transparent;
  border-radius: 0;
  font-weight: 500;
  position: relative;
}
.head-nav-tabs .nav-link {
  margin-right: 24px;
  font-size: 0.875rem;
  color: #999;
  padding: 0 0 10px;
  display: block;
  cursor: pointer;
}

/* 封面容器：水平、垂直居中 */
.article-cover-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 90px;
}

/* 文章封面 */
.article-cover {
  display: block;
  width: 100%;
  height: 90px;
  border-radius: 4px;
}

/* 标题和摘要容器：垂直居中 */
.article-text-wrapper {
  display: flex;
  align-items: center;
  width: 100%;
  min-height: 90px;
}

/* 文章标题 */
.article-title {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 4;
  overflow: hidden;
  overflow-wrap: break-word;
  width: 100%;
  line-height: 20px;
  max-height: 80px;
}

/* 文章摘要 */
.article-summary {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 4;
  overflow: hidden;
  overflow-wrap: break-word;
  width: 100%;
  line-height: 20px;
  max-height: 80px;
}

/* 封面加载失败时的占位区域 */
:deep(.article-cover .image-slot) {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 14px;
}
</style>
