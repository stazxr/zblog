<template>
  <div class="mail">
    <el-alert v-if="error && !form" type="error" :title="error" :closable="false" />
    <template v-if="history">
      <div class="heading">
        <strong>邮件发送记录</strong>
        <el-button :loading="busy" @click="load(page)">刷新</el-button>
      </div>
      <p>成功表示 SMTP 服务器已接受邮件。失败邮件可在 24 小时内重试，验证码请重新申请。</p>
      <el-table :data="list" row-key="id">
        <el-table-column prop="created" label="时间" min-width="172" />
        <el-table-column prop="recipient" label="收件人" min-width="165" />
        <el-table-column prop="category" label="类型" width="110" />
        <el-table-column label="状态" width="90"
          ><template #default="{ row }"
            ><el-tag :type="row.result === '成功' ? 'success' : 'danger'">{{ row.result }}</el-tag></template
          ></el-table-column
        >
        <el-table-column label="记录" min-width="165"
          ><template #default="{ row }"
            >#{{ row.id }} · {{ row.detail }}<br /><small v-if="row.parentId"
              >重试自 #{{ row.parentId }}</small
            ></template
          ></el-table-column
        >
        <el-table-column v-if="has('MAILU002')" label="操作" width="82"
          ><template #default="{ row }"
            ><el-button v-if="row.retryable" type="primary" link :disabled="busy" @click="retry(row)"
              >重试</el-button
            ></template
          ></el-table-column
        >
      </el-table>
      <div class="pager">
        <el-button :disabled="busy || page === 1" @click="load(page - 1)">上一页</el-button>第 {{ page }} 页<el-button
          :disabled="busy || !more"
          @click="load(page + 1)"
          >下一页</el-button
        >
      </div>
    </template>
    <el-form v-else-if="form" label-position="top" :disabled="busy" @submit.prevent>
      <div class="heading">
        <strong>SMTP 发信服务</strong
        ><el-tag :type="stored ? 'primary' : 'info'">{{ stored ? '已保存' : '尚未配置' }}</el-tag>
      </div>
      <el-alert
        v-if="!ready"
        title="系统密钥不可用，请检查服务端密钥配置。"
        type="warning"
        :closable="false"
      />
      <div class="grid">
        <el-form-item
          ><template #label>启用邮件<mail-hint field="启用邮件" /></template
          ><el-switch v-model="form.enabled" active-text="启用" inactive-text="停用"
        /></el-form-item>
        <el-form-item
          ><template #label>服务商预设<mail-hint field="服务商预设" /></template
          ><el-select v-model="provider" @change="preset"
            ><el-option label="自定义 SMTP" value="" /><el-option
              v-for="item in providers"
              :key="item[1]"
              :label="item[0]"
              :value="item[1]" /></el-select
        ></el-form-item>
        <el-form-item
          ><template #label>SMTP 服务器<mail-hint field="SMTP 服务器" /></template
          ><el-input v-model.trim="form.host" placeholder="smtp.example.com" @input="provider = ''"
        /></el-form-item>
        <el-form-item
          ><template #label>端口<mail-hint field="端口" /></template
          ><el-input-number v-model="form.port" :min="1" :max="65535"
        /></el-form-item>
        <el-form-item
          ><template #label>连接加密<mail-hint field="连接加密" /></template
          ><el-radio-group v-model="form.mode"
            ><el-radio-button value="SSL">SSL/TLS</el-radio-button
            ><el-radio-button value="STARTTLS">STARTTLS</el-radio-button></el-radio-group
          ></el-form-item
        >
        <el-form-item
          ><template #label>SMTP 身份认证<mail-hint field="SMTP 身份认证" /></template><el-switch v-model="form.auth"
        /></el-form-item>
        <el-form-item
          ><template #label>发件人名称<mail-hint field="发件人名称" /></template
          ><el-input v-model.trim="form.name" maxlength="100"
        /></el-form-item>
        <el-form-item
          ><template #label>发件邮箱<mail-hint field="发件邮箱" /></template><el-input v-model.trim="form.address"
        /></el-form-item>
        <template v-if="form.auth">
          <el-form-item
            ><template #label>SMTP 账号<mail-hint field="SMTP 账号" /></template
            ><el-input v-model.trim="form.username" autocomplete="off"
          /></el-form-item>
          <el-form-item
            ><template #label>授权码<mail-hint field="授权码" /></template
            ><el-input
              v-model="form.password"
              type="password"
              show-password
              autocomplete="new-password"
              :placeholder="configured ? '已配置，留空沿用' : '请输入邮箱授权码'"
          /></el-form-item>
        </template>
      </div>
      <details>
        <summary>连接超时设置</summary>
        <div class="times">
          <el-form-item v-for="(label, key) in times" :key="key"
            ><template #label>{{ label }}（毫秒）<mail-hint :field="label" /></template
            ><el-input-number v-model="form[key]" :min="1000" :max="key === 'connect' ? 30000 : 60000" :step="1000"
          /></el-form-item>
        </div>
      </details>
      <div class="test">
        <strong>验证当前表单</strong>
        <p>测试不保存配置。更换服务器、端口、加密方式或账号后请重新输入授权码。</p>
        <div class="actions">
          <el-form-item v-if="has('MAILT002')" style="flex: 1; min-width: 190px; margin-bottom: 0"
            ><template #label>测试收件邮箱<mail-hint field="测试收件邮箱" /></template
            ><el-input v-model.trim="form.recipient" placeholder="测试收件邮箱" style="flex: 1; min-width: 190px"
          /></el-form-item>
          <el-button v-if="has('MAILT001')" :disabled="!form.enabled" @click="submit('check')">测试连接</el-button>
          <el-button v-if="has('MAILT002')" :disabled="!form.enabled || !form.recipient" @click="submit('test')"
            >发送测试邮件</el-button
          >
        </div>
        <div ref="feedback" role="status" aria-live="polite">
          <el-alert
            v-if="result"
            style="margin-top: 12px"
            show-icon
            :type="result.success ? 'success' : 'error'"
            :title="result.message"
            @close="result = null"
          />
        </div>
      </div>
      <el-alert v-if="error" type="error" :title="error" :closable="false" />
      <div class="actions">
        <el-button @click="load()">重新读取</el-button>
        <el-button v-if="has('MAILU001')" type="primary" @click="submit('save')">保存配置</el-button>
      </div>
    </el-form>
    <el-button v-else :loading="busy" @click="load()">重新读取</el-button>
  </div>
