<script setup>
import { ref } from 'vue'
import { ElInput, ElButton, ElTableColumn } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import { sessions, kickout } from '@/api/maintain'
import { localPage } from '@/utils/localPage'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
defineOptions({ name:'SessionManagement' })
const list = ref()
const busy = ref(false)
const can = usePermission()
const query = localPage(sessions, (rows, filters) =>
  rows.filter(row => (row.username || '').includes(filters.username || '')))
function format(value) {
  if (!value) return '—'
  return new Date(Number(value)).toLocaleString('zh-CN', { hour12:false })
}
async function remove(row) {
  busy.value = true
  try {
    await message.confirm('确认踢出用户「' + row.username + '」？','结束会话')
    await kickout(row.userId)
    message.success('会话已结束')
    await list.value.search()
  } catch (e) { if (e instanceof Error) message.error(e.message) }
  finally { busy.value = false }
}
</script>
<template>
  <MusesList ref="list" :query="query">
    <template #filters="{filters}">
      <MusesSearchFormItem><ElInput v-model="filters.username" placeholder="用户名" clearable /></MusesSearchFormItem>
    </template>
    <template #actions="{row}">
      <ElButton v-if="can('SESSD001')" type="danger" :disabled="!row || busy" @click="remove(row)">踢出</ElButton>
    </template>
    <ElTableColumn prop="username" label="用户名" min-width="120" />
    <ElTableColumn prop="accessTokenId" label="短令牌" min-width="180" show-overflow-tooltip />
    <ElTableColumn prop="refreshTokenId" label="长令牌" min-width="180" show-overflow-tooltip />
    <ElTableColumn v-for="(label,key) in {loginTime:'登录时间',renewTime:'续签时间'}" :key="key" :label="label" width="170">
      <template #default="{row}">{{ format(row[key]) }}</template>
    </ElTableColumn>
  </MusesList>
</template>
