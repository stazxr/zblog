<template>
  <muses-list ref="list" :query="query" :tools="tools">
    <template #filters="{ filters }">
      <muses-search-form-item>
        <el-select v-model="filters.scope" clearable placeholder="全部模块">
          <el-option v-for="(label, key) in modules" :key="key" :value="key" :label="label" />
        </el-select>
      </muses-search-form-item>
      <muses-search-form-item>
        <el-input v-model.trim="filters.businessId" placeholder="业务编号" clearable maxlength="20" />
      </muses-search-form-item>
      <muses-search-form-item>
        <el-input v-model.trim="filters.traceId" placeholder="请求流水号" clearable />
      </muses-search-form-item>
    </template>
    <template #actions>
      <span class="audit-tip">最多展示最近 200 条变更，点击业务编号或流水号可筛选相关记录。</span>
    </template>
    <el-table-column v-if="tools.show('created')" v-bind="tools.column('created')" min-width="175" />
    <el-table-column v-if="tools.show('scope')" v-bind="tools.column('scope')" min-width="105">
      <template #default="{ row }">{{ modules[row.scope] || row.scope }}</template>
    </el-table-column>
    <el-table-column v-if="tools.show('actionName')" v-bind="tools.column('actionName')" min-width="95" />
    <el-table-column v-if="tools.show('businessId')" v-bind="tools.column('businessId')" min-width="190">
      <template #default="{ row }">
        <el-button
          v-if="row.businessId"
          link
          type="primary"
          @click="list.searchWith({ scope: row.scope, businessId: row.businessId })"
          >{{ row.businessId }}</el-button
        >
        <span v-else>—</span>
      </template>
    </el-table-column>
    <el-table-column
      v-if="tools.show('operator')"
      v-bind="tools.column('operator')"
      min-width="110"
      show-overflow-tooltip
    />
    <el-table-column
      v-if="tools.show('fieldName')"
      v-bind="tools.column('fieldName')"
      min-width="140"
      show-overflow-tooltip
    />
    <el-table-column
      v-if="tools.show('oldValue')"
      v-bind="tools.column('oldValue')"
      min-width="150"
      show-overflow-tooltip
    />
    <el-table-column
      v-if="tools.show('newValue')"
      v-bind="tools.column('newValue')"
      min-width="150"
      show-overflow-tooltip
    >
      <template #default="{ row }"
        ><span class="new-value">{{ row.newValue ?? '—' }}</span></template
      >
    </el-table-column>
    <el-table-column v-if="tools.show('traceId')" v-bind="tools.column('traceId')" min-width="190">
      <template #default="{ row }">
        <el-button v-if="row.traceId" link type="primary" @click="list.searchWith({ traceId: row.traceId })">{{
          row.traceId
        }}</el-button>
        <span v-else>—</span>
      </template>
    </el-table-column>
  </muses-list>
</template>

<script setup>
import logApi from '@/api/log'
import { localPage } from '@/utils/localPage'

defineOptions({ name: 'LogAudit' })

const list = ref()
const tools = useTableTools('logAudit', {
  created: '变更时间',
  scope: '业务模块',
  actionName: '操作',
  businessId: '业务编号',
  operator: '操作人',
  fieldName: '字段',
  oldValue: '修改前',
  newValue: '修改后',
  traceId: '流水号'
})
const modules = {
  admin: '后台配置',
  system: '系统配置',
  logs: '日志策略',
  log_alert: '告警策略',
  user: '用户',
  role: '角色',
  permission: '权限',
  grant: '角色授权',
  member: '角色成员'
}

const query = localPage(
  (filters) => {
    if (filters.businessId && !/^\d{1,20}$/.test(filters.businessId)) throw new Error('业务编号请输入 1 至 20 位数字')
    return logApi.logCenter('audit', filters)
  },
  (rows) => rows
)
</script>

<style scoped>
.audit-tip {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  line-height: 1.6;
}
.new-value {
  color: var(--el-color-primary);
}
</style>
