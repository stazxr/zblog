<template>
  <muses-list :tools="tools" ref="list" :query="api.list">
    <template #filters="{ filters, search }">
      <muses-search-form-item v-for="key in searchKeys" :key="key">
        <el-select v-if="dicts[key]" v-model="filters[key]" :placeholder="columns[key]" clearable @change="search">
          <el-option v-for="o in options[key]" :key="o.value" :label="o.name" :value="o.value" />
        </el-select>
        <el-input v-else v-model="filters[key]" :placeholder="columns[key]" clearable />
      </muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="has('USERA001')" type="primary" :icon="Plus" :disabled="busy" @click="open('add')"
        >新增</el-button
      >
      <el-button v-if="has('USERQ003')" :icon="View" :disabled="!row || busy" @click="open('detail', row)"
        >详情</el-button
      >
      <el-button v-if="has('USERU001')" plain :icon="Edit" :disabled="!editable(row) || busy" @click="open('edit', row)"
        >编辑</el-button
      >
      <el-button
        v-if="has('USERD001')"
        type="danger"
        plain
        :icon="Delete"
        :disabled="busy || !editable(row) || String(row.id) === String(session.user.id)"
        @click="open('delete', row)"
        >删除</el-button
      >
    </template>
    <el-table-column
      :width="tools.widths[label]"
      v-for="(label, key) in tools.visible(columns)"
      :key="key"
      :label="label"
      :prop="key"
      :min-width="key === 'username' ? 142 : key.endsWith('Time') ? 164 : key === 'email' ? 155 : 98"
      show-overflow-tooltip
    >
      <template #default="{ row }">
        <span v-if="key === 'username'" class="user-name">
          <el-avatar :size="28" :src="row.headImgUrl">{{ row.username?.[0]?.toUpperCase() }}</el-avatar>
          {{ row.username }}
        </span>
        <el-tag v-else-if="key === 'userStatus'" :type="Number(row[key]) === 0 ? 'success' : 'danger'" size="small">{{
          display(key, row[key])
        }}</el-tag>
        <span v-else :class="{ inactive: key === 'enabled' && !row.enabled }">{{ display(key, row[key]) }}</span>
      </template>
    </el-table-column>
  </muses-list>
  <muses-dialog v-if="mode === 'detail'" title="用户详情" @close="mode = ''">
    <div class="identity">
      <el-avatar :size="48" :src="detail.headImgUrl || target.headImgUrl">{{
        detail.username?.[0]?.toUpperCase()
      }}</el-avatar>
      <strong>{{ detail.nickname || detail.username }}</strong>
      <el-tag :type="Number(detail.userStatus) === 0 ? 'success' : 'danger'">{{
        display('userStatus', detail.userStatus)
      }}</el-tag>
      <el-tag>{{ display('userType', detail.userType) }}</el-tag>
    </div>
    <muses-descriptions :data="detail" :groups="groups" :format="display" />
    <template #footer>
      <el-button @click="mode = ''">关闭</el-button>
      <el-button v-if="has('USERU001') && editable(target)" @click="mode = 'edit'" plain>编辑</el-button>
    </template>
  </muses-dialog>
  <user-editor
    v-if="['add', 'edit'].includes(mode)"
    :mode="mode"
    :row="target"
    :detail="detail"
    @close="mode = ''"
    @saved="list.load();refreshAccess()"
  />
</template>
<script setup>
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { Plus, Edit, Delete, View } from '@element-plus/icons-vue'
import { ElAvatar, ElTag } from 'element-plus'
import { inject, onActivated, ref, reactive, onMounted } from 'vue'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn } from 'element-plus'
import { systemApi } from '@/services/system'
import monitorApi from '@/api/monitor'
const { getOptions } = monitorApi
import { usePermission } from '@/utils/usePermission'
import { useSession } from '@/stores/session'
import { MusesMessage as message } from '@/plugins/muses/message'
import { columns, filters as searchKeys, dicts, choices, allowedTypes } from './fields'
import { auditGroup } from '../audit'
import UserEditor from './UserEditor.vue'

