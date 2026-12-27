<template>
  <v-card class="discussion pa-5" variant="flat">
    <h2><v-icon size="24" color="primary">mdi-comment-text-outline</v-icon> {{ heading }} <small class="total">{{ count || 0 }}</small></h2>
    <form v-if="session.authenticated || site.websiteConfig.commentGuestSwitch" ref="form" @paste="paste" @dragover.prevent @drop.prevent="upload($event.dataTransfer.files[0])" @keydown.ctrl.enter.prevent="submit" @submit.prevent="submit">
      <v-chip v-if="target" class="my-3" closable @click:close="target = null">回复 {{ target.user?.nickname || '访客' }}</v-chip>
      <div v-if="target" class="quote" v-html="safe(target.content)" />
      <v-avatar size="40" class="editor-avatar">
        <img v-if="session.user?.avatar && !failed.has(session.user.avatar)" :src="session.user.avatar" alt="" @error="failed.add(session.user.avatar)">
        <v-icon v-else>mdi-account-circle</v-icon>
      </v-avatar>
      <v-textarea v-model="content" :readonly="busy" class="mt-3" hide-details :placeholder="type === 1 ? '写下你的想法' : '给博主留言'" variant="plain" rows="3" maxlength="1000" auto-grow />
      <div class="attachments">
        <div v-for="file in pictures.filter(file => content.includes(file.tag))" :key="file.tag">
          <button type="button" @click="openGallery([file.src],0)"><img :src="file.src" alt="预览附件"></button>
          <button type="button" aria-label="移除图片" @click="content = content.replace(file.tag,'')">×</button>
        </div>
      </div>
      <div class="actions">
        <v-btn variant="text" prepend-icon="mdi-emoticon-outline" @click="emojiOpen = !emojiOpen">表情</v-btn>
        <v-menu v-if="session.authenticated" v-model="uploadOpen" :close-on-content-click="false" location="bottom" :offset="10">
          <template #activator="{ props: menu }">
            <v-btn v-bind="menu" variant="text" prepend-icon="mdi-image-outline" @click="emojiOpen = false">图片</v-btn>
          </template>
          <v-card rounded="lg" class="pa-4" width="min(340px,90vw)">
            <div class="d-flex align-center justify-space-between mb-3">
              <strong>添加图片</strong>
              <v-btn size="small" variant="text" icon="mdi-close" aria-label="关闭" @click="uploadOpen = false" />
            </div>
            <label class="picture" @dragover.prevent @drop.stop.prevent="upload($event.dataTransfer.files[0])">
              <v-icon size="32">mdi-image-plus</v-icon>
              选择图片或拖到这里
              <small>JPG / PNG / GIF / WEBP · 最大 10 MB</small>
              <input type="file" aria-label="选择图片" accept="image/png,image/jpeg,image/gif,image/webp" :disabled="busy" @change="attach">
            </label>
          </v-card>
        </v-menu>
        <small>{{ content.length }}/1000</small>
        <v-spacer /><v-btn rounded="pill" color="primary" type="submit" :disabled="!content.trim()" :loading="busy">发布</v-btn>
      </div>
      <div v-if="emojiOpen" class="emoji">
        <v-progress-linear v-if="emojiLoading" indeterminate />
        <p v-else-if="emojiError">{{ emojiError }} <button type="button" @click="reloadEmojis">重新加载</button></p>
        <p v-else-if="!emojis?.length" class="text-center text-medium-emphasis py-6">暂无表情</p>
        <button v-for="item in emojis" :key="item.code" type="button" @click="append('[emoji:' + item.name + ']')">
          <img :src="item.url" :alt="item.name" width="26">
        </button>
      </div>
    </form>
    <v-btn v-else class="my-4" color="primary" @click="signIn">登录后参与讨论</v-btn>
    <v-alert v-if="notice" class="my-3" variant="tonal" closable @click:close="notice=''">{{ notice }}</v-alert>
    <v-progress-linear v-if="loading" indeterminate />
    <v-alert v-else-if="error" type="warning">{{ error }} <v-btn @click="retry">重试</v-btn></v-alert>
    <p v-else-if="!data?.records?.length" class="my-6 text-medium-emphasis">还没有公开的讨论。</p>
    <article v-for="root in data?.records" :key="root.id">
      <section v-for="row in [root,...(threads[root.id]?.items || [])]" :key="row.id" :class="{ nested: row !== root }">
        <v-avatar class="portrait" color="primary" :size="row === root ? 42 : 32">
          <img v-if="row.user?.avatar && !failed.has(row.user.avatar)" :src="row.user.avatar" alt="" @error="failed.add(row.user.avatar)">
          <span v-else>{{ (row.user?.nickname || '客').slice(0,1) }}</span>
        </v-avatar>
        <strong>{{ row.user?.nickname || '访客' }}</strong>
        <v-chip v-if="row.user?.id && String(row.user.id) === String(site.websiteConfig.websiteAuthorId)" size="x-small" color="primary">站长</v-chip>
        <small v-if="row.mine"> · 我</small>
        <small v-if="row.replyUser"> 回复 {{ row.replyUser.nickname }}</small>
        <small :title="row.createTime"> · {{ relative(row.createTime) }} {{ row.ipSource }}</small>
        <div class="body" @click="showImage" v-html="safe(row.content)" />
        <button :disabled="busy" :aria-pressed="!!row.liked" @click="like(row)"><v-icon size="16">{{ row.liked ? 'mdi-heart' : 'mdi-heart-outline' }}</v-icon> {{ row.likeCount || 0 }}</button>
        <button @click="reply(root,row)">回复</button>
        <button v-if="row.mine" :disabled="busy" @click="remove(row)">删除</button>
      </section>
      <v-btn v-if="Number(root.replyCount) > (threads[root.id]?.items.length || 0)" size="small" variant="text" :disabled="busy" @click="more(root.id)">
        {{ threads[root.id] ? '更多回复' : '展开回复 · ' + root.replyCount }}
      </v-btn>
      <v-btn v-if="threads[root.id]" size="small" variant="text" @click="delete threads[root.id]">收起回复</v-btn>
    </article>
    <v-dialog :model-value="!!preview" max-width="960" @update:model-value="preview = ''">
      <div v-if="gallery.length > 1" class="gallery">
        <v-btn @click="move(-1)">上一张</v-btn>
        {{ position + 1 }} / {{ gallery.length }}
        <v-btn @click="move(1)">下一张</v-btn>
      </div>
      <button aria-label="关闭预览" @click="preview = ''"><img class="zoom" :src="preview" alt="评论图片"></button>
    </v-dialog>
    <v-pagination v-if="Number(data?.pages)>1" v-model="page" :length="Number(data.pages)" :total-visible="4" />
  </v-card>
