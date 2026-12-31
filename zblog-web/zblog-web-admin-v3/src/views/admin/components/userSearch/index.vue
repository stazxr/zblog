<template>
  <section v-if="roleId && route.query.type === 'role'">
    <h3>{{ route.query.roleName }} · {{ adding ? '选择用户' : '角色成员' }}</h3>
    <muses-list :tools="tools" :key="generation + ':' + adding" :query="query" :table-props="table">
      <template #filters="{ filters }">
        <muses-search-form-item v-for="key in searchKeys" :key="key">
          <el-select v-if="dictionaryKeys[key]" v-model="filters[key]" :placeholder="columns[key]" clearable>
            <el-option v-for="item in dicts[key]" :key="item.value" :value="item.value" :label="item.name" />
          </el-select>
          <el-input v-else v-model="filters[key]" :placeholder="columns[key]" clearable />
        </muses-search-form-item>
      </template>
      <template #actions>
        <el-button :disabled="busy" @click="switchMode(!adding)">{{ adding ? '返回成员列表' : '新增成员' }}</el-button>
        <el-button :type="adding ? 'primary' : 'danger'" :loading="busy" :disabled="!selected.length" @click="submit">{{
          adding ? '确认添加' : '移除成员'
        }}</el-button>
      </template>
      <el-table-column type="selection" :selectable="selectable" width="50" />
      <el-table-column
        :width="tools.widths[key]"
        v-for="(label, key) in tools.visible(columns)"
        :key="key"
        :prop="key"
        :label="label"
        min-width="120"
        show-overflow-tooltip
      >
        <template #default="{ row }">{{ choices[key]?.[row[key]] || row[key] }}</template>
      </el-table-column>
    </muses-list>
  </section>
  <section v-else>请从角色管理选择角色后进入。</section>
</template>
<script setup>
import { listChanges } from '@/stores/listChanges'
import { useRoute } from 'vue-router'
import roleApi from '@/api/role'
import userApi from '@/api/user'
import dictApi from '@/api/dict'
const { getOptions } = dictApi
import { filters as searchKeys, dicts as dictionaryKeys, columns, choices } from '@/views/admin/base/user/fields'
defineOptions({ name: 'RoleMembers' })
const route = useRoute()
const roleId = route.query.businessId
const adding = ref(false)
const selected = ref([])
const busy = ref(false)
const dicts = reactive({})

const table = computed(() => ({
  rowKey: 'id',
  onSelectionChange: (rows) => {
    selected.value = rows
  }
}))
function selectable(row) {
  return !adding.value || !row.roleIds?.some((id) => String(id) === String(roleId))
}
function query(params) {
  return userApi.pagePublicUsers(adding.value ? params : { ...params, roleId })
}
function switchMode(value) {
  selected.value = []
  adding.value = value
}
async function submit() {
  if (!selected.value.length || busy.value) return
  busy.value = true
  const userIds = selected.value.map((row) => row.id)
  try {
    const verb = adding.value ? '添加' : '移除'
    await MusesMessage.confirm('确认' + verb + '选中的 ' + userIds.length + ' 位成员？', verb + '角色成员')
    const submit = adding.value ? roleApi.batchAddUserRole : roleApi.batchDeleteUserRole
    await submit({ roleId, userIds })
    listChanges.users++
    listChanges.roles++
    refreshAccess()
    MusesMessage.success('成员已更新')
    switchMode(false)
    generation.value++
  } catch (e) {
    if (e instanceof Error) MusesMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
const generation = ref(0)
onMounted(() => {
  for (const [key, dict] of Object.entries(dictionaryKeys))
    getOptions(dict)
      .then((rows) => {
        dicts[key] = rows
      })
      .catch((e) => MusesMessage.error(e.message))
})

const tools = useTableTools('components-userSearch', columns)
const refreshAccess = inject('refreshAccess')
</script>
