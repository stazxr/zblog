<template>
  <section class="sessions">
    <header><strong>会话管理</strong><el-button :loading="busy" @click="load(page)">刷新</el-button></header>
    <p>仅显示登录用户的会话记录概况。删除会话不会清除用户主动保存的记忆。</p>
    <el-alert v-if="failed" title="读取会话失败，请重新加载。" :closable="false" type="error" />
    <el-table v-else :data="rows.slice(0, 20)" row-key="sessionId" empty-text="暂无会话">
      <el-table-column prop="sessionId" label="会话编号" min-width="250" />
      <el-table-column prop="turns" label="总轮数" width="90" />
      <el-table-column prop="knowledgeTurns" label="博客问答" width="105" />
      <el-table-column prop="updated" label="最后对话时间" width="185" />
      <el-table-column v-if="has('XIAOD002')" label="操作" width="90">
        <template #default="{ row }"><el-button :disabled="busy" link type="danger" @click="remove(row)">删除</el-button></template>
      </el-table-column>
    </el-table>
    <footer><el-button :disabled="busy || page <= 1" @click="load(page - 1)">上一页</el-button>
      第 {{ page }} 页 <el-button :disabled="busy || rows.length <= 20" @click="load(page + 1)">下一页</el-button></footer>
  </section>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElAlert, ElButton, ElTable, ElTableColumn } from 'element-plus'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage } from '@/plugins/muses/message'
import api from '@/api/aiAdmin'
defineOptions({ name: 'AiSessions' })
const has = usePermission()
const rows = ref([])
const page = ref(1)
const busy = ref(false)
const failed = ref(false)
async function load(next) {
  busy.value = true
  try {
    rows.value = await api.sessions({ page: next }) || []
    page.value = next
    failed.value = false
  } catch {
    failed.value = true
  } finally {
    busy.value = false
  }
}
async function remove(row) {
  try {
    await MusesMessage.confirm('确认永久删除会话 ' + row.sessionId + ' 的全部记录？此操作无法撤销。', '删除会话')
  } catch {
    return
  }
  busy.value = true
  try {
    await api.remove({ sessionId: row.sessionId })
    await load(rows.value.length === 1 && page.value > 1 ? page.value - 1 : page.value)
  } catch {
    MusesMessage.error('删除失败，请刷新后重试')
  } finally {
    busy.value = false
  }
}
onMounted(() => load(1))
</script>
<style scoped>
.sessions { margin:16px 0; background:var(--el-bg-color); border:1px solid var(--el-border-color-light); border-radius:12px; padding:20px; }
header,footer { display:flex; align-items:center; justify-content:space-between; gap:14px; }
footer { margin-top:18px; justify-content:flex-end; }
p { color:var(--el-text-color-secondary); font-size:13px; margin:12px 0 20px; }
</style>
