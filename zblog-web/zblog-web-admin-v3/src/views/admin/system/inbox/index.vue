<template>
  <section class="operations inbox">
    <div class="op-head">
      <h1>消息通知中心 <el-tag round>{{ unread }} 条未读</el-tag></h1>
      <div>
        <el-button :loading="busy" @click="load(page)">刷新</el-button>
        <el-button v-if="has('NTFCA001')" type="primary" @click="editing = true">发布公告</el-button>
      </div>
    </div>
    <div class="op-tools">
      <el-switch v-model="only" active-text="只看未读" :disabled="busy" @change="load(1)" />
      <el-button v-if="has('NTFCU001')" text :disabled="busy || !unread" @click="markAll">全部已读</el-button>
    </div>
    <p v-if="error" role="alert">{{ error }}</p>
    <el-empty v-else-if="!busy && !rows.length" :description="only ? '未读消息已清空' : '暂无通知'" />
    <article v-for="row in rows.slice(0,20)" :key="row.id" :class="{ fresh: !row.seen }">
      <div class="subject"><el-tag :type="row.seen ? 'info' : 'primary'">{{ row.kind }}</el-tag>
        <strong>{{ row.title }}</strong><small>{{ row.created }}</small>
        <el-button v-if="!row.seen && has('NTFCU001')" link type="primary" :disabled="busy" @click="mark(row.id)">标为已读</el-button>
      </div>
      <p>{{ row.content }}</p>
    </article>
    <div class="pager">
      <el-button :disabled="page === 1 || busy" @click="load(page-1)">上一页</el-button>
      第 {{ page }} 页
      <el-button :disabled="rows.length <= 20 || busy" @click="load(page+1)">下一页</el-button>
    </div>
    <el-dialog v-model="editing" title="发布后台公告" width="min(500px, 92vw)" append-to-body>
      <p>所有有消息中心权限的后台账号均可查看。</p>
      <el-input v-model="title" placeholder="公告标题" maxlength="100" show-word-limit />
      <el-input v-model="content" style="margin-top:14px" type="textarea" :rows="6" placeholder="公告内容" maxlength="500" show-word-limit />
      <template #footer><el-button @click="editing=false">取消</el-button>
        <el-button type="primary" :disabled="!content.trim() || !title.trim()" :loading="busy" @click="publish">确认发布</el-button>
      </template>
    </el-dialog>
  </section>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElTag, ElButton, ElDialog, ElInput, ElEmpty, ElSwitch } from 'element-plus'
import { usePermission } from '@/utils/usePermission'
import { inbox, unread, useTask } from '@/services/ops'
import api from '@/api/ops'
defineOptions({ name: 'OpsInbox' })
const has = usePermission()
const rows = ref([])
const page = ref(1)
const only = ref(false)
const editing = ref(false)
const title = ref('')
const content = ref('')
const { run, busy, error } = useTask()
async function read(next) {
  rows.value = await inbox(next, only.value)
  page.value = next
  if (!rows.value.length && next > 1) return read(1)
}
const load = next => run(() => read(next))
const mark = id => run(async () => {
  await api.read({ id })
  await read(page.value)
})
const markAll = () => run(async () => {
  const list = await inbox(1, true)
  if (list.length) await api.read({ id: list[0].id, through: true })
  await read(1)
})
const publish = () => run(async () => {
  await api.publish({ title: title.value, content: content.value })
  editing.value = false
  title.value = content.value = ''
  await read(1)
})
onMounted(() => load(1))
</script>
<style scoped>
article { border-top:1px solid var(--admin-line); padding:16px 12px; }
article.fresh { background:var(--admin-tint); }
.subject,.pager { display:flex; align-items:center; gap:12px; flex-wrap:wrap; }
small { margin-left:auto; color:var(--el-text-color-secondary); }
.pager { justify-content:flex-end; margin-top:16px; }
article p { white-space:pre-wrap; margin:10px 0 0; }
article { overflow-wrap:anywhere; }
</style>
