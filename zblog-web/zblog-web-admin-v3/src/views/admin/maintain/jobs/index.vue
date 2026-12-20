<template>
  <section class="operations center">
    <div class="op-head">
      <h1>任务管理中心</h1>
      <el-button :loading="busy" @click="load(page)">刷新</el-button>
    </div>
    <p>每 30 秒检查到期文章，每 5 分钟采集文章统计。重新采样只更新当天数据。</p>

    <div class="bar">
      <el-radio-group v-model="filter" @change="load()"
        ><el-radio-button value="all">定时发布</el-radio-button
        ><el-radio-button value="failed">发布失败</el-radio-button
        ><el-radio-button value="runs">采样与执行记录</el-radio-button></el-radio-group
      >
    </div>
    <el-alert v-if="error" type="error" :title="error" :closable="false" />
    <el-table :data="items" row-key="id">
      <el-table-column label="类型" width="125"
        ><template #default="{ row }">{{ kinds[row.kind] || row.kind }}</template></el-table-column
      >
      <el-table-column prop="target" label="关联编号" min-width="175" />
      <el-table-column prop="created" label="时间" min-width="175" />
      <el-table-column prop="detail" label="内容" min-width="200" />
      <el-table-column label="状态" width="110"
        ><template #default="{ row }"
          ><el-tag :type="['3', '失败', '无法读取'].includes(row.result) ? 'danger' : 'info'">{{
            states[row.result] || row.result
          }}</el-tag></template
        ></el-table-column
      ><el-table-column v-if="filter !== 'runs'" prop="retries" label="重试次数" width="100" />
      <el-table-column v-if="has('TASKU001')" label="操作" width="110"
        ><template #default="{ row }">
          <el-button
            v-if="row.result === '3' || (row.kind === 'sample' && row.result === '失败')"
            link
            type="primary"
            @click="act('retry', row, '确认重新执行此任务？')"
            >重试</el-button
          ></template
        ></el-table-column
      >
    </el-table>
    <div class="pager">
      <el-button :disabled="busy || page === 1" @click="load(page - 1)">上一页</el-button>第 {{ page }} 页<el-button
        :disabled="busy || !more"
        @click="load(page + 1)"
        >下一页</el-button
      >
    </div>
  </section>
</template>
<script setup>
defineOptions({ name: 'OpsJobs' })
import { ElAlert, ElButton, ElTable, ElTableColumn, ElRadioGroup, ElRadioButton, ElTag } from 'element-plus'
import { useCenter } from '@/services/center'
import { usePermission } from '@/utils/usePermission'
const has = usePermission()
const { items, filter, page, busy, more, error, load, act } = useCenter('jobs')
const kinds = {
  timing: '定时发布',
  publish: '发布执行',
  retry: '重试',
  sample: '统计采样',
  trash: '回收',
  restore: '恢复',
  inspect: '检查',
  purge: '永久删除',
  scan: '定时清理'
}
const states = { '-1': '待审核', 0: '待发布', 1: '执行中', 2: '已发布', 3: '失败', 4: '已取消' }
</script>
<style scoped>
.bar,
.pager,
.metrics,
.asset {
  display: flex;
  align-items: center;
  gap: 12px;
}
.bar,
.metrics {
  flex-wrap: wrap;
  margin: 18px 0;
}
.metrics span {
  flex: 1;
  padding: 16px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
  white-space: nowrap;
}
.metrics b,
strong {
  color: var(--el-color-primary);
}
.pager {
  margin-top: 20px;
  justify-content: flex-end;
}
small {
  color: var(--el-text-color-secondary);
}
</style>
