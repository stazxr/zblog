<template>
  <el-button class="summary-trigger" round type="primary" plain @click="show">@小隅 生成摘要</el-button>
  <el-dialog v-model="visible" title="小隅 · 生成文章摘要" append-to-body width="min(480px, 92vw)" @close="cancel">
    <p v-if="!draft">请先填写文章正文。</p>
    <p v-else-if="draft.length > 12000">当前正文超过 12000 个字符，请缩短后再生成。</p>
    <p v-else>点击生成后，当前正文将发送至百炼千问。请确认正文不含敏感信息。摘要不会自动填入。</p>
    <el-input v-if="ready" v-model="answer" type="textarea" :rows="5" maxlength="120" show-word-limit />
    <el-alert v-if="error" :title="error" type="error" :closable="false" />
    <template #footer>
      <el-button @click="cancel">{{ loading ? '停止' : '取消' }}</el-button>
      <el-button v-if="draft && draft.length <= 12000" :loading="loading" @click="generate">
        {{ ready ? '重新生成' : '确认生成' }}
      </el-button>
      <el-button v-if="ready" type="primary" :disabled="loading || !answer.trim() || answer.length > 120" @click="apply">
        {{ summary ? '替换原摘要' : '填入摘要' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { useSession } from '@/stores/session'
import ai from '../../../zblog-web-ai/shared/ai'
import { streamOptions } from '../../../zblog-web-ai/shared/aiStream'

const props = defineProps({ content: String, summary: String })
const emit = defineEmits(['apply'])
const session = useSession()
const visible = ref(false)
const loading = ref(false)
const ready = ref(false)
const answer = ref('')
const error = ref('')
const draft = computed(() => props.content?.trim() || '')
let controller

function show() {
  if (visible.value) return
  visible.value = true
  ready.value = false
  answer.value = ''
  error.value = ''
}

function mention(event) {
  event.preventDefault()
  show()
}

function cancel() {
  controller?.abort()
  loading.value = false
  visible.value = false
}

async function generate() {
  if (loading.value) return
  loading.value = true
  error.value = ''
  controller = new AbortController()
  const { signal } = controller
  let result = ''
  try {
    const stream = streamOptions(signal, delta => { result += delta })
    const params = { question: '生成文章摘要', account: String(session.user.id), articleDraft: draft.value }
    const response = await ai.chat(params, { ...stream.config, silent: true })
    if (signal.aborted) return
    stream.finish(response)
    if (!result.trim()) throw new Error('未生成摘要，请重试。')
    answer.value = result.trim()
    ready.value = true
    if (answer.value.length > 120) error.value = '摘要超过 120 字，请精简后再填入。'
  } catch (e) {
    if (!signal.aborted) error.value = e.message
  } finally {
    if (!signal.aborted) loading.value = false
  }
}

function apply() {
  emit('apply', answer.value.trim())
  cancel()
}

function listen() {
  window.addEventListener('xiaoyu-summary', mention)
}

function leave() {
  window.removeEventListener('xiaoyu-summary', mention)
  cancel()
}

watch(draft, () => { if (visible.value) cancel() })
onMounted(listen)
onActivated(listen)
onDeactivated(leave)
onBeforeUnmount(leave)
</script>

<style scoped>
.summary-trigger { margin-top: 8px; }
</style>
