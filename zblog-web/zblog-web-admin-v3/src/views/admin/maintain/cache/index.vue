<script setup>
import { onMounted, ref } from 'vue'
import { ElInput, ElButton, ElSelect, ElOption, ElTableColumn, ElDialog } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/dialog/style/css'
import { scan, cacheValue, deleteCache } from '@/api/maintain'
import { getOptions } from '@/api/monitor'
import { localPage } from '@/utils/localPage'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
defineOptions({ name:'CacheManagement' })
const list = ref()
const patterns = ref([])
const visible = ref(false)
const content = ref('')
const busy = ref(false)
const can = usePermission()
let order
const query = localPage(filters => scan(filters.pattern), (rows, filters) => {
  const matches = rows.filter(item => item.key.includes(filters.key || ''))
  if (order) matches.sort((a,b) => (a.ttl - b.ttl) * (order === 'ascending' ? 1 : -1))
  return matches
})
function sort(event) {
  order = event.order
  list.value.load()
}
function ttl(value) {
  if (value == null) return '—'
  if (value === -1) return '永久'
  if (value <= 0) return '已过期'
  const seconds = Math.ceil(value / 1000)
  return [Math.floor(seconds/86400)+'天', Math.floor(seconds/3600)%24+'时', Math.floor(seconds/60)%60+'分', seconds%60+'秒'].filter(v => !v.startsWith('0')).join(' ')
}
async function action(key, remove = false) {
  busy.value = true
  try {
    if (remove) {
      await message.confirm('确认删除缓存「' + key + '」？','删除缓存')
      await deleteCache(key)
      message.success('缓存已删除')
      await list.value.search()
    } else {
      const value = await cacheValue(key)
      content.value = typeof value === 'string' ? value : JSON.stringify(value, null, 2)
      visible.value = true
    }
  } catch (e) { if (e instanceof Error) message.error(e.message) }
  finally { busy.value = false }
}
onMounted(async () => {
  try { patterns.value = await getOptions('CACHE_PATTERN_CONFIG') }
  catch (e) { message.error(e.message) }
})
</script>
<template>
  <MusesList ref="list" :query="query" @sort="sort">
    <template #filters="{filters}">
      <MusesSearchFormItem>
        <ElSelect v-model="filters.pattern" placeholder="缓存类型" clearable filterable>
          <ElOption v-for="item in patterns" :key="item.value" :value="item.value" :label="item.name" />
        </ElSelect>
      </MusesSearchFormItem>
      <MusesSearchFormItem><ElInput v-model="filters.key" placeholder="KEY" clearable /></MusesSearchFormItem>
    </template>
    <template #actions="{row}">
      <ElButton v-if="can('CACHQ002')" :disabled="!row || busy" type="primary" @click="action(row.key)">查看内容</ElButton>
      <ElButton v-if="can('CACHD001')" :disabled="!row || busy" type="danger" @click="action(row.key,true)">删除缓存</ElButton>
    </template>
    <ElTableColumn prop="key" label="KEY" min-width="250" show-overflow-tooltip />
    <ElTableColumn prop="type" label="类型" width="120" />
    <ElTableColumn prop="ttl" label="TTL" width="180" sortable="custom">
      <template #default="{row}">{{ ttl(row.ttl) }}</template>
    </ElTableColumn>
  </MusesList>
  <ElDialog v-model="visible" title="缓存详情" width="min(92vw,600px)" @closed="content = ''">
    <pre>{{ content }}</pre>
  </ElDialog>
</template>
<style scoped>pre { white-space:pre-wrap; overflow-wrap:anywhere; max-height:55vh; overflow:auto }</style>
