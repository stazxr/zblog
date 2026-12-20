<template>
  <section class="policy">
    <header>
      <h1>系统配置</h1>
      <el-tag type="info">服务端配置</el-tag>
    </header>
    <el-radio-group v-if="has('MAILQ001') || has('MAILQ002')" v-model="tab" style="margin-bottom: 20px">
      <el-radio-button value="system">常规设置</el-radio-button>
      <el-radio-button v-if="has('MAILQ001')" value="mail">邮件配置</el-radio-button>
      <el-radio-button v-if="has('MAILQ002')" value="history">发送记录</el-radio-button>
    </el-radio-group>
    <mail-panel v-if="tab !== 'system'" :key="tab" :history="tab === 'history'" />
    <template v-else>
      <el-alert v-if="!readable" title="当前账号无权查看系统配置" type="warning" :closable="false" />
      <el-skeleton v-else-if="loading" :rows="8" animated />
      <div v-else-if="!form" role="alert">{{ error }} <el-button @click="load">重试</el-button></div>
      <template v-else>
        <p v-if="!writable">当前账号仅可查看。</p>
        <fieldset :disabled="disabled">
          <article>
            <h2><lock />账号与登录</h2>
            <label
              >开放门户注册<el-switch :disabled="disabled" v-model="form.registration" aria-label="开放门户注册"
            /></label>
            <label
              >连续登录失败上限（次）<el-input-number
                v-model="form.maxFailCount"
                :min="0"
                :max="99"
                aria-label="登录失败次数"
            /></label>
            <small>设为 0 表示不自动锁定账号。</small>
            <label
              >锁定时长（分钟）<el-input-number
                v-model="form.lockMinutes"
                :min="1"
                :max="1440"
                :disabled="disabled || form.maxFailCount === 0"
                aria-label="锁定时长"
            /></label>
            <label
              >密码最小长度（位）<el-input-number
                v-model="form.passwordMinLength"
                :min="6"
                :max="20"
                aria-label="密码最小长度"
            /></label>
            <label
              >密码有效期（天）<el-input-number
                v-model="form.passwordDays"
                :min="1"
                :max="3650"
                aria-label="密码有效期"
            /></label>
          </article>
          <article>
            <h2><upload />上传限制</h2>
            <label
              >单文件上限（MiB）<el-input-number v-model="form.fileMiB" :min="1" :max="2048" aria-label="单文件上限"
            /></label>
            <label
              >整次请求上限（MiB）<el-input-number
                v-model="form.requestMiB"
                :min="1"
                :max="4096"
                aria-label="整次请求上限"
            /></label>
            <small>整次请求包含文件和表单数据，请预留空间。实际上传还受网关和服务器限制。</small>
          </article>
          <article>
            <h2><document-checked />内容审核</h2>
            <label
              >文章发布前需人工审核<el-switch
                :disabled="disabled"
                v-model="form.articleReview"
                aria-label="文章人工审核"
            /></label>
            <label
              >评论展示前需人工审核<el-switch
                :disabled="disabled"
                v-model="form.commentReview"
                aria-label="评论人工审核"
            /></label>
            <small>仅控制人工复核流程。访客评论入口在前台配置中管理。</small>
          </article>
          <article>
            <h2><tools />门户维护</h2>
            <label
              >门户维护模式<el-switch :disabled="disabled" v-model="form.maintenance" aria-label="门户维护模式"
            /></label>
            <small>仅针对门户，管理后台仍可访问。</small>
            <el-input
              v-model="form.notice"
              type="textarea"
              :rows="3"
              maxlength="300"
              show-word-limit
              placeholder="维护原因及预计恢复时间"
              aria-label="维护公告"
            />
            <div v-if="form.maintenance" class="notice">
              <b>公告预览</b>
              <p>{{ form.notice }}</p>
            </div>
          </article>
        </fieldset>
        <footer v-if="writable">
          <span v-if="invalid || error" role="alert">{{ invalid || error }}</span>
          <span v-else>{{ changes.length ? '已修改 ' + changes.length + ' 项' : '暂无修改' }}</span>
          <el-button :disabled="busy" @click="reload">重新读取</el-button>
          <el-button :disabled="busy || !changes.length" @click="reset">撤销修改</el-button>
          <el-button type="primary" :loading="busy" :disabled="!!invalid || !changes.length" @click="save"
            >保存配置</el-button
          >
        </footer>
      </template>
    </template>
  </section>
</template>
<script setup>
import { ElRadioGroup, ElRadioButton } from 'element-plus'
import MailPanel from './MailPanel.vue'
import { computed, ref, watch, onBeforeUnmount } from 'vue'
import { ElAlert, ElButton, ElInput, ElInputNumber, ElSkeleton, ElSwitch, ElTag } from 'element-plus'
import { Lock, Upload, DocumentChecked, Tools } from '@element-plus/icons-vue'
import { usePermission } from '@/utils/usePermission'
import { usePageChanges } from '@/router/pageChanges'
import { MusesMessage } from '@/plugins/muses/message'
import { loadPolicy, savePolicy, validate } from '@/services/systemConfig'

