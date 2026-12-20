<template>
  <section class="operations center">
    <div class="op-head">
      <h1>文件资源管理</h1>
      <el-button :loading="busy" @click="load(page)">刷新</el-button>
    </div>
    <p>上传满 7 天且没有登记引用的文件可以回收。回收满 30 天后可手动永久删除。</p>
    <div v-if="stats" class="metrics">
      <span
        >逻辑文件 <b>{{ stats.files }}</b></span
      ><span
        >物理占用 <b>{{ size(stats.bytes) }}</b></span
      ><span
        >可回收 <b>{{ stats.unused }}</b></span
      ><span
        >回收站 <b>{{ stats.trash }}</b></span
      >
    </div>
    <div class="bar">
      <el-radio-group v-model="filter" @change="load()"
        ><el-radio-button value="all">全部资源</el-radio-button><el-radio-button value="unused">无引用</el-radio-button
        ><el-radio-button value="duplicates">重复存储</el-radio-button
        ><el-radio-button value="issues">读取异常</el-radio-button
        ><el-radio-button value="trash">回收站</el-radio-button
        ><el-radio-button v-if="has('RESMQ003')" value="logs">清理记录</el-radio-button></el-radio-group
      >
      <el-input
        v-if="filter !== 'logs'"
        v-model="keyword"
        clearable
        style="width: 220px"
        placeholder="搜索文件名"
        @clear="load()"
        @keyup.enter="load()"
      /><el-button v-if="filter !== 'logs'" type="primary" @click="load()">查询</el-button>
    </div>
    <el-alert v-if="error" type="error" :title="error" :closable="false" />
    <el-table :data="items" row-key="id" :key="filter">
      <template v-if="filter === 'logs'"
        ><el-table-column label="类型" width="125"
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
        ><el-table-column prop="operator" label="操作人 ID" min-width="130"
      /></template>
      <template v-else>
        <el-table-column label="文件" min-width="230"
          ><template #default="{ row }">
            <div class="asset">
              <el-image
                v-if="/^image\/(png|jpeg|gif|webp)$/.test(row.mime)"
                style="width: 52px; height: 44px; flex: none"
                fit="cover"
                :src="row.url"
                preview-teleported
                :preview-src-list="[row.url]"
              /><span
                >{{ row.name }}<br /><small>{{ size(row.bytes) }} · {{ row.mime }}</small></span
              >
            </div>
          </template></el-table-column
        >
        <el-table-column label="引用" width="95"
          ><template #default="{ row }"
            ><el-button link type="primary" :disabled="!has('RESMQ004')" @click="show(row)"
              >{{ row.refs }} 处</el-button
            ></template
          ></el-table-column
        >
        <el-table-column label="存储检查" min-width="150"
          ><template #default="{ row }"
            >{{ row.health || '未检查' }}<br /><small>{{ row.checked }}</small></template
          ></el-table-column
        >
        <el-table-column :label="filter === 'trash' ? '回收时间' : '上传时间'" min-width="175"
          ><template #default="{ row }">{{ row.trash || row.created }}</template></el-table-column
        >
        <el-table-column label="操作" min-width="215"
          ><template #default="{ row }">
            <el-button v-if="has('RESMU001')" link @click="act('inspect', row)">检查</el-button>
            <template v-if="row.trash"
              ><el-button v-if="has('RESMU002')" link type="primary" @click="act('restore', row)">恢复</el-button>
              <el-button
                v-if="has('RESMD002')"
                link
                type="danger"
                :disabled="Number(row.refs) > 0"
                @click="act('purge', row, '永久删除 ' + row.name + '？请先确认外部链接未使用它，此操作无法撤销。')"
                >永久删除</el-button
              ></template
            >
            <el-button
              v-else-if="has('RESMD001')"
              link
              type="danger"
              :disabled="!row.eligible || Number(row.refs) > 0"
              @click="act('trash', row, '确认将 ' + row.name + ' 移入回收站？')"
              >回收</el-button
            >
          </template></el-table-column
        ></template
      >
    </el-table>
    <div class="pager">
      <el-button :disabled="busy || page === 1" @click="load(page - 1)">上一页</el-button>第 {{ page }} 页<el-button
        :disabled="busy || !more"
        @click="load(page + 1)"
        >下一页</el-button
      >
    </div>
    <el-dialog v-model="open" append-to-body width="min(580px,94vw)" title="资源详情">
      <h3>{{ current.name || current.title }}</h3>
      <p>MD5 {{ current.md5 }}</p>
      <p>相同摘要的存储对象 {{ current.copies }} 份</p>
      <p v-if="!links.length">暂无登记引用，外部直链不在统计范围内。</p>
      <p v-for="(link, i) in links" :key="i">
        {{ business[link.kind] || '业务 ' + link.kind }} · {{ link.target }} ·
        {{ link.detail === '0' ? '当前引用' : '版本 ' + link.detail }}
      </p></el-dialog
    >
  </section>
</template>
<script setup>
defineOptions({ name: 'OpsAssets' })
import { ref } from 'vue'
import {
  ElAlert,
  ElButton,
  ElTable,
  ElTableColumn,
  ElRadioGroup,
  ElRadioButton,
  ElInput,
  ElTag,
  ElDialog,
  ElImage
} from 'element-plus'
import { useCenter } from '@/services/center'
import { usePermission } from '@/utils/usePermission'
const has = usePermission()
const { items, filter, page, busy, more, error, load, act, keyword, stats } = useCenter('assets')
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
const current = ref({}),
  open = ref(false)
import api from '@/api/center'
const links = ref([])
const business = {
  0: '用户头像',
  11: '分类封面',
  12: '主题',
  13: '页面',
  14: '评论',
  15: '文章封面',
  16: '文章正文',
  17: '随笔',
  18: '相册照片',
  19: '自动保存'
}
const size = (n) =>
  Number(n) > 1048576 ? (Number(n) / 1048576).toFixed(2) + ' MB' : (Number(n) / 1024).toFixed(1) + ' KB'
async function show(row) {
  links.value = await api.refs({ id: row.id })
  current.value = row
  open.value = true
}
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
