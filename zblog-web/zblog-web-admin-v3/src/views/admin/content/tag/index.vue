<template>
  <div class="app-container site-list">
    <div class="head-container">
      <div class="search-opts">
        <muses-search-form ref="searchForm" :model="filters" label-position="right" label-width="0" :offset="0" :item-width="140">
          <muses-search-form-item label="" prop="search-name">
            <el-input id="search-name" v-model="filters.name" clearable placeholder="标签名称" @keyup.enter="search" />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-slug">
            <el-input id="search-slug" v-model="filters.slug" clearable placeholder="路径标识" @keyup.enter="search" />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-seoSearch">
            <el-select id="search-seoSearch" v-model="filters.seoSearch" placeholder="SEO收录状态" clearable @change="search">
              <el-option v-for="item in seoSearchList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-enabled">
            <el-select id="search-enabled" v-model="filters.enabled" placeholder="标签状态" clearable @change="search">
              <el-option v-for="item in enabledList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item btn btn-open-name="" btn-close-name="">
            <el-button type="success" @click="search()">查 询</el-button>
            <el-button type="warning" @click="resetSearch()">重 置</el-button>
          </muses-search-form-item>
        </muses-search-form>
      </div>
      <div class="crud-opts">
        <span class="crud-opts-left">
          <el-button v-if="checkPerm('TAGSA001')" type="success" @click="addTag">新增</el-button>
          <el-button v-if="checkPerm('TAGSQ002')" :disabled="row === null" type="info" @click="showDetail">详情</el-button>
          <el-button v-if="checkPerm('TAGSU001')" :disabled="row === null" type="primary" @click="editTag">编辑</el-button>
          <el-button v-if="checkPerm('TAGSD001')" :disabled="row === null" type="danger" @click="deleteTag">删除</el-button>
        </span>
      </div>
    </div>
    <div class="components-container">
      <el-table
        ref="tagTable"
        v-loading="tableLoading"
        :data="tableData"
        :header-cell-style="{background:'#FAFAFA'}"
        highlight-current-row
        row-key="id"
        border
        @current-change="handleCurrentChange"
      >
        <el-table-column :show-overflow-tooltip="true" prop="name" label="标签名称" />
        <el-table-column :show-overflow-tooltip="true" prop="slug" label="路径标识" />
        <el-table-column :show-overflow-tooltip="true" prop="seoTitle" label="SEO标题" />
        <el-table-column :show-overflow-tooltip="true" prop="seoKeywords" label="SEO关键字" />
        <el-table-column :show-overflow-tooltip="true" prop="seoDescription" label="SEO描述" />
        <el-table-column :show-overflow-tooltip="true" prop="articleCount" label="文章数" align="center" width="100" />
        <el-table-column :show-overflow-tooltip="false" prop="seoSearch" label="SEO收录状态" align="center" width="100">
          <template v-slot="scope">
            <el-tag v-if="scope.row.seoSearch" type="success">开启</el-tag>
            <el-tag v-else type="warning">关闭</el-tag>
          </template>
        </el-table-column>
        <el-table-column :show-overflow-tooltip="false" prop="enabled" label="标签状态" align="center" width="100">
          <template v-slot="scope">
            <el-tag v-if="scope.row.enabled" type="success">启用</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
        </el-table-column>
        <template #empty><div>
          <muses-empty />
        </div></template>
      </el-table>
      <div class="pagination-container">
        <muses-pagination
          :total="total"
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 50]"
          layout="total, prev, pager, next, sizes"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 详情 -->
    <detailDialog
      ref="detailDialogRef"
      :dialog-visible="detailDialogVisible"
      @showDetailDone="showDetailDone"
    />
    <!-- 新增 / 编辑 -->
    <addOrEditDialog
      ref="addOrEditDialogRef"
      :dialog-title="addOrEditDialogTitle"
      :dialog-visible="addOrEditDialogVisible"
      @addOrEditDone="addOrEditDone"
    />
  </div>
</template>

