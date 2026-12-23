<template>
  <muses-list :tools="tools" ref="list" :query="query">
    <template #filters="{ filters }">
      <muses-search-form-item>
        <el-input v-model="filters.username" placeholder="用户名" clearable />
      </muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-perm="'SESSD001'" type="danger" :disabled="!canKickout(row) || kickoutLoading" @click="remove(row)"
        >踢出</el-button
      >
    </template>
    <el-table-column v-if="tools.show('username')" v-bind="tools.column('username')" min-width="120" />
    <el-table-column
      v-if="tools.show('accessTokenId')"
      v-bind="tools.column('accessTokenId')"
      min-width="180"
      show-overflow-tooltip
    />
    <el-table-column
      v-if="tools.show('refreshTokenId')"
      v-bind="tools.column('refreshTokenId')"
      min-width="180"
      show-overflow-tooltip
    />
    <el-table-column
      v-for="(label, key) in tools.visible({
        loginTime: '登录时间',
        renewTime: '续签时间',
        lastAccessTime: '上次访问时间'
      })"
      :key="key"
      :label="label"
      :width="tools.widths[key] ?? 170"
    >
      <template #default="{ row }">
        {{ format(row[key]) }}
      </template>
    </el-table-column>
  </muses-list>
</template>
<script setup>
defineOptions({ name: 'Session' })

import { sessions, kickout } from '@/services/maintain'
import { localPage } from '@/utils/localPage'
import { useSession } from '@/stores/session'

const session = useSession()
const list = ref()
const kickoutLoading = ref(false)

const tools = useTableTools('session', {
  username: '用户名',
  accessTokenId: '短令牌',
  refreshTokenId: '长令牌',
  loginTime: '登录时间',
  renewTime: '续签时间',
  lastAccessTime: '上次访问时间'
})

const query = localPage(sessions, (rows, filters) =>
  rows.filter((row) => (row.username || '').includes(filters.username || ''))
)

function format(value) {
  if (!value) return '—'
  const date = new Date(/^\d+$/.test(String(value)) ? Number(value) : String(value).replace(' ', 'T'))
  return Number.isNaN(date.getTime()) ? '—' : date.toLocaleString('zh-CN', { hour12: false })
}

function canKickout(row) {
  return row?.userId != null && session.user?.id != null && String(row.userId) !== String(session.user.id)
}

// 踢出用户
async function remove(row) {
  if (!canKickout(row) || kickoutLoading.value) return
  try {
    kickoutLoading.value = true
    await MusesMessage.confirm('确认踢出用户「' + row.username + '」？', '结束会话')
    await kickout(row.userId)
    MusesMessage.success('会话已结束')
    await list.value.refresh()
  } catch (e) {
    if (e instanceof Error) MusesMessage.error(e.message)
  } finally {
    kickoutLoading.value = false
  }
}
</script>
