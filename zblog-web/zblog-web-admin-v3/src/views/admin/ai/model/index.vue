<template>
  <div class="ai-config ai-panel">
    <div class="heading">
      <strong>模型管理 · 千问</strong>
      <el-tag v-if="state" :type="state.configured ? 'success' : 'info'">
        {{ state.configured ? (state.overridden ? '后台已配置' : '环境变量已配置') : '未配置' }}
      </el-tag>
      <el-button text :disabled="busy" @click="load">刷新</el-button>
    </div>
    <p v-if="error" role="alert">{{ error }}</p>
    <template v-if="state">
      <p>阿里云百炼 · 北京 · {{ state.model }}</p>
      <el-form label-position="top" @submit.prevent="save(false)">
        <el-form-item label="业务空间 ID">
          <el-input v-model.trim="workspace" :disabled="!editable" maxlength="63" placeholder="Workspace ID" />
        </el-form-item>
        <template v-if="canSave">
          <el-form-item label="API Key">
            <el-input v-model="secret" type="password" autocomplete="new-password" :disabled="!editable"
              maxlength="512" :placeholder="state.configured ? '已配置，输入新密钥以替换' : '输入对应业务空间的 API Key'" />
          </el-form-item>
          <p v-if="!state.writable">请先在服务端设置 ZBLOG_AI_MASTER_KEY，再启用加密保存。</p>
          <p v-else>密钥加密保存，不会回显。更换业务空间时需同时填写密钥。</p>
          <el-button type="primary" native-type="submit" :loading="busy"
            :disabled="!editable || !workspace || !secret.trim()">保存 AI 配置</el-button>
          <el-button v-if="state.overridden" :disabled="!editable" @click="save(true)">恢复环境变量</el-button>
        </template>
      </el-form>
    </template>
  </div>
  <policy-editor v-if="has('XIAOQ015')" kind="Generation" title="模型参数" permission="XIAOU015" />
</template>

<script setup>
import PolicyEditor from '../PolicyEditor.vue'
defineOptions({ name: 'AiModel' })
import { computed, ref, onMounted, onDeactivated } from 'vue'
import { ElButton, ElForm, ElFormItem, ElInput, ElTag } from 'element-plus'
import api from '@/api/aiConfig'
import { MusesMessage } from '@/plugins/muses/message'
import { usePermission } from '@/utils/usePermission'
import { usePageChanges } from '@/router/pageChanges'

const has = usePermission()
const state = ref()
const workspace = ref('')
const secret = ref('')
const busy = ref(false)
const error = ref('')
const canSave = computed(() => has('XIAOU003'))
const editable = computed(() => canSave.value && state.value?.writable && !busy.value)
const changed = computed(() => !!state.value && (!!secret.value || workspace.value !== (state.value.workspace || '')))
usePageChanges(() => changed.value)

async function load() {
  if (changed.value) {
    try {
      await MusesMessage.confirm('刷新将清除未保存的工作空间和密钥，是否继续？', '刷新模型配置')
    } catch {
      return
    }
  }
  secret.value = ''
  busy.value = true
  error.value = ''
  try {
    state.value = await api.detail()
    workspace.value = state.value.workspace || ''
  } catch {
    state.value = null
    error.value = '读取 AI 配置失败，请检查权限和服务端主密钥。'
  } finally {
    busy.value = false
  }
}

async function save(reset) {
  if (!editable.value) return
  if (reset) {
    try {
      await MusesMessage.confirm('将删除后台保存的密钥。若未配置环境变量，千问对话将不可用。', '恢复环境变量')
    } catch {
      return
    }
  } else if (!/^[a-zA-Z0-9-]{1,63}$/.test(workspace.value) || !/^[!-~]{12,512}$/.test(secret.value.trim())) {
    error.value = '请检查业务空间 ID 和密钥格式。'
    return
  }
  busy.value = true
  error.value = ''
  try {
    const params = reset ? { reset } : { workspace: workspace.value, apiKey: secret.value.trim() }
    state.value = await api.save({ ...params, version: state.value.version })
    workspace.value = state.value.workspace || ''
    MusesMessage.success('小隅 AI 配置已更新')
  } catch {
    error.value = '保存失败，请刷新配置后重试。'
  } finally {
    secret.value = ''
    busy.value = false
  }
}

onMounted(load)
onDeactivated(() => { secret.value = '' })
</script>

<style scoped>
.heading { display: flex; align-items: center; gap: 12px; }
p { color: var(--el-text-color-secondary); font-size: 13px; margin: 10px 0 16px; }
[role="alert"] { color: var(--el-color-danger); }
.el-form { max-width: 560px; }
</style>
