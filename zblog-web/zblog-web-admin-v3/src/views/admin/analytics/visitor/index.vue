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
          <muses-search-form-item label="" prop="search-username">
            <el-input
              id="search-username"
              v-model="filters.username"
              clearable
              placeholder="用户名"
              @keyup.enter="search"
            />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-ip">
            <el-input id="search-ip" v-model="filters.ip" clearable placeholder="IP" @keyup.enter="search" />
          </muses-search-form-item>
          <muses-search-form-item btn btn-open-name="" btn-close-name="">
            <el-button @click="search()" type="primary">查询</el-button>
            <el-button @click="resetSearch()">重置</el-button>
          </muses-search-form-item>
        </muses-search-form>
      </div>
      <div class="crud-opts">
        <span class="crud-opts-left">
          <el-button v-if="checkPerm('VISIQ002')" :disabled="row === null" @click="showDetail" :icon="btnView"
            >详情</el-button
          >
          <muses-table-toolbar :tools="tools" @refresh="listTableData" />
        </span>
      </div>
    </div>
    <div class="components-container">
      <el-table
        :size="tools.size || undefined"
        ref="visitorTable"
        v-loading="tableLoading"
        :data="tableData"
        highlight-current-row
        row-key="id"
        @current-change="handleCurrentChange"
      >
        <el-table-column v-if="tools.show('访客')" label="访客" align="center" width="160px">
          <template v-slot="scope">
            <div class="user-info">
              <el-avatar :size="32" :src="scope.row['visitorAvatar']">
                {{ (scope.row['visitorNickname'] || '?').substring(0, 1) }}
              </el-avatar>
              <span class="nickname"> {{ scope.row['visitorNickname'] }} </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('用户名')"
          :show-overflow-tooltip="true"
          prop="username"
          label="用户名"
          align="center"
          width="120px"
        />
        <el-table-column
          v-if="tools.show('IP地址')"
          :show-overflow-tooltip="true"
          prop="ip"
          label="IP地址"
          align="center"
          width="110px"
        />
        <el-table-column
          v-if="tools.show('IP归属地')"
          :show-overflow-tooltip="true"
          prop="ipRegion"
          label="IP归属地"
          align="center"
        />
        <el-table-column
          v-if="tools.show('运营商')"
          :show-overflow-tooltip="true"
          prop="isp"
          label="运营商"
          align="center"
        />
        <el-table-column
          v-if="tools.show('浏览器')"
          :show-overflow-tooltip="true"
          prop="browser"
          label="浏览器"
          align="center"
        />
        <el-table-column
          v-if="tools.show('设备类型')"
          :show-overflow-tooltip="true"
          prop="deviceType"
          label="设备类型"
          align="center"
        />
        <el-table-column
          v-if="tools.show('首次访问时间')"
          prop="firstVisitTime"
          label="首次访问时间"
          align="center"
          width="160px"
        />
        <el-table-column
          v-if="tools.show('最近访问日期')"
          prop="lastVisitDate"
          label="最近访问日期"
          align="center"
          width="120px"
        />
        <template #empty
          ><div>
            <muses-empty description="暂无访客数据" /></div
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
  </div>
</template>

<script>
import { View as btnView } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import api from '@/api/analytics'
import { MusesMessage } from '@/plugins/muses/message'
import { ElInput, ElButton, ElTable, ElTableColumn, ElAvatar } from 'element-plus'
import { ElLoading } from 'element-plus'
import { usePermission } from '@/utils/usePermission'

import detailDialog from '@/views/admin/analytics/visitor/template/detailDialog.vue'
export default {
  setup() {
    return {
      btnView,
      tools: useTableTools('analytics-visitor', [
        '访客',
        '用户名',
        'IP地址',
        'IP归属地',
        '运营商',
        '浏览器',
        '设备类型',
        '首次访问时间',
        '最近访问日期'
      ]),
      checkPerm: usePermission()
    }
  },
  directives: { loading: ElLoading.directive },

  name: 'VisitorManagement',
  components: {
    ElInput,
    ElButton,
    ElTable,
    ElTableColumn,
    ElAvatar,
    detailDialog
  },
  data() {
    return {
      filters: {
        username: null,
        ip: null
      },
      tableData: [],
      tableLoading: false,
      row: null,
      total: 0,
      page: 1,
      pageSize: 10,
      detailDialogVisible: false
    }
  },
  mounted() {
    this.listTableData()
  },
  methods: {
    handleCurrentChange(row) {
      this.row = row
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
        .pageVisitorList(param)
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
          this.$refs.visitorTable?.setCurrentRow()
        })
    },
    // 详情
    showDetail() {
      if (this.row === null) {
        MusesMessage.error('请选择要查看的访客')
        return
      }
      this.detailDialogVisible = true
      this.$refs.detailDialogRef.initData(this.row.visitorId)
    },
    showDetailDone() {
      this.detailDialogVisible = false
    }
  }
}
</script>

<style scoped></style>
<style scoped>
.user-info {
  display: flex;
  align-items: center;
  gap: 9px;
  text-align: left;
  min-width: 0;
}
.user-info .el-avatar {
  flex: none;
  background: var(--admin-tint);
  color: var(--admin-active);
  font-size: 13px;
}
.nickname {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
</style>
