<script setup>
import { onMounted, reactive, ref } from 'vue'
import { encryptedPost, request } from './api'
import { validatePassword } from './password'

const props = defineProps({ account: String, expired: Boolean })
const emit = defineEmits(['back'])
const form = reactive({ username: props.account || '', oldPass: '', newPass: '', confirmPass: '' })
const busy = ref(false)
const error = ref('')

onMounted(async () => {
  if (form.username || props.expired) return
  try {
    const { user } = await request('auth/loginId')
    if (!form.username && !busy.value) form.username = user?.username || ''
  } catch {
    // 过期会话允许手动填写账号和原密码。
  }
})

async function submit() {
  if (busy.value) return
  error.value = validatePassword(form)
  if (error.value) return
  busy.value = true
  try {
    await encryptedPost('user/center/forceUpdatePass', '_f', { ...form })
    let message = '密码已修改，请使用新密码登录。'
    try {
      await request('logout', {})
    } catch (e) {
      if (e.status !== 401) message = '密码已修改，但未能确认旧会话已退出，请关闭其他登录页面后重新登录。'
    }
    emit('back', message)
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <form @submit.prevent="submit">
    <h1>{{ expired ? '密码已过期' : '修改登录密码' }}</h1>
    <aside>{{ expired ? '请更新密码后重新登录。' : '首次登录需设置新密码。' }}
      新密码为 6～20 位，至少包含大写字母、小写字母、数字、特殊字符中的两类。</aside>
    <fieldset :disabled="busy">
      <label>账号<input v-model.trim="form.username" required autocomplete="username"></label>
      <label>原密码<input v-model="form.oldPass" type="password" required autocomplete="current-password"></label>
      <label>新密码<input v-model="form.newPass" type="password" required autocomplete="new-password"></label>
      <label>确认新密码<input v-model="form.confirmPass" type="password" required autocomplete="new-password"></label>
      <p v-if="error" role="alert">{{ error }}</p>
      <button type="submit">{{ busy ? '正在修改…' : '确认修改' }}</button>
      <button type="button" @click="emit('back', '')">返回登录</button>
    </fieldset>
  </form>
</template>

<style scoped>
fieldset { margin: 0; padding: 0; border: none; min-width: 0 }
button[type=button] { margin-top: 8px; background: transparent; color: #08766e }
</style>
