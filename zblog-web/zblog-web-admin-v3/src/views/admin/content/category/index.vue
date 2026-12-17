<template>
  <div class="app-container site-list">
    <div class="head-container">
      <div class="search-opts">
        <muses-search-form
          ref="searchForm"
          :model="filters"
          label-position="right"
          label-width="0"
          :offset="0"
          :item-width="160"
        >
          <muses-search-form-item label="" prop="search-name">
            <el-input id="search-name" v-model="filters.name" clearable placeholder="分类名称" @keyup.enter="search" />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-slug">
            <el-input id="search-slug" v-model="filters.slug" clearable placeholder="路径标识" @keyup.enter="search" />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-seoSearch">
            <el-select
              id="search-seoSearch"
              v-model="filters.seoSearch"
              placeholder="SEO收录状态"
              clearable
              @change="search"
            >
              <el-option v-for="item in seoSearchList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-visible">
            <el-select id="search-visible" v-model="filters.visible" placeholder="显示状态" clearable @change="search">
              <el-option v-for="item in visibleList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-enabled">
            <el-select id="search-enabled" v-model="filters.enabled" placeholder="分类状态" clearable @change="search">
              <el-option v-for="item in enabledList" :key="item.value" :label="item.name" :value="item.value" />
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
          <el-button v-if="checkPerm('CATEA001')" @click="addCategory" type="primary" :icon="btnPlus">新增</el-button>
          <el-button v-if="checkPerm('CATEQ003')" :disabled="row === null" @click="showDetail" :icon="btnView"
            >详情</el-button
          >
          <el-button v-if="checkPerm('CATEU001')" :disabled="row === null" @click="editCategory" plain :icon="btnEdit"
            >编辑</el-button
          >
          <el-button
            v-if="checkPerm('CATED001')"
            :disabled="row === null"
            @click="deleteCategory"
            type="danger"
            plain
            :icon="btnDelete"
            >删除</el-button
          >
          <muses-table-toolbar :tools="tools" @refresh="listTableData" />
        </span>
      </div>
    </div>
    <div class="components-container">
      <el-table
        :size="tools.size || undefined"
        ref="categoryTable"
        v-loading="tableLoading"
        :data="tableData"
        highlight-current-row
        row-key="id"
        :tree-props="tableProps"
        @current-change="handleCurrentChange"
      >
        <el-table-column
          v-if="tools.show('分类名称')"
          :show-overflow-tooltip="true"
          prop="name"
          label="分类名称"
          width="200"
        />
        <el-table-column
          v-if="tools.show('路径标识')"
          :show-overflow-tooltip="true"
          prop="slug"
          label="路径标识"
          width="200"
        />
        <el-table-column v-if="tools.show('封面图')" label="封面图" align="center" width="180">
          <template v-slot="scope">
            <el-image
              class="category-cover"
              :src="scope.row['imageUrl']"
              preview-teleported
              :preview-src-list="getPreviewList(scope.row)"
            >
              <template #error
                ><div class="image-slot">
                  <span v-if="scope.row['imageUrl'] === null">未配置</span>
                  <span v-else>加载失败</span>
                </div></template
              >
            </el-image>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('分类描述')"
          :show-overflow-tooltip="true"
          prop="description"
          label="分类描述"
        />
        <el-table-column
          v-if="tools.show('文章数')"
          :show-overflow-tooltip="true"
          prop="articleCount"
          label="文章数"
          align="center"
          width="100"
        />
        <el-table-column
          v-if="tools.show('前台显示')"
          :show-overflow-tooltip="false"
          prop="visible"
          label="前台显示"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.visible" type="success">展示</el-tag>
            <el-tag v-else type="warning">隐藏</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('SEO收录状态')"
          :show-overflow-tooltip="false"
          prop="seoSearch"
          label="SEO收录状态"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.seoSearch" type="success">开启</el-tag>
            <el-tag v-else type="warning">关闭</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('分类状态')"
          :show-overflow-tooltip="false"
          prop="enabled"
          label="分类状态"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.enabled" type="success">启用</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('排序')" prop="sort" label="排序" align="center" width="100">
          <template v-slot="scope">
            {{ scope.row.sort }}
          </template>
        </el-table-column>
        <template #empty
          ><div>
            <muses-empty /></div
        ></template>
      </el-table>
    </div>

    <!-- 详情 -->
    <detail-dialog ref="detailDialogRef" :dialog-visible="detailDialogVisible" @showDetailDone="showDetailDone" />
    <!-- 新增 / 编辑 -->
    <add-or-edit-dialog
      ref="addOrEditDialogRef"
      :dialog-title="addOrEditDialogTitle"
      :dialog-visible="addOrEditDialogVisible"
      @addOrEditDone="addOrEditDone"
    />
  </div>
</template>