</template>
<script setup>
import { computed, ref, watch, onBeforeUnmount, nextTick } from 'vue'
import DOMPurify from 'dompurify'
import portal from '@/api/portal'
import other from '@/api/other'
import { useReading } from '@/composables/useReading'
import { useUserStore } from '@/stores/user'
import { useWebsiteStore } from '@/stores/website'
import { signIn } from '@/utils/login'

const props = defineProps({ type: { type: Number, required: true }, objectId: { type: String, required: true }})
const session = useUserStore()
const site = useWebsiteStore()
const heading = computed(() => {
  if (props.type === 1) return (site.pages.article?.[0]?.pageName || '文章') + '评论'
  const name = site.pages.message?.[0]?.pageName
  return name && name !== '留言板' ? name : '留言'
})
const failed = ref(new Set())
const form = ref()
const page = ref(1)
const content = ref('')
const target = ref(null)
const busy = ref(false)
const notice = ref('')
const threads = ref({})
const uploadOpen = ref(false)
const emojiOpen = ref(false)
const safe = value => DOMPurify.sanitize(value || '', { ALLOWED_TAGS: ['img', 'br'], ALLOWED_ATTR: ['src', 'alt', 'class'] })
const params = () => ({ type: props.type, objectId: props.objectId })
const { data, loading, error, retry } = useReading(() => ({ ...params(), page: page.value, pageSize: 10 }), portal.queryCommentList)
const { data: count, retry: recount } = useReading(params, portal.queryCommentTotal)
const { data: emojis, loading: emojiLoading, error: emojiError, retry: reloadEmojis } = useReading(() => emojiOpen.value ? true : null, () => portal.queryCommentImageList())
watch(data, () => { threads.value = {} })
watch(() => session.user?.id, () => { target.value = null; content.value = '' })