defineOptions({ name: 'SystemConfig' })
const has = usePermission()
const readable = computed(() => has('WEBCQ003'))
const tab = ref('system')
const writable = computed(() => readable.value && has('WEBCU003'))
const form = ref()
const saved = ref()
const loading = ref(false)
const busy = ref(false)
const error = ref('')
const labels = {
  registration: '开放注册',
  maxFailCount: '登录失败次数',
  lockMinutes: '锁定时长',
  passwordMinLength: '密码最小长度',
  passwordDays: '密码有效期',
  fileMiB: '单文件上限',
  requestMiB: '整次请求上限',
  articleReview: '文章人工审核',
  commentReview: '评论人工审核',
  maintenance: '门户维护模式',
  notice: '维护公告'
}
const changes = computed(() => (form.value ? Object.keys(labels).filter((k) => form.value[k] !== saved.value[k]) : []))
const invalid = computed(() => (form.value ? validate(form.value) : ''))
const disabled = computed(() => busy.value || !writable.value)
usePageChanges(() => changes.value.length > 0)

function beforeUnload(event) {
  if (changes.value.length) {
    event.preventDefault()
    event.returnValue = ''
  }
}
window.addEventListener('beforeunload', beforeUnload)
onBeforeUnmount(() => window.removeEventListener('beforeunload', beforeUnload))
function reset() {
  form.value = { ...saved.value }
  error.value = ''
}
async function load() {
  if (!readable.value || loading.value) return
  loading.value = true
  error.value = ''
  try {
    saved.value = await loadPolicy()
    reset()
  } catch (e) {
    error.value = e.message || '读取系统配置失败'
  } finally {
    loading.value = false
  }
}
watch(
  readable,
  (allowed) => {
    if (allowed && !form.value) load()
  },
  { immediate: true }
)
async function reload() {
  if (changes.value.length) {
    try {
      await MusesMessage.confirm('重新读取将放弃当前未保存的修改，是否继续？', '重新读取配置')
    } catch {
      return
    }
  }
  await load()
}
async function save() {
  if (disabled.value || invalid.value || !changes.value.length) return
  busy.value = true
  error.value = ''
  try {
    const summary = changes.value.map((k) => labels[k]).join('、')
    const warning =
      changes.value.includes('maintenance') && form.value.maintenance ? '开启维护后，访客将无法正常访问门户。' : ''
    try {
      await MusesMessage.confirm(warning + '确认保存以下系统策略？' + summary, '确认系统配置')
    } catch {
      return
    }
    if (!writable.value) return
    saved.value = await savePolicy(form.value)
    reset()
    MusesMessage.success('系统配置已保存')
  } catch (e) {
    error.value = e.message || '保存失败，修改已保留'
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.policy {
  box-sizing: border-box;
  max-width: 1000px;
  margin: auto;
  color: var(--el-text-color-regular);
}
header,
h2,
label,
footer {
  display: flex;
  align-items: center;
  gap: 10px;
}
header {
  margin-bottom: 16px;
}
h1,
h2 {
  margin: 0;
  color: var(--el-text-color-primary);
  font-size: 21px;
}
h2 {
  font-size: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--admin-line);
}
h2 svg {
  width: 19px;
  color: var(--admin-active);
}
.note,
.notice {
  background: var(--admin-tint);
  border-radius: 8px;
  padding: 12px 16px;
  font-size: 13px;
}
.notice p {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  margin: 6px 0 0;
}
fieldset {
  border: 0;
  padding: 0;
  margin: 0;
  min-width: 0;
}
article,
footer {
  padding: 18px 22px;
  margin-bottom: 14px;
  border: 1px solid var(--admin-line);
  border-radius: 12px;
  background: var(--el-bg-color);
}
label {
  justify-content: space-between;
  min-height: 48px;
  flex-wrap: wrap;
  margin: 6px 0;
}
small,
footer {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
.el-textarea {
  display: block;
  margin: 12px 0;
}
footer {
  position: sticky;
  bottom: 0;
  z-index: 3;
  padding: 14px;
  flex-wrap: wrap;
  justify-content: flex-end;
  box-shadow: 0 -3px 12px #14274008;
}
footer span {
  margin-right: auto;
  overflow-wrap: anywhere;
}
footer .el-button {
  margin: 0;
}
[role='alert'] {
  color: var(--el-color-danger);
}
@media (max-width: 600px) {
  article,
  footer {
    padding: 12px;
  }
  label {
    font-size: 13px;
  }
  .el-input-number {
    width: 124px;
  }
  footer span {
    flex-basis: 100%;
  }
}
</style>
