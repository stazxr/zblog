<script setup>
import { ref, watch, onUnmounted } from 'vue'
import { request, encryptedPost } from './api'
import { validateNewPassword } from './password'

const props = defineProps({ register: Boolean, endpoint: String, back: String })
const username = ref('')
const email = ref('')
const input = ref()
const code = ref('')
const uuid = ref('')
const password = ref('')
const confirm = ref('')
const error = ref('')
const busy = ref(false)
const done = ref(false)
const seconds = ref(0)
let timer
onUnmounted(() => clearInterval(timer))
watch(email, () => {
  code.value = ''
  uuid.value = ''
  error.value = ''
})

async function send() {
  if (busy.value || seconds.value || !input.value.reportValidity()) return
  busy.value = true
  error.value = ''
  uuid.value = ''
  code.value = ''
  try {
    const scene = props.register ? '用户注册' : '找回密码'
    uuid.value = await request('common/sendEmailCode', new URLSearchParams({ email: email.value, scene }))
    if (!uuid.value) throw new Error('未获取到验证码标识')
    seconds.value = 60
    timer = setInterval(() => {
      if (--seconds.value <= 0) clearInterval(timer)
    }, 1000)
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}

async function submit() {
  if (!uuid.value || busy.value) return
  error.value = validateNewPassword(username.value, password.value, confirm.value)
  if (error.value) return
  busy.value = true
  try {
    const data = { email: email.value, code: code.value, uuid: uuid.value, password: password.value }
    if (props.register) data.username = username.value
    await encryptedPost(props.endpoint, '_f', data)
    password.value = confirm.value = code.value = uuid.value = ''
    done.value = true
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <form @submit.prevent="submit">
    <h1>{{ register ? '创建账号' : '找回密码' }}</h1>
    <aside v-if="!endpoint">此功能暂未开放，请联系站点管理员。</aside>
    <aside v-else-if="done" role="status">{{ register ? '注册成功' : '密码已重置' }}，请重新登录。</aside>
    <template v-else>
      <label v-if="register">账号<input v-model.trim="username" required autocomplete="username"></label>
      <label>邮箱<input ref="input" v-model.trim="email" type="email" required autocomplete="email" :readonly="busy"></label>
      <label for="mail-code">邮箱验证码</label>
      <div>
        <input id="mail-code" v-model.trim="code" pattern="[0-9]{6}" required inputmode="numeric" autocomplete="one-time-code">
        <button type="button" :disabled="busy || seconds > 0" @click="send">{{ seconds ? seconds + ' 秒后重发' : '发送验证码' }}</button>
      </div>
      <small role="status">{{ uuid ? '验证码已发送，请查收邮件。' : '请输入邮件中的 6 位验证码。' }}</small>
      <label>新密码<input v-model="password" type="password" required autocomplete="new-password"></label>
      <label>确认密码<input v-model="confirm" type="password" required autocomplete="new-password"></label>
      <p v-if="error" role="alert">{{ error }}</p>
      <button type="submit" :disabled="busy || !uuid">{{ register ? '注册' : '重置密码' }}</button>
    </template>
    <nav><a :href="back">返回登录</a></nav>
  </form>
</template>

<style scoped>
small { display:block; margin:8px 0 18px; color:#526780 }
</style>
