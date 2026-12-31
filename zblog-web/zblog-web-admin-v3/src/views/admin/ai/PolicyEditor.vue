<template>
  <section class="editor ai-panel">
    <div class="heading">
      <strong>{{ title }}</strong>
      <el-tag v-if="!editable" type="info">只读</el-tag>
      <el-button text :disabled="busy" @click="load">重新读取</el-button>
    </div>
    <el-alert v-if="failed" title="读取策略失败，请检查权限和数据库配置。" type="error" :closable="false" />
    <el-form v-if="form" label-position="top" :disabled="busy || !editable" @submit.prevent="save">
      <template v-if="kind === 'Persona'">
        <el-form-item label="前台显示小隅"><el-switch v-model="form.portalVisible" /></el-form-item>
        <el-form-item label="管理端显示小隅"><el-switch v-model="form.adminVisible" /></el-form-item>
        <el-form-item label="助手自称"><el-input v-model="form.name" maxlength="24" show-word-limit /></el-form-item>
        <el-form-item label="角色提示词">
          <el-input v-model="form.prompt" type="textarea" :rows="7" maxlength="1000" show-word-limit />
        </el-form-item>
        <p>用于千问和博客问答。请勿填写密钥、个人资料或内部信息。门户的形象名称保持为小隅。</p>
      </template>
      <template v-else-if="kind === 'Generation'">
        <el-form-item label="单次最大输出 Token">
          <el-input-number v-model="form.maxTokens" :min="64" :max="4096" :precision="0" />
        </el-form-item>
        <el-form-item label="采样温度">
          <el-input-number v-model="form.temperature" :min="0.1" :max="1.5" :step="0.1" :precision="1" />
        </el-form-item>
        <p>温度越低，回答越稳定。参数保存后从下一次提问起生效。</p>
      </template>
      <template v-else-if="kind === 'Knowledge'">
        <el-form-item label="开启博客问答"><el-switch v-model="form.enabled" /></el-form-item>
        <p>默认检索已发布的公开文章。关闭博客问答不影响普通找文章。</p>
        <el-checkbox v-model="form.columns">包含有公开文章的启用专栏</el-checkbox>
        <el-checkbox v-model="form.essays">包含公开随笔</el-checkbox>
        <el-form-item label="每次最多引用的来源数"><el-input-number v-model="form.limit" :min="1" :max="4" :precision="0" /></el-form-item>
      </template>
      <template v-else>
        <el-form-item label="允许模型对话"><el-switch v-model="form.enabled" /></el-form-item>
        <el-form-item label="允许游客对话"><el-switch v-model="form.guests" /></el-form-item>
        <el-form-item v-for="[key, label] in quotas" :key="key" :label="label">
          <el-input-number v-model="form[key]" :min="0" :max="key === 'dailyTokens' ? 2000000000 : 10000000" :precision="0" />
        </el-form-item>
        <p>0 表示不限，按数据库日期重置。失败调用也计入次数。Token 依据模型已返回的用量拦截后续请求，无法保证费用上限。</p>
      </template>
      <el-button v-if="editable" type="primary" native-type="submit" :loading="busy" :disabled="!changed">保存{{ title }}</el-button>
    </el-form>
  </section>
</template>
<script setup>
import api from '@/api/aiPolicy'
import { usePageChanges } from '@/router/pageChanges'

const props = defineProps({ kind: String, title: String, permission: String })
const has = usePermission()
const editable = computed(() => has(props.permission))
const quotas = [['dailyRequests', '全站每日请求次数'], ['guestRequests', '全部游客每日共享次数'], ['dailyTokens', '全站每日输入与输出 Token 阈值']]
const form = ref()
const saved = ref('')
const busy = ref(false)
const failed = ref(false)
const changed = computed(() => Boolean(form.value) && JSON.stringify(form.value) !== saved.value)
usePageChanges(() => changed.value)
function assign(result) {
  form.value = result.settings
  saved.value = JSON.stringify(form.value)
}
async function load() {
  if (changed.value) {
    try {
      await MusesMessage.confirm('重新读取将放弃未保存的修改，是否继续？', '重新读取')
    } catch {
      return
    }
  }
  busy.value = true
  try {
    assign(await api[props.kind.toLowerCase()]())
    failed.value = false
  } catch {
    failed.value = true
    form.value = null
  } finally {
    busy.value = false
  }
}
async function save() {
  if (!editable.value || busy.value || !changed.value) return
  if (Object.values(form.value).some(value => value == null || (typeof value === 'string' && !value.trim()))) {
    MusesMessage.error('请填写完整配置')
    return
  }
  busy.value = true
  try {
    assign(await api['save' + props.kind](form.value))
    if (props.kind === 'Persona') {
      const { adminVisible, portalVisible } = form.value
      window.dispatchEvent(new CustomEvent('xiaoyu-visibility', { detail: { adminVisible, portalVisible } }))
    }
    MusesMessage.success('配置已保存')
  } catch {
    MusesMessage.error('保存失败，请检查配置或重新读取')
  } finally {
    busy.value = false
  }
}
onMounted(load)
</script>
<style scoped>
.heading { display:flex; gap:12px; align-items:center; margin-bottom:20px; }
.heading button { margin-left:auto; }
.el-form { max-width:640px; }
p { color:var(--el-text-color-secondary); line-height:1.7; margin:8px 0 18px; font-size:13px; }
.el-checkbox { margin-bottom:18px; }
.el-input-number { width:210px; }
</style>
