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
          <muses-search-form-item label="" prop="search-visitorId">
            <el-input
              id="search-visitorId"
              v-model="filters.visitorId"
              clearable
              placeholder="访客id"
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
          <el-button v-if="checkPerm('VISLQ002')" :disabled="row === null" @click="showDetail" :icon="btnView"
            >详情</el-button
          >
          <muses-table-toolbar :tools="tools" @refresh="listTableData" />
        </span>
      </div>
    </div>
    <div class="components-container">
      <el-table
        :size="tools.size || undefined"
        ref="visitorLogTable"
        v-loading="tableLoading"
        :data="tableData"
        highlight-current-row
        row-key="id"
        @current-change="handleCurrentChange"
      >
        <el-table-column v-if="tools.show('访客')" label="访客" width="160px" align="center">
          <template v-slot="scope">
            <div class="user-info">
              <el-avatar :size="32" :src="scope.row.visitorAvatar">
                {{ (scope.row.visitorNickname || '?').substring(0, 1) }}
              </el-avatar>
              <span class="nickname"> {{ scope.row.visitorNickname }} </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('访问页面')"
          prop="title"
          label="访问页面"
          show-overflow-tooltip
          align="center"
        />
        <el-table-column
          v-if="tools.show('访问路径')"
          prop="path"
          label="访问路径"
          show-overflow-tooltip
          align="center"
        />
        <el-table-column v-if="tools.show('类型')" prop="type" label="类型" align="center">
          <template v-slot="scope">
            <el-tag size="small">
              {{ scope.row.type || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('来源')" prop="referer" label="来源" show-overflow-tooltip align="center" />
        <el-table-column v-if="tools.show('地区')" prop="ipRegion" label="地区" show-overflow-tooltip align="center" />
        <el-table-column v-if="tools.show('浏览器')" prop="browser" label="浏览器" align="center" />
        <el-table-column v-if="tools.show('设备')" prop="deviceType" label="设备" align="center" />
        <el-table-column v-if="tools.show('访问时间')" prop="visitTime" label="访问时间" width="160px" align="center" />
        <template #empty
          ><div>
            <muses-empty description="暂无访客日志数据" /></div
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
import { ElInput, ElButton, ElTable, ElTableColumn, ElAvatar, ElTag } from 'element-plus'
import { ElLoading } from 'element-plus'
import { usePermission } from '@/utils/usePermission'

import detailDialog from '@/views/admin/analytics/visitorLog/template/detailDialog.vue'
export default {
  setup() {
    return {
      btnView,
      tools: useTableTools('analytics-visitorLog', [
        '访客',
        '访问页面',
        '访问路径',
        '类型',
        '来源',
        '地区',
        '浏览器',
        '设备',
        '访问时间'
      ]),
      checkPerm: usePermission()
    }
  },
  directives: { loading: ElLoading.directive },

  name: 'VisitorLogManagement',
  components: {
    ElInput,
    ElButton,
    ElTable,
    ElTableColumn,
    ElAvatar,
    ElTag,
    detailDialog
  },
  data() {
    return {
      filters: {
        visitorId: null,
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
        .pageVisitorLogList(param)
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
          this.$refs.visitorLogTable?.setCurrentRow()
        })
    },
    // 详情
    showDetail() {
      if (this.row === null) {
        MusesMessage.error('请选择要查看的访客日志')
        return
      }
      this.detailDialogVisible = true
      this.$refs.detailDialogRef.initData(this.row.id)
    },
    showDetailDone() {
      this.detailDialogVisible = false
    }
  }
}
</script>

<style scoped>
.user-info {
  display: flex;
  align-items: center;
  justify-content: center;
}

.nickname {
  margin-left: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.barrage-content {
  display: inline-block;
  padding: 4px 10px;
  background: #303133;
  border-radius: 14px;
  line-height: 20px;
  max-width: 100%;
  word-break: break-all;
}
</style>
