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
          <muses-search-form-item label="" prop="search-word">
            <el-input id="search-word" v-model="filters.word" clearable placeholder="敏感词" @keyup.enter="search" />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-status">
            <el-select id="search-status" v-model="filters.status" placeholder="敏感词状态" clearable @change="search">
              <el-option v-for="item in statusList" :key="item.value" :label="item.name" :value="item.value" />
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
          <el-button v-if="checkPerm('SEWDA001')" @click="addSensitiveWord" type="primary" :icon="btnPlus"
            >新增</el-button
          >
          <el-button
            v-if="checkPerm('SEWDU001')"
            :disabled="row === null"
            @click="editSensitiveWord"
            plain
            :icon="btnEdit"
            >编辑</el-button
          >
          <el-button
            v-if="checkPerm('SEWDD001')"
            :disabled="row === null"
            @click="deleteSensitiveWord"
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
        ref="sensitiveWordTable"
        v-loading="tableLoading"
        :data="tableData"
        highlight-current-row
        row-key="id"
        @current-change="handleCurrentChange"
      >
        <el-table-column
          v-if="tools.show('敏感词')"
          :show-overflow-tooltip="true"
          prop="word"
          label="敏感词"
          align="center"
        />
        <el-table-column
          v-if="tools.show('敏感词类型')"
          :show-overflow-tooltip="true"
          prop="type"
          label="敏感词类型"
          align="center"
          width="180px"
        />
        <el-table-column v-if="tools.show('风险等级')" label="风险等级" align="center" width="120px">
          <template v-slot="scope">
            <el-tag v-if="scope.row.level === 1">低</el-tag>
            <el-tag v-if="scope.row.level === 2">中</el-tag>
            <el-tag v-if="scope.row.level === 3">高</el-tag>
            <span v-else />
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('敏感词状态')" label="敏感词状态" align="center" width="120px">
          <template v-slot="scope">
            <el-tag v-if="scope.row.status === 0">启用</el-tag>
            <el-tag v-if="scope.row.status === 1">禁用</el-tag>
            <span v-else />
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('备注')"
          :show-overflow-tooltip="true"
          prop="remark"
          label="备注"
          align="center"
        />
        <el-table-column
          v-if="tools.show('创建用户')"
          :show-overflow-tooltip="true"
          prop="createUsername"
          label="创建用户"
          align="center"
          width="120px"
        />
        <el-table-column
          v-if="tools.show('创建时间')"
          :show-overflow-tooltip="true"
          prop="createTime"
          label="创建时间"
          align="center"
          width="160px"
        />
        <el-table-column
          v-if="tools.show('更新用户')"
          :show-overflow-tooltip="true"
          prop="updateUsername"
          label="更新用户"
          align="center"
          width="120px"
        />
        <el-table-column
          v-if="tools.show('更新时间')"
          :show-overflow-tooltip="true"
          prop="updateTime"
          label="更新时间"
          align="center"
          width="160px"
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
import { Plus as btnPlus, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import api from '@/api/audit'
import managementApi from '@/api/management'
const { queryConfListByDictKey } = managementApi
import { MusesMessage } from '@/plugins/muses/message'
import { ElInput, ElSelect, ElOption, ElButton, ElTable, ElTableColumn, ElTag } from 'element-plus'
import { ElLoading } from 'element-plus'
import { usePermission } from '@/utils/usePermission'

import addOrEditDialog from '@/views/admin/audit/sensitiveWord/template/addOrEditDialog.vue'
export default {
  setup() {
    return {
      btnPlus,
      btnEdit,
      btnDelete,
      tools: useTableTools('audit-sensitiveWord', [
        '敏感词',
        '敏感词类型',
        '风险等级',
        '敏感词状态',
        '备注',
        '创建用户',
        '创建时间',
        '更新用户',
        '更新时间'
      ]),
      checkPerm: usePermission()
    }
  },
  directives: { loading: ElLoading.directive },

  name: 'SensitiveWordManagement',
  components: {
    ElInput,
    ElSelect,
    ElOption,
    ElButton,
    ElTable,
    ElTableColumn,
    ElTag,
    addOrEditDialog
  },
  data() {
    return {
      filters: {
        word: null,
        status: null
      },
      statusList: [],
      tableData: [],
      tableLoading: false,
      row: null,
      total: 0,
      page: 1,
      pageSize: 10,
      detailDialogVisible: false,
      addOrEditDialogTitle: null,
      addOrEditDialogVisible: false,
      authRoleDialogTitle: null,
      authRoleDialogVisible: false
    }
  },
  mounted() {
    this.loadStatusList()
    this.listTableData()
  },
  methods: {
    handleCurrentChange(row) {
      this.row = row
    },
    loadStatusList() {
      queryConfListByDictKey({ dictKey: 'SENSITIVE_WORD_STATUS_CONFIG' })
        .then((res) => {
          const { data } = res
          this.statusList = data
        })
        .catch(() => {
          this.statusList = []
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
      api
        .pageSensitiveWordList(param)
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
          this.$refs.sensitiveWordTable?.setCurrentRow()
        })
    },
    // 新增与编辑
    addSensitiveWord() {
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '新增敏感词'
      this.$refs.addOrEditDialogRef.initData()
    },
    editSensitiveWord() {
      if (this.row === null) {
        MusesMessage.error('请选择要编辑的敏感词')
        return
      }
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '编辑敏感词'
      this.$refs.addOrEditDialogRef.initData(this.row)
    },
    addOrEditDone(result = false) {
      this.addOrEditDialogTitle = null
      this.addOrEditDialogVisible = false
      if (result) {
        this.listTableData()
      }
    },
    // 删除
    deleteSensitiveWord() {
      if (this.row === null) {
        MusesMessage.error('请选择要删除的敏感词')
        return
      }
      MusesMessage.confirmDelete('此操作将永久删除敏感词【' + this.row.word + '】, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          return api.deleteSensitiveWord({ sensitiveWordId: this.row.id }).then((res) => {
            MusesMessage.success(res.message)
            this.listTableData()
          })
        })
        .catch(() => {})
    }
  }
}
</script>

<style scoped></style>