<script>
import * as api from '@/api/content'
import '@/assets/site-list.css'
import { queryConfListByDictKey } from '@/api/management'
import { MusesMessage } from '@/plugins/muses/message'
import { ElInput, ElSelect, ElOption, ElButton, ElTable, ElTableColumn, ElTag } from 'element-plus'
import { ElLoading } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/option/style/css'
import 'element-plus/es/components/button/style/css'
import 'element-plus/es/components/table/style/css'
import 'element-plus/es/components/table-column/style/css'
import 'element-plus/es/components/tag/style/css'
import 'element-plus/es/components/loading/style/css'
import { usePermission } from '@/utils/usePermission'

import detailDialog from '@/views/admin/content/tag/template/detailDialog.vue'
import addOrEditDialog from '@/views/admin/content/tag/template/addOrEditDialog.vue'
export default {
  setup() { return { checkPerm:usePermission() } },
  directives: { loading: ElLoading.directive },

  name: 'TagManagement',
  components: {
    ElInput, ElSelect, ElOption, ElButton, ElTable, ElTableColumn, ElTag,
    detailDialog,
    addOrEditDialog
  },
  data() {
    return {
      filters: {
        name: null,
        slug: null,
        seoSearch: null,
        enabled: null
      },
      seoSearchList: [],
      enabledList: [],
      tableData: [],
      tableLoading: false,
      row: null,
      total: 0,
      page: 1,
      pageSize: 10,
      detailDialogVisible: false,
      addOrEditDialogTitle: null,
      addOrEditDialogVisible: false
    }
  },
  mounted() {
    this.loadSeoSearchList()
    this.loadEnabledList()
    this.listTableData()
  },
  methods: {
    handleCurrentChange(row) {
      this.row = row
    },
    loadSeoSearchList() {
      queryConfListByDictKey({ dictKey: 'COMMON_SEO_SEARCH_CONFIG' }).then(res => {
        const { data } = res
        this.seoSearchList = data
      }).catch(() => {
        this.seoSearchList = []
      })
    },
    loadEnabledList() {
      queryConfListByDictKey({ dictKey: 'COMMON_ENABLED_CONFIG' }).then(res => {
        const { data } = res
        this.enabledList = data
      }).catch(() => {
        this.enabledList = []
      })
    },
    // 查询
    search() {
      this.page = 1
      this.listTableData()
    },
    resetSearch() {
      Object.keys(this.filters).forEach(key => { this.filters[key] = null })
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
        ... this.filters,
        page: this.page,
        pageSize: this.pageSize
      }
      this.tableLoading = true
      api.pageTagList(param).then(res => {
        const { data } = res
        this.total = data.total
        this.tableData = data.records
      }).catch(() => {
        this.total = 0
        this.tableData = []
      }).finally(() => {
        this.tableLoading = false
        this.row = null
        this.$refs.tagTable?.setCurrentRow()
      })
    },
    // 详情
    showDetail() {
      if (this.row === null) {
        MusesMessage.error('请选择要查看的标签')
        return
      }
      this.detailDialogVisible = true
      this.$refs.detailDialogRef.initData(this.row.id)
    },
    showDetailDone() {
      this.detailDialogVisible = false
    },
    // 新增与编辑
    addTag() {
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '新增标签'
      this.$refs.addOrEditDialogRef.initData()
    },
    editTag() {
      if (this.row === null) {
        MusesMessage.error('请选择要编辑的标签')
        return
      }
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '编辑标签'
      this.$refs.addOrEditDialogRef.initData(this.row.id)
    },
    addOrEditDone(result = false) {
      this.addOrEditDialogTitle = null
      this.addOrEditDialogVisible = false
      if (result) {
        this.listTableData()
      }
    },
    // 删除
    deleteTag() {
      if (this.row === null) {
        MusesMessage.error('请选择要删除的标签')
        return
      }
      MusesMessage.confirm('此操作将永久删除标签【' + this.row.name + '】, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        return api.deleteTag({ tagId: this.row.id }).then(res => {
          MusesMessage.success(res.message)
          this.listTableData()
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>

</style>