import { listChanges } from '@/stores/listChanges'
const refreshAccess = inject('refreshAccess')

let seen = listChanges.users
onActivated(() => {
  if (seen === listChanges.users) return
  seen = listChanges.users
  list.value.load()
})
defineOptions({ name: 'UserManagement' })
const api = systemApi('user')
const session = useSession()
const has = usePermission()
const list = ref()
const busy = ref(false)
const options = reactive({})
const mode = ref('')
const target = ref(null)
const detail = ref({})
const groups = [
  {
    title: '基本信息',
    fields: [
      { key: 'username', label: '用户名' },
      { key: 'nickname', label: '用户昵称' },
      { key: 'email', label: '邮箱' },
      { key: 'gender', label: '性别' },
      { key: 'roleNames', label: '角色名称', full: true },
      { key: 'website', label: '个人网站' },
      { key: 'signature', label: '个性签名', full: true }
    ]
  },
  {
    title: '登录信息',
    fields: [
      { key: 'loginChan', label: '登录渠道' },
      { key: 'loginType', label: '登录方式' },
      { key: 'loginPlatform', label: '登录平台' },
      { key: 'loginAddress', label: '登录地址' },
      { key: 'loginIp', label: '登录 IP' },
      { key: 'successLoginTime', label: '登录时间' },
      { key: 'loginBrowser', label: '浏览器' },
      { key: 'loginBrowserVersion', label: '浏览器版本' },
      { key: 'userAgent', label: '客户端信息', full: true }
    ]
  },
  {
    title: '安全信息',
    collapsed: true,
    fields: [
      { key: 'changePasswordTime', label: '修改密码时间' },
      { key: 'passwordExpireTime', label: '密码过期时间' },
      { key: 'expireTime', label: '到期时间' },
      { key: 'lockedExpireTime', label: '锁定过期时间' }
    ]
  },
  auditGroup
]
function display(key, value) {
  if (value == null || value === '') return '—'
  if (Array.isArray(value)) return value.join('、') || '—'
  const prefix = { loginChan: /^LC/, loginType: /^LT/ }[key]
  const normalize = (code) => (prefix ? String(code).replace(prefix, '').padStart(2, '0') : String(code))
  const code = normalize(value)
  return options[key]?.find((item) => normalize(item.value) === code)?.name ?? choices[key]?.[code] ?? value
}
function editable(row) {
  return row && allowedTypes[session.user.userType]?.includes(Number(row.userType))
}
async function open(action, row) {
  if (busy.value) return
  busy.value = true
  target.value = row
  try {
    if (action === 'delete') {
      await message.confirmDelete('确认删除用户「' + row.username + '」？', '删除用户')
      await api.remove(row.id)
      refreshAccess()
      message.success('删除成功')
      await list.value.load()
      return
    }
    if (action === 'detail' || action === 'edit') {
      detail.value = await api.detail(row.id)
    } else detail.value = {}
    mode.value = action
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  } finally {
    busy.value = false
  }
}
onMounted(() => {
  for (const [key, dict] of Object.entries(dicts)) {
    getOptions(dict)
      .then((data) => {
        options[key] = data
      })
      .catch((e) => message.error(e.message))
  }
})

const tools = useTableTools('users', columns)
</script>
<style scoped>
.user-name {
  display: flex;
  align-items: center;
  gap: 9px;
  font-weight: 500;
}
.user-name .el-avatar {
  flex: none;
  background: #d9eeed;
  color: #23635e;
  font-size: 12px;
}
.identity {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  padding: 14px 16px;
  background: var(--admin-tint);
  border-radius: 8px;
  overflow-wrap: anywhere;
}
.identity strong {
  font-size: 16px;
  color: var(--el-text-color-primary);
}

.inactive {
  color: var(--el-color-danger);
}
</style>
