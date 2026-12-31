<template>
  <section class="operations inbox">
    <div class="op-head">
      <h1>消息通知中心 <el-tag round>{{ unread }} 条未读</el-tag></h1>
      <div>
        <el-button v-perm="'NTFCQ002'" @click="reports = true">投递记录</el-button>
        <el-button :loading="busy" @click="load(page)">刷新</el-button>
        <el-button v-perm="'NTFCA001'" type="primary" @click="editing = true">发布公告</el-button>
      </div>
    </div>
    <div class="op-tools">
      <el-switch v-model="only" active-text="只看未读" :disabled="busy" @change="load(1)" />
      <el-button v-perm="'NTFCU001'" text :disabled="busy || !unread" @click="markAll">全部已读</el-button>
    </div>
    <p v-if="error" role="alert">{{ error }}</p>
    <el-empty v-else-if="!busy && !rows.length" :description="only ? '未读消息已清空' : '暂无通知'" />
    <article v-for="row in rows.slice(0,20)" :key="row.id" :class="{ fresh: !row.seen }">
      <div class="subject"><el-tag :type="noticeColor(row)">{{ noticeKind(row) }}</el-tag>
        <button class="title" @click="open(row)">{{ row.title }}</button>
        <el-tag v-if="Number(row.requireAck)" :type="Number(row.confirmed) ? 'success' : 'warning'">
          {{ Number(row.confirmed) ? '已确认' : '待确认' }}
        </el-tag><small>{{ row.created }}</small>
        <el-button v-if="!row.seen" v-perm="'NTFCU001'" link type="primary" :disabled="busy" @click="mark(row.id)">标为已读</el-button>
      </div>
      <p class="preview">{{ row.content }}</p>
      <el-button link type="primary" :disabled="busy" @click="open(row)">查看详情</el-button>
      <router-link v-if="destination(row)" class="alert-link" :to="row.link" @click="!row.seen && has('NTFCU001') && mark(row.id)">
        {{ destination(row) }}
      </router-link>
    </article>
    <div class="pager">
      <el-button :disabled="page === 1 || busy" @click="load(page-1)">上一页</el-button>
      第 {{ page }} 页
      <el-button :disabled="rows.length <= 20 || busy" @click="load(page+1)">下一页</el-button>
    </div>
    <delivery-report v-if="reports" @close="reports = false" />
    <el-dialog v-model="showDetail" title="消息详情" width="min(560px, 92vw)" append-to-body>
      <template v-if="selected">
        <h3>{{ selected.title }}</h3>
        <small>{{ noticeKind(selected) }} · {{ selected.created }}</small>
        <p class="body">{{ selected.content }}</p>
        <a v-if="validLink(selected.link) && (!isAlert(selected) || destination(selected))" :href="selected.link" target="_blank" rel="noopener noreferrer">
          打开链接 · {{ selected.link }}
        </a>
        <p v-if="error" role="alert">{{ error }}</p>
      </template>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>
        <el-button v-if="Number(selected?.requireAck) && !Number(selected?.confirmed)" v-perm="'NTFCU001'"
          type="primary" :loading="busy" @click="acknowledge">确认收到</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="editing" title="发布后台公告" width="min(500px, 92vw)" append-to-body>
      <p>发送给当前有消息中心权限的有效账号。</p>
      <el-input v-model="title" placeholder="公告标题" maxlength="100" show-word-limit />
      <el-input v-model="content" style="margin-top:14px" type="textarea" :rows="6" placeholder="公告内容" maxlength="500" show-word-limit />
      <el-input v-model.trim="link" style="margin:14px 0" placeholder="可选链接，填写 / 开头的站内路径或 HTTPS 网址" maxlength="500" />
      <el-switch v-model="requireAck" active-text="需要收件人确认" />
      <p v-if="error" role="alert">{{ error }}</p>
      <template #footer><el-button @click="editing=false">取消</el-button>
        <el-button type="primary" :disabled="!content.trim() || !title.trim()" :loading="busy" @click="publish">确认发布</el-button>
      </template>
    </el-dialog>
  </section>