<script>
import { Plus as btnPlus, View as btnView, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import api from '@/api/content'
import managementApi from '@/api/management'
const { queryConfListByDictKey } = managementApi
import { MusesMessage } from '@/plugins/muses/message'
import { ElInput, ElSelect, ElOption, ElButton, ElTable, ElTableColumn, ElImage, ElTag } from 'element-plus'
import { ElLoading } from 'element-plus'
import { usePermission } from '@/utils/usePermission'

import detailDialog from '@/views/admin/content/category/template/detailDialog.vue'
import addOrEditDialog from '@/views/admin/content/category/template/addOrEditDialog.vue'
export default {
  setup() {
    return {
      btnPlus,
      btnView,
      btnEdit,
      btnDelete,
      tools: useTableTools('content-category', [
        '分类名称',
        '路径标识',
        '封面图',
        '分类描述',
        '文章数',
        '前台显示',
        'SEO收录状态',
        '分类状态',
        '排序'
      ]),
      checkPerm: usePermission()
    }
  },
  directives: { loading: ElLoading.directive },

  name: 'CategoryManagement',
  components: {
    ElInput,
    ElSelect,
    ElOption,
    ElButton,
    ElTable,
    ElTableColumn,
    ElImage,
    ElTag,
    detailDialog,
    addOrEditDialog
  },
  data() {
    return {
      filters: {
        name: null,
        slug: null,
        seoSearch: null,
        visible: null,
        enabled: null
      },
      seoSearchList: [],
      visibleList: [],
      enabledList: [],
      tableData: [],
      tableLoading: false,
      tableProps: {
        children: 'children',
        hasChildren: 'hasChildren'
      },
      row: null,
      detailDialogVisible: false,
      addOrEditDialogTitle: null,
      addOrEditDialogVisible: false,
      maps: new Map()
    }
  },
  mounted() {
    this.listTableData()
    this.loadSeoSearchList()
    this.loadVisibleList()
    this.loadEnabledList()
  },
  methods: {
    handleCurrentChange(row) {
      this.row = row
    },
    loadSeoSearchList() {
      queryConfListByDictKey({ dictKey: 'COMMON_SEO_SEARCH_CONFIG' })
        .then((res) => {
          const { data } = res
          this.seoSearchList = data
        })
        .catch(() => {
          this.seoSearchList = []
        })
    },
    loadVisibleList() {
      queryConfListByDictKey({ dictKey: 'COMMON_VISIBLE_CONFIG' })
        .then((res) => {
          const { data } = res
          this.visibleList = data
        })
        .catch(() => {
          this.visibleList = []
        })
    },
    loadEnabledList() {
      queryConfListByDictKey({ dictKey: 'COMMON_ENABLED_CONFIG' })
        .then((res) => {
          const { data } = res
          this.enabledList = data
        })
        .catch(() => {
          this.enabledList = []
        })
    },
    // 查询
    search() {
      this.listTableData()
    },
    resetSearch() {
      Object.keys(this.filters).forEach((key) => {
        this.filters[key] = null
      })
      this.listTableData()
    },
    listTableData() {
      const param = { ...this.filters }
      this.tableLoading = true
      api
        .queryCategoryTree(param)
        .then((res) => {
          this.tableData = res.data
        })
        .catch(() => {
          this.tableData = []
        })
        .finally(() => {
          this.tableLoading = false
          this.row = null
          this.$refs.categoryTable?.setCurrentRow()
        })
    },
    getPreviewList(row) {
      if (row['imageUrl'] && row['imageUrl'] !== '') {
        return [row['imageUrl']]
      } else {
        return []
      }
    },
    // 详情
    showDetail() {
      if (this.row === null) {
        MusesMessage.error('请选择要查看的分类')
        return
      }
      this.detailDialogVisible = true
      this.$refs.detailDialogRef.initData(this.row.id)
    },
    showDetailDone() {
      this.detailDialogVisible = false
    },
    // 新增与编辑
    addCategory() {
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '新增分类'
      this.$refs.addOrEditDialogRef.initData()
    },
    editCategory() {
      if (this.row === null) {
        MusesMessage.error('请选择要编辑的分类')
        return
      }
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '编辑分类'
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
    deleteCategory() {
      if (this.row === null) {
        MusesMessage.error('请选择要删除的分类')
        return
      }
      MusesMessage.confirmDelete('此操作将永久删除分类【' + this.row.name + '】, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          return api.deleteCategory({ categoryId: this.row.id }).then((res) => {
            MusesMessage.success(res.message)
            this.listTableData()
          })
        })
        .catch(() => {})
    }
  }
}
</script>

<style scoped>
.category-cover {
  position: relative;
  width: 100%;
  height: 90px;
  border-radius: 4px;
}
:deep(.image-slot),
.demo-image__placeholder .image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 14px;
}
</style>