</template>
<script setup>
import MailHint from './MailHint.vue'
import { ref, onMounted, watch, nextTick } from 'vue'
import {
  ElAlert,
  ElTag,
  ElTable,
  ElTableColumn,
  ElButton,
  ElForm,
  ElFormItem,
  ElInput,
  ElInputNumber,
  ElRadioGroup,
  ElRadioButton,
  ElSwitch,
  ElSelect,
  ElOption
} from 'element-plus'
import { usePermission } from '@/utils/usePermission'
import { confirmAction, useTask } from '@/services/ops'
import { MusesMessage } from '@/plugins/muses/message'
import api from '@/api/mailCenter'
const props = defineProps({ history: Boolean })
const result = ref(null)
const feedback = ref()
const has = usePermission(),
  { busy, error, run } = useTask()
const form = ref(),
  stored = ref(false),
  ready = ref(false),
  configured = ref(false),
  provider = ref('')
const list = ref([]),
  page = ref(1),
  more = ref(false)
const times = { connect: '连接', read: '读取', write: '写入' }
const providers = [
  ['QQ 邮箱', 'smtp.qq.com'],
  ['网易 163', 'smtp.163.com'],
  ['网易 126', 'smtp.126.com'],
  ['腾讯企业邮箱', 'smtp.exmail.qq.com'],
  ['阿里企业邮箱', 'smtp.qiye.aliyun.com'],
  ['Gmail', 'smtp.gmail.com'],
  ['Outlook', 'smtp-mail.outlook.com', 587],
  ['Microsoft 365', 'smtp.office365.com', 587]
]
function preset(host) {
  const row = providers.find((x) => x[1] === host)
  if (!row) return
  Object.assign(form.value, { host, port: row[2] || 465, mode: row[2] ? 'STARTTLS' : 'SSL', auth: true, password: '' })
}
function apply(data) {
  form.value = { ...data.form, password: '', recipient: '' }
  stored.value = data.stored
  configured.value = data.configured
  ready.value = data.encrypted
  provider.value = providers.find((x) => x[1] === data.form.host)?.[1] || ''
}
async function records(next) {
  const data = await api.history({ page: next })
  list.value = data.slice(0, 20)
  more.value = data.length > 20
  page.value = next
}
watch(form, () => { result.value = null }, { deep: true })
function load(next = 1) {
  result.value = null
  return run(async () => {
    if (props.history) await records(next)
    else apply(await api.detail())
  })
}
async function retry(row) {
  if (!(await confirmAction('使用当前生效配置重新发送给 ' + row.recipient + '，可能重复投递。', '重试邮件'))) return
  run(async () => {
    try {
      await api.retry({ id: row.id })
      MusesMessage.success('已重新提交')
    } finally {
      await records(1)
    }
  })
}
async function submit(action) {
  if (
    action === 'test' &&
    !(await confirmAction('确认向 ' + form.value.recipient + ' 发送一封测试邮件？', '发送测试邮件'))
  )
    return
  if (action === 'save' && !(await confirmAction('保存后立即影响全站发信。', '保存邮件配置'))) return
  run(async () => {
    result.value = null
    if (action === 'save') {
      apply(await api.save({ ...form.value }))
      MusesMessage.success('邮件配置已保存')
      return
    }
    try {
      const data = await api[action]({ ...form.value })
      result.value = typeof data === 'string' ? { success: true, message: data } : data
    } catch (e) {
      result.value = { success: false, message: e.message || '请求失败，请稍后重试' }
    }
    await nextTick()
    feedback.value?.scrollIntoView({ block: 'nearest' })
  })
}
onMounted(() => load())
</script>
<style scoped>
.mail {
  padding: 22px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 12px;
  background: var(--el-bg-color);
  min-width: 0;
}
.heading,
.actions,
.pager {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.heading {
  justify-content: space-between;
  margin-bottom: 18px;
  font-size: 17px;
}
.grid,
.times {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 295px), 1fr));
  gap: 0 22px;
  margin-top: 16px;
}
.times {
  grid-template-columns: repeat(auto-fit, minmax(175px, 1fr));
}
.actions,
.pager {
  justify-content: flex-end;
  margin-top: 18px;
}
.actions .el-button {
  margin: 0;
}
.test .actions {
  align-items: flex-end;
}
.test {
  background: var(--el-fill-color-light);
  padding: 18px;
  border-radius: 8px;
  margin: 18px 0;
}
summary {
  cursor: pointer;
  color: var(--el-color-primary);
}
p,
small {
  color: var(--el-text-color-regular);
  line-height: 1.7;
  font-size: 13px;
}
</style>
