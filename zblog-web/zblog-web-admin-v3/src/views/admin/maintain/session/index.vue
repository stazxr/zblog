<template>
  <muses-list :tools="tools" ref="list" :query="query">
    <template #filters="{ filters }">
      <muses-search-form-item>
        <el-input v-model="filters.username" placeholder="用户名" clearable />
      </muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="can('SESSD001')" type="danger" :disabled="!row || busy" @click="remove(row)">踢出</el-button>
    </template>
    <el-table-column
      :width="tools.widths['username']"
      v-if="tools.show('username')"
      prop="username"
      label="用户名"
      min-width="120"
    />
    <el-table-column
      :width="tools.widths['accessTokenId']"
      v-if="tools.show('accessTokenId')"
      prop="accessTokenId"
      label="短令牌"
      min-width="180"
      show-overflow-tooltip
    />
    <el-table-column
      :width="tools.widths['refreshTokenId']"
      v-if="tools.show('refreshTokenId')"
      prop="refreshTokenId"
      label="长令牌"
      min-width="180"
      show-overflow-tooltip
    />
    <el-table-column
      v-for="(label, key) in tools.visible({ loginTime: '登录时间', renewTime: '续签时间', lastAccessTime: '上次访问时间' })"
      :key="key"
      :label="label"
      :width="tools.widths[label] ?? 170"
    >
      <template #default="{ row }">{{ format(row[key]) }}</template>
    </el-table-column>
  </muses-list>
</template>
<script setup>
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import { ref } from 'vue'
import { ElInput, ElButton, ElTableColumn } from 'element-plus'
import { sessions, kickout } from '@/services/maintain'
import { localPage } from '@/utils/localPage'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
defineOptions({ name: 'SessionManagement' })
const list = ref()
const busy = ref(false)
const can = usePermission()
const query = localPage(sessions, (rows, filters) =>
  rows.filter((row) => (row.username || '').includes(filters.username || ''))
)
function format(value) {
  if (!value) return '—'
  const date = new Date(/^\d+$/.test(String(value)) ? Number(value) : String(value).replace(' ', 'T'))
  return Number.isNaN(date.getTime()) ? '—' : date.toLocaleString('zh-CN', { hour12: false })
}
async function remove(row) {
  busy.value = true
  try {
    await message.confirm('确认踢出用户「' + row.username + '」？', '结束会话')
    await kickout(row.userId)
    message.success('会话已结束')
    await list.value.search()
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  } finally {
    busy.value = false
  }
}

const tools = useTableTools('session', {
  username: '用户名',
  accessTokenId: '短令牌',
  refreshTokenId: '长令牌',
  loginTime: '登录时间',
  renewTime: '续签时间',
  lastAccessTime: '上次访问时间'
})
</script>