const preview = ref('')
const pictures = ref([])
function release() {
  pictures.value.forEach(file => URL.revokeObjectURL(file.src))
  pictures.value = []
  preview.value = ''
}
onBeforeUnmount(release)
watch(() => [props.objectId, session.user?.id], release)
const gallery = ref([])
const position = ref(0)
function openGallery(images, index) {
  gallery.value = images
  position.value = index
  preview.value = images[index]
}
function move(step) {
  const size = gallery.value.length
  openGallery(gallery.value, (position.value + step + size) % size)
}
function showImage(event) {
  if (!event.target.matches('img:not(.comment-emoji)')) return
  const images = [...event.currentTarget.querySelectorAll('img:not(.comment-emoji)')]
  openGallery(images.map(img => img.src), images.indexOf(event.target))
}
function relative(value) {
  const diff = Math.max(0, (Date.now() - Date.parse(value)) / 60000)
  if (diff < 1) return '刚刚'
  if (diff < 60) return Math.floor(diff) + ' 分钟前'
  if (diff < 1440) return Math.floor(diff / 60) + ' 小时前'
  return String(value || '').slice(0, 10)
}
function paste(event) {
  if (!event.clipboardData.files.length) return
  event.preventDefault()
  upload(event.clipboardData.files[0])
}
function attach(event) {
  const file = event.target.files[0]
  event.target.value = ''
  upload(file)
}
function upload(file) {
  if (!file) return
  uploadOpen.value = false
  if (!session.authenticated) {
    notice.value = '登录后可上传图片'
    return
  }
  if (file.size > 10 * 1024 * 1024 || !/^image\/(png|jpeg|gif|webp)$/.test(file.type)) {
    notice.value = '请选择 10 MB 以内的 PNG、JPEG、GIF 或 WebP 图片'
    return
  }
  run(async() => {
    const body = new FormData()
    body.append('file', file)
    const res = await other.uploadFile(body)
    const id = res.data?.[0]?.fileId
    if (!id) throw new Error('图片上传失败')
    const tag = '[image:' + id + ']'
    if (append(tag) && !pictures.value.some(item => item.tag === tag)) {
      pictures.value.push({ tag, src: URL.createObjectURL(file) })
    }
  })
}
function append(text) {
  const input = form.value.querySelector('textarea')
  const start = input.selectionStart
  const next = content.value.slice(0, start) + text + content.value.slice(input.selectionEnd)
  if (next.length > 1000) {
    notice.value = '内容长度不能超过 1000 个字符'
    return false
  }
  content.value = next
  nextTick(() => {
    input.focus()
    input.setSelectionRange(start + text.length, start + text.length)
  })
  return true
}
function reply(root, row) {
  if (!form.value) return signIn()
  target.value = { ...row, root: root.id }
  form.value.querySelector('textarea').focus()
  form.value.scrollIntoView({ block: 'center' })
}
async function run(fn) {
  if (busy.value) return
  busy.value = true
  notice.value = ''
  try { await fn() } catch (e) { notice.value = e.message || '操作失败，请重试' } finally { busy.value = false }
}
function more(parentId) {
  run(async() => {
    const list = threads.value[parentId] || { items: [], page: 0 }
    const res = await portal.queryCommentReplyList({ parentId, page: list.page + 1, pageSize: 8 })
    threads.value[parentId] = { items: list.items.concat(res.data.records), page: list.page + 1 }
  })
}
function submit() {
  if (!content.value.trim()) return
  run(async() => {
    const res = await portal.saveComment({ ...params(), content: content.value.trim(), parentId: target.value?.root, replyCommentId: target.value?.id })
    notice.value = res.data?.comment ? '已发布' : res.data?.status === 'REJECTED' ? '内容未通过审核' : '已提交，审核通过后展示'
    target.value = null
    content.value = ''
    release()
    page.value = 1
    retry()
    recount()
  })
}
function like(row) {
  run(async() => {
    await portal.likeComment({ commentId: row.id })
    row.liked = !row.liked
    row.likeCount = Math.max(0, Number(row.likeCount || 0) + (row.liked ? 1 : -1))
  })
}
function remove(row) {
  if (!window.confirm('确定删除这条内容吗？')) return
  run(async() => {
    await portal.deleteComment({ commentId: row.id })
    target.value = null
    if (page.value > 1 && data.value.records.length === 1 && String(row.parentId) === '0') page.value--
    retry()
    recount()
  })
}
</script>
<style scoped>
.discussion { max-width: 960px; margin: 24px auto; overflow-wrap: anywhere; }
.picture { display:grid; justify-items:center; gap:10px; padding:24px 8px; border:1px dashed var(--primary-color); border-radius:12px; position: relative; overflow: hidden; cursor: pointer; font-size: 14px; }
.picture input { position: absolute; inset: 0; width:100%; height:100%; opacity: 0; cursor: pointer; }
.picture:focus-within { outline: 2px solid currentColor; }
.actions { display: flex; align-items: center; justify-content: space-between; }
article { border-top: 1px solid rgba(var(--v-theme-on-surface),.12); margin-top: 18px; padding-top: 12px; }
section { padding: 8px 0; }
.nested { margin-left: 24px; }
.body { white-space: pre-wrap; padding: 10px 0; }
.body :deep(img) { max-width: 100%; max-height: 160px; vertical-align: middle; }
small, button { font-size: 13px; opacity: .8; }
button { padding: 6px 14px 6px 0; }
button:hover, button[aria-pressed=true] { color: var(--primary-color); }
.emoji button { font-size: 22px; }

