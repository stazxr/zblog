<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { ElButton, ElTableColumn, ElInput, ElOption, ElSelect } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import { useRoute } from 'vue-router'
import { request } from '@/utils/request'
import { getOptions } from '@/api/monitor'
import { definitions,choices } from '@/components/system/definitions'
import { MusesMessage as message } from '@/plugins/muses/message'
defineOptions({ name:'RoleMembers' })
const route = useRoute()
const roleId = route.query.businessId
const adding = ref(false)
const selected = ref([])
const busy = ref(false)
const dicts = reactive({})
const config = definitions.user
const table = computed(() => ({ rowKey:'id', onSelectionChange:rows => { selected.value = rows } }))
function selectable(row) {
  return !adding.value || !row.roleIds?.some(id => String(id) === String(roleId))
}
function query(params) {
  return request({ url:'users/pageListOfPublic', params:adding.value ? params : { ...params, roleId } })
}
function switchMode(value) {
  selected.value = []
  adding.value = value
}
async function submit() {
  if (!selected.value.length || busy.value) return
  busy.value = true
  const userIds = selected.value.map(row => row.id)
  try {
    const verb = adding.value ? '添加' : '移除'
    await message.confirm('确认' + verb + '选中的 ' + userIds.length + ' 位成员？',verb + '角色成员')
    await request({ url:adding.value ? 'roles/batchAddUserRole' : 'roles/batchDeleteUserRole', method:'post', data:{ roleId,userIds } })
    message.success('成员已更新')
    switchMode(false)
    generation.value++
  } catch (e) { if (e instanceof Error) message.error(e.message) }
  finally { busy.value = false }
}
const generation = ref(0)
onMounted(() => {
  for (const [key,dict] of Object.entries(config.dicts)) getOptions(dict).then(rows => { dicts[key] = rows }).catch(e => message.error(e.message))
})
</script>
<template>
  <section v-if="roleId && route.query.type === 'role'">
    <h3>{{ route.query.roleName }} · {{ adding ? '选择用户' : '角色成员' }}</h3>
    <MusesList :key="generation + ':' + adding" :query="query" :table-props="table">
      <template #filters="{filters}">
        <MusesSearchFormItem v-for="key in config.filters" :key="key">
          <ElSelect v-if="config.dicts[key]" v-model="filters[key]" :placeholder="config.columns[key]" clearable>
            <ElOption v-for="item in dicts[key]" :key="item.value" :value="item.value" :label="item.name" />
          </ElSelect>
          <ElInput v-else v-model="filters[key]" :placeholder="config.columns[key]" clearable />
        </MusesSearchFormItem>
      </template>
      <template #actions>
        <ElButton :disabled="busy" @click="switchMode(!adding)">{{ adding ? '返回成员列表' : '新增成员' }}</ElButton>
        <ElButton :type="adding ? 'primary' : 'danger'" :loading="busy" :disabled="!selected.length" @click="submit">{{ adding ? '确认添加' : '移除成员' }}</ElButton>
      </template>
      <ElTableColumn type="selection" :selectable="selectable" width="50" />
      <ElTableColumn v-for="(label,key) in config.columns" :key="key" :prop="key" :label="label" min-width="120" show-overflow-tooltip>
        <template #default="{row}">{{ choices[key]?.[row[key]] || row[key] }}</template>
      </ElTableColumn>
    </MusesList>
  </section>
  <section v-else>请从角色管理选择角色后进入。</section>
</template>
