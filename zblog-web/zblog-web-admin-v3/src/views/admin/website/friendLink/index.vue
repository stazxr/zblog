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
          :item-width="140"
        >
          <muses-search-form-item label="" prop="search-name">
            <el-input id="search-name" v-model="filters.name" clearable placeholder="网站名称" @keyup.enter="search" />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-url">
            <el-input id="search-url" v-model="filters.url" clearable placeholder="网站地址" @keyup.enter="search" />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-linkType">
            <el-select
              id="search-linkType"
              v-model="filters.linkType"
              placeholder="友链类型"
              clearable
              @change="search"
            >
              <el-option v-for="item in linkTypeList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-status">
            <el-select id="search-status" v-model="filters.status" placeholder="友链状态" clearable @change="search">
              <el-option v-for="item in statusList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-isVisible">
            <el-select
              id="search-isVisible"
              v-model="filters.isVisible"
              placeholder="是否展示"
              clearable
              @change="search"
            >
              <el-option v-for="item in visibleList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-allowFollow">
            <el-select
              id="search-allowFollow"
              v-model="filters.allowFollow"
              placeholder="是否传递SEO"
              clearable
              @change="search"
            >
              <el-option v-for="item in allowFollowList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-checkEnabled">
            <el-select
              id="search-checkEnabled"
              v-model="filters.checkEnabled"
              placeholder="健康监测"
              clearable
              @change="search"
            >
              <el-option v-for="item in checkEnabledList" :key="item.value" :label="item.name" :value="item.value" />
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
          <el-button v-if="checkPerm('LINKA001')" @click="addFriendLink" type="primary" :icon="btnPlus">新增</el-button>
          <el-button v-if="checkPerm('LINKQ002')" :disabled="row === null" @click="showDetail" :icon="btnView"
            >详情</el-button
          >
          <el-button
            v-if="checkPerm('LINKU002')"
            :disabled="row === null || row.status !== 0"
            type="primary"
            @click="auditFriendLink"
            >审核</el-button
          >
          <el-button v-if="checkPerm('LINKU001')" :disabled="row === null" @click="editFriendLink" plain :icon="btnEdit"
            >编辑</el-button
          >
          <el-button
            v-if="checkPerm('LINKD001')"
            :disabled="row === null"
            @click="deleteFriendLink"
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
        ref="friendLinkTable"
        v-loading="tableLoading"
        :data="tableData"
        highlight-current-row
        row-key="id"
        @current-change="handleCurrentChange"
      >
        <el-table-column v-if="tools.show('网站名称')" prop="name" label="网站名称" align="center">
          <template v-slot="scope">
            <div class="site-name-cell">
              <img v-if="scope.row.logo" :src="scope.row.logo" class="site-logo" alt="" />
              <span class="site-text">{{ scope.row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('网站地址')"
          :show-overflow-tooltip="true"
          prop="url"
          label="网站地址"
          align="center"
        >
          <template v-slot="scope">
            <el-link
              type="primary"
              :href="scope.row.url"
              target="_blank"
              :rel="scope.row.allowFollow ? 'noopener noreferrer' : 'nofollow noopener noreferrer'"
            >
              {{ scope.row.url }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('类型')"
          :show-overflow-tooltip="true"
          prop="linkType"
          label="类型"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <span v-if="scope.row.linkType === 1">开源伙伴</span>
            <span v-else-if="scope.row.linkType === 2">特别推荐</span>
            <span v-else-if="scope.row.linkType === 3">同行友站</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('审核状态')"
          :show-overflow-tooltip="true"
          prop="status"
          label="审核状态"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.status === 0" type="warning">审核中</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="success">审核通过</el-tag>
            <el-tag v-else-if="scope.row.status === 2" type="danger">审核拒绝</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('展示状态')"
          :show-overflow-tooltip="true"
          prop="isVisible"
          label="展示状态"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.isVisible === true" type="success">展示</el-tag>
            <el-tag v-else type="warning">隐藏</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('SEO配置')"
          :show-overflow-tooltip="true"
          prop="allowFollow"
          label="SEO配置"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.allowFollow === true" type="primary">启用</el-tag>
            <el-tag v-else type="info">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('健康检测')"
          :show-overflow-tooltip="true"
          prop="checkEnabled"
          label="健康检测"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.checkEnabled === true" type="success">开启</el-tag>
            <el-tag v-else type="warning">关闭</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('检测结果')"
          :show-overflow-tooltip="true"
          prop="checkEnabled"
          label="检测结果"
          align="center"
          width="100"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.checkEnabled === true && scope.row.checkStatus === true" type="success"
              >成功</el-tag
            >
            <el-tag v-else-if="scope.row.checkEnabled === true && scope.row.checkStatus === false" type="danger"
              >失败</el-tag
            >
            <span v-else />
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('热力值')"
          :show-overflow-tooltip="true"
          prop="hotValue"
          label="热力值"
          align="center"
          width="100"
        />
        <el-table-column
          v-if="tools.show('优先级')"
          :show-overflow-tooltip="true"
          prop="sort"
          label="优先级"
          align="center"
          width="100"
        />
        <el-table-column
          v-if="tools.show('创建时间')"
          :show-overflow-tooltip="true"
          prop="createTime"
          label="创建时间"
          align="center"
          width="150"
        />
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
          :page-sizes="[10, 20, 30, 50]"
          layout="total, prev, pager, next, sizes"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 详情 -->
    <detail-dialog ref="detailDialogRef" :dialog-visible="detailDialogVisible" @showDetailDone="showDetailDone" />
    <!-- 审核 -->
    <audit-dialog ref="auditDialogRef" :dialog-visible="auditDialogVisible" @auditDone="auditDone" />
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
import website from '@/api/website'
import { MusesMessage } from '@/plugins/muses/message'
import { ElInput, ElSelect, ElOption, ElButton, ElTable, ElTableColumn, ElLink, ElTag } from 'element-plus'
import { ElLoading } from 'element-plus'
import { usePermission } from '@/utils/usePermission'

import detailDialog from '@/views/admin/website/friendLink/template/detailDialog.vue'
import auditDialog from '@/views/admin/website/friendLink/template/auditDialog.vue'
import addOrEditDialog from '@/views/admin/website/friendLink/template/addOrEditDialog.vue'
export default {
  setup() {
    const can = usePermission()
    const checkPerm = (value) => (Array.isArray(value) ? value.some(can) : can(value))
    return {
      btnPlus,
      btnView,
      btnEdit,
      btnDelete,
      tools: useTableTools('website-friendLink', [
        '网站名称',
        '网站地址',
        '类型',
        '审核状态',
        '展示状态',
        'SEO配置',
        '健康检测',
        '检测结果',
        '热力值',
        '优先级',
        '创建时间'
      ]),
      checkPerm
    }
  },
  directives: { loading: ElLoading.directive },

  name: 'SiteFriendLink',
  components: {
    ElInput,
    ElSelect,
    ElOption,
    ElButton,
    ElTable,
    ElTableColumn,
    ElLink,
    ElTag,
    detailDialog,
    auditDialog,
    addOrEditDialog
  },
  data() {
    return {
      filters: {
        name: null,
        url: null,
        linkType: null,
        status: null,
        isVisible: null,
        allowFollow: null,
        checkEnabled: null
      },
      linkTypeList: [],
      statusList: [],
      visibleList: [],
      allowFollowList: [],
      checkEnabledList: [],
      tableData: [],
      tableLoading: false,
      row: null,
      total: 0,
      page: 1,
      pageSize: 10,
      detailDialogVisible: false,
      auditDialogVisible: false,
      addOrEditDialogTitle: null,
      addOrEditDialogVisible: false
    }
  },
  mounted() {
    this.loadLinkTypeList()
    this.loadStatusList()
    this.loadVisibleList()
    this.loadAllowFollowList()
    this.loadCheckEnabledList()
    this.listTableData()
  },
  methods: {
    handleCurrentChange(row) {
      this.row = row
    },
    loadLinkTypeList() {
      website
        .queryConfListByDictKey({ dictKey: 'FRIEND_LINK_TYPE_CONFIG' })
        .then((res) => {
          const { data } = res
          this.linkTypeList = data
        })
        .catch(() => {
          this.linkTypeList = []
        })
    },
    loadStatusList() {
      website
        .queryConfListByDictKey({ dictKey: 'FRIEND_LINK_STATUS_CONFIG' })
        .then((res) => {
          const { data } = res
          this.statusList = data
        })
        .catch(() => {
          this.statusList = []
        })
    },
    loadVisibleList() {
      website
        .queryConfListByDictKey({ dictKey: 'COMMON_VISIBLE_CONFIG' })
        .then((res) => {
          const { data } = res
          this.visibleList = data
        })
        .catch(() => {
          this.visibleList = []
        })
    },
    loadAllowFollowList() {
      website
        .queryConfListByDictKey({ dictKey: 'FRIEND_LINK_SEO_CONFIG' })
        .then((res) => {
          const { data } = res
          this.allowFollowList = data
        })
        .catch(() => {
          this.allowFollowList = []
        })
    },
    loadCheckEnabledList() {
      website
        .queryConfListByDictKey({ dictKey: 'FRIEND_LINK_CHECK_ENABLED_CONFIG' })
        .then((res) => {
          const { data } = res
          this.checkEnabledList = data
        })
        .catch(() => {
          this.checkEnabledList = []
        })
    },
    // 查询
    search() {
      this.page = 1
      this.listTableData()
    },
    resetSearch() {
      Object.keys(this.filters).forEach((key) => {
        this.filters[key] = null
      })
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
      website
        .pageFriendLinkList(param)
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
          this.$refs.friendLinkTable?.setCurrentRow()
        })
    },
    // 详情
    showDetail() {
      if (this.row === null) {
        MusesMessage.error('请选择要查看的友链')
        return
      }
      this.detailDialogVisible = true
      this.$refs.detailDialogRef.initData(this.row.id)
    },
    showDetailDone() {
      this.detailDialogVisible = false
    },
    // 审核
    auditFriendLink() {
      this.auditDialogVisible = true
      this.$refs.auditDialogRef.initData(this.row.id)
    },
    auditDone(result = false) {
      this.auditDialogVisible = false
      if (result) {
        this.listTableData()
      }
    },
    // 新增与编辑
    addFriendLink() {
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '新增友链'
      this.$refs.addOrEditDialogRef.initData()
    },
    editFriendLink() {
      if (this.row === null) {
        MusesMessage.error('请选择要编辑的友链')
        return
      }
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '编辑友链'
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
    deleteFriendLink() {
      if (this.row === null) {
        MusesMessage.error('请选择要删除的友链')
        return
      }
      MusesMessage.confirmDelete('此操作将永久删除友链【' + this.row.name + '】, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          return website.deleteFriendLink({ friendLinkId: this.row.id }).then((res) => {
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
.site-name-cell {
  display: flex;
  align-items: center; /* 垂直居中核心 */
  justify-content: center; /* 整体水平居中（因为你列是center） */
  gap: 8px; /* 图片和文字间距，比 margin 更优雅 */
}

.site-logo {
  width: 40px;
  height: 40px;
  object-fit: cover; /* 防止图片变形 */
  border-radius: 4px; /* 可选：更好看 */
}

.site-text {
  line-height: 1; /* 避免文本影响对齐 */
}
</style>