form { margin:20px 0; padding:0 16px 12px; border-radius:16px; border:1px solid rgba(var(--v-theme-on-surface),.15); }
form:focus-within { border-color:var(--primary-color); }
.actions { gap:10px; flex-wrap:wrap; }
.emoji { max-height:200px; overflow:auto; }
section { position:relative; padding:12px 0 12px 56px; }
.portrait { position:absolute; left:0; top:10px; }
.portrait img { width:100%; height:100%; object-fit:cover; }
.nested,.quote { margin:4px 0 4px 40px; background:rgba(var(--v-theme-on-surface),.045); border-radius:12px; padding-right:10px; }
.nested .portrait { left:12px; }
.quote { margin:0; padding:10px; max-height:84px; overflow:auto; }
.quote :deep(img) { max-height:48px; }
.body :deep(img) { cursor:zoom-in; border-radius:8px; }
.attachments { display:flex; flex-wrap:wrap; }
.attachments img { width:72px; height:58px; object-fit:cover; border-radius:8px; }
.body :deep(.comment-emoji) { width:26px; cursor:default; }
.gallery { display:flex; align-items:center; justify-content:center; gap:16px; color:white; background:#182330; padding:10px; }
.zoom { max-width:100%; max-height:85dvh; object-fit:contain; }
button[aria-pressed=true] { color:#e95377; }
@media(max-width:600px){ .nested { margin-left:8px; } form { padding-inline:6px; } .actions { gap:2px; } }

button:not(.v-btn) { appearance:none; border:0; background:transparent; cursor:pointer; color:inherit; }
button:not(.v-btn):hover,button[aria-pressed=true]:not(.v-btn) { color:var(--primary-color); }
h2 { font-size:20px; }
.total { padding:3px 9px; border-radius:12px; background:rgba(var(--v-theme-on-surface),.06); font-weight:400; }
form { position:relative; padding-left:72px; }
.editor-avatar { position:absolute; top:16px; left:16px; background:#bdc4ce; color:white; }
.editor-avatar img { width:100%; height:100%; object-fit:cover; }
.emoji { margin-top:12px; border-top:1px solid rgba(var(--v-theme-on-surface),.1); }
article small[title] { float:right; color:rgba(var(--v-theme-on-surface),.68); }
@media(max-width:600px){ form { padding-left:10px; } .editor-avatar { display:none; } article small[title] { float:none; } }
</style>