</template>
<script setup>
import DeliveryReport from './DeliveryReport.vue'
import { inbox, unread } from '@/services/notification'
import { useTask } from '@/services/task'
import notificationApi from '@/api/notification'
defineOptions({ name: 'OpsInbox' })
const has = usePermission()
const reports = ref(false)
const selected = ref(null)
const showDetail = ref(false)
function noticeKind(row) {
  if (row.kind === 'task' && row.title === '日志告警') return '告警'
  if (row.kind === 'task' && row.title === '日志恢复') return '恢复'
  return row.kind === 'task' ? '任务' : row.kind
}

function isAlert(row) {
  return ['告警', '恢复'].includes(noticeKind(row))
}

function noticeColor(row) {
  if (noticeKind(row) === '告警') return 'danger'
  if (noticeKind(row) === '恢复') return 'success'
  return row.seen ? 'info' : 'primary'
}

function destination(row) {
  if (!isAlert(row) || !row.link) return
  const path = row.link.split('?')[0]
  if (path === '/monitor/login-log' && has('LOGLQ001')) return '查看登录日志'
  if (path === '/logs/errors' && has('LOGCQ002')) return '查看异常日志'
  if (path === '/logs/slow' && has('LOGCQ003')) return '查看慢接口'
  if (path === '/logs/settings' && has('LOGCQ004')) {
    if (row.link.endsWith('?tab=nodes') && has('LOGCQ014')) return '查看运行状态'
    if (row.link.endsWith('?tab=archives') && has('LOGCQ010')) return '查看归档文件'
  }
}

const link = ref('')
const requireAck = ref(false)
const rows = ref([])
const page = ref(1)
const only = ref(false)
const editing = ref(false)
const title = ref('')
const content = ref('')
const { run, busy, error } = useTask()
async function read(next) {
  rows.value = (await inbox(next, only.value)).map(row => ({ ...row, seen: Boolean(Number(row.seen)) }))
  page.value = next
  if (!rows.value.length && next > 1) return read(1)
}
const load = next => run(() => read(next))
const mark = id => run(async () => {
  await notificationApi.read({ id })
  await read(page.value)
})
const markAll = () => run(async () => {
  const list = await inbox(1, true)
  if (list.length) await notificationApi.read({ id: list[0].id, through: true })
  await read(1)
})
function validLink(value) {
  if (!value || /[\\\s]/.test(value)) return false
  try {
    const url = new URL(value, location.origin)
    return value.startsWith('/') ? !value.startsWith('//') && url.origin === location.origin
      : /^https:\/\//i.test(value) && !url.username && !url.password
  } catch {
    return false
  }
}
function open(row) {
  selected.value = row
  showDetail.value = true
  if (!row.seen && has('NTFCU001')) mark(row.id)
}
const acknowledge = () => run(async () => {
  if (!await notificationApi.read({ id: selected.value.id, confirm: true })) throw new Error('确认失败，请刷新后重试')
  showDetail.value = false
  await read(page.value)
})
const publish = () => run(async () => {
  if (link.value && !validLink(link.value)) throw new Error('请填写有效的站内路径或 HTTPS 网址')
  const id = await notificationApi.publish({ title: title.value, content: content.value, link: link.value, requireAck: requireAck.value })
  if (!Number(id)) throw new Error('公告链接无效，请检查')
  link.value = ''
  requireAck.value = false
  editing.value = false
  title.value = content.value = ''
  await read(1)
})
onMounted(() => load(1))
</script>
<style scoped>
.alert-link { margin-left: 16px; font-size: 13px; color: var(--el-color-primary); }
article { border-top:1px solid var(--admin-line); padding:16px 12px; }
article.fresh { background:var(--admin-tint); }
.subject,.pager { display:flex; align-items:center; gap:12px; flex-wrap:wrap; }
small { margin-left:auto; color:var(--el-text-color-secondary); }
.pager { justify-content:flex-end; margin-top:16px; }
article p { white-space:pre-wrap; margin:10px 0 0; }
article { overflow-wrap:anywhere; }
.title { color:var(--el-text-color-primary); background:none; border:none; font:inherit; font-weight:600; cursor:pointer; overflow-wrap:anywhere; padding:0; }
.title:hover,a { color:var(--el-color-primary); }
.preview { display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; overflow:hidden; }
.body,a,h3 { overflow-wrap:anywhere; white-space:pre-wrap; line-height:1.8; }
[role=alert] { color:var(--el-color-danger); }
</style>
