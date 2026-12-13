<script setup>
import { ref, onMounted } from 'vue'
import { request, encryptedPost } from './api'
import ChangePassword from './ChangePassword.vue'
import EmailAccount from './EmailAccount.vue'

const admin = new URLSearchParams(location.search).get('app') === 'admin'
const destination = admin
  ? import.meta.env.VITE_ADMIN_URL || (import.meta.env.DEV ? 'http://localhost:31944/' : '/admin/')
  : import.meta.env.VITE_PORTAL_URL || (import.meta.env.DEV ? 'http://localhost:31943/' : '/')
const username = ref('')
const password = ref('')
const code = ref('')
const captcha = ref(null)
const busy = ref(false)
const loading = ref(false)
const error = ref('')

const base = import.meta.env.BASE_URL
const source = admin ? 'admin' : 'portal'
const paths = {
  register: import.meta.env.VITE_REGISTER_API,
  forgotPassword: import.meta.env.VITE_RECOVERY_API
}
const qq = import.meta.env.VITE_QQ_START_API
const page = location.pathname.replace(/\/$/, '').slice(base.length)
const emailPage = ['register', 'forgotPassword'].includes(page)
const link = path => base + path + '?app=' + source
const visible = ref(false)
const changing = ref(location.pathname.replace(/\/$/, '') === base + 'forceUpdatePass')
const expired = ref(history.state?.expired === true)
const notice = ref('')

function showPage(change, isExpired = false) {
  changing.value = change
  expired.value = isExpired
  password.value = ''
  error.value = ''
  notice.value = ''
  history.replaceState({ expired: isExpired }, '',
    base + (change ? 'forceUpdatePass' : '') + '?app=' + (admin ? 'admin' : 'portal'))
}

function backToLogin(message) {
  showPage(false)
  notice.value = message
  refresh()
}

async function refresh() {
  loading.value = true
  code.value = ''
  captcha.value = null
  try {
    captcha.value = await request('loginCode?_t=' + Date.now())
  } catch {
    error.value = '验证码加载失败，请点击重试'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (!changing.value && !emailPage) refresh()
})

async function submit() {
  if (busy.value || !captcha.value) return
  busy.value = true
  error.value = ''
  try {
    notice.value = ''
    await encryptedPost('login', '_l', {
      username: username.value, password: password.value,
      code: code.value, uuid: captcha.value.uuid
    })
    const { user } = await request('auth/loginId')
    if (!user) throw new Error('未获取到登录用户，请重新登录')
    if (user.passwordExpireTime == null) {
      username.value = user.username || username.value
      return showPage(true)
    }
    location.replace(destination)
  } catch (e) {
    if (e.code === 'EAUTHN004') return showPage(true, true)
    error.value = e.message
    await refresh()
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <main>
    <section class="brand">
      <b>ZBlog</b>
      <span>{{ admin ? '管理中心' : '博客门户' }}</span>
      <svg viewBox="0 0 360 260" aria-hidden="true">
        <circle cx="245" cy="78" r="52" fill="#ffdb9b"/>
        <path fill="#538f92" d="M0 158Q52 64 146 139T360 91V260H0Z"/>
        <path fill="#26666e" d="M0 180Q90 215 193 151T360 153V260H0Z"/>
        <path fill="#154854" d="M0 183Q103 156 211 205T360 181V260H0Z"/>
        <path stroke="#aff2d9" stroke-width="2" fill="none" d="M36 84q11-4 17 5q3-10 15-11M94 52q9-2 14 4q5-8 12-8"/>
      </svg>
    </section>
    <EmailAccount v-if="emailPage" :register="page === 'register'" :endpoint="paths[page]" :back="link('')" />
    <ChangePassword v-else-if="changing" :account="username" :expired="expired" @back="backToLogin" />
    <form v-else @submit.prevent="submit">
      <h1>登录{{ admin ? '管理中心' : '博客门户' }}</h1>
      <aside v-if="notice" role="status">{{ notice }}</aside>
      <label>账号<input v-model.trim="username" autocomplete="username" required></label>
      <label for="password">密码</label>
      <div class="password">
        <input id="password" v-model="password" :type="visible ? 'text' : 'password'" autocomplete="current-password" required>
        <button type="button" @click="visible = !visible">{{ visible ? '隐藏' : '显示' }}</button>
      </div>
      <label for="captcha">验证码</label>
      <div>
        <input id="captcha" v-model.trim="code" autocomplete="off" required>
        <button type="button" :disabled="busy || loading" @click="error = ''; refresh()">
          <img v-if="captcha" :src="captcha.img" alt="更换验证码">
          <template v-else>{{ loading ? '加载中…' : '重新加载' }}</template>
        </button>
      </div>
      <p role="alert">{{ error }}</p>
      <button type="submit" :disabled="busy || !captcha">{{ busy ? '登录中…' : '登录' }}</button>
      <nav v-if="paths.register || paths.forgotPassword || qq">
        <a v-if="paths.register" :href="link('register')">创建账号</a>
        <a v-if="paths.forgotPassword" :href="link('forgotPassword')">忘记密码？</a>
        <a v-if="qq" :href="'/api/' + qq + '?app=' + source">使用 QQ 登录</a>
      </nav>
    </form>
  </main>
</template>

<style>
* { box-sizing: border-box }
body { margin: 0; font: 15px system-ui; color: #192d44 }
main { min-height: 100dvh; display: grid; grid-template-columns: minmax(0,360px) minmax(0,440px); justify-content: center; align-content: center; padding: 18px;
  background: radial-gradient(at top left, #c4ece7, transparent 60%), #edf2fa }
form { width: 100%; padding: clamp(24px, 6vw, 44px); border-radius: 0 22px 22px 0;
  background: white; box-shadow: 0 22px 70px #173c6017 }
strong { color: #09786f; font-size: 22px }
h1 { font-size: 26px; margin: 12px 0 30px }
input, button { font: inherit; width: 100%; height: 46px; border-radius: 9px; border: 0 }
input { min-width: 0; padding: 10px; border: 1px solid #ced9e3; outline-color: #09786f; margin: 7px 0 18px }
form div { display: flex; gap: 12px; align-items: center; margin-top: 7px }
div input { margin: 0 }
div button { flex: 0 0 120px; padding: 0; overflow: hidden }
img { width: 100%; height: 100% }
button { cursor: pointer }
button[type=submit] { background: #08766e; color: white }
button:disabled { opacity: .6; cursor: default }
p { min-height: 20px; color: #bb3434; font-size: 14px }
aside { margin-bottom: 18px; color: #086c65; line-height: 1.6 }
.brand { display:flex; flex-direction:column; background:linear-gradient(150deg,#113f49,#219281); color:white; border-radius:22px 0 0 22px; overflow:hidden }
.brand b { margin:52px 40px 10px; font-size:38px; letter-spacing:-1px }
.brand span { margin:0 40px 30px; color:#d0f6ed; letter-spacing:4px }
.brand svg { margin-top:auto; width:100% }
.password { position:relative; margin:7px 0 18px }
.password input { padding-right:64px }
.password button { position:absolute; right:4px; width:56px; height:38px; color:#08766e; background:white }
nav { display:flex; flex-wrap:wrap; gap:16px; justify-content:center; margin-top:20px }
a { color:#08766e; text-underline-offset:4px }
@media(max-width:680px) {
  main { grid-template-columns:minmax(0,440px) }
  .brand { border-radius:18px 18px 0 0; flex-direction:row; align-items:center }
  .brand b { font-size:24px; margin:18px 24px }
  .brand span { margin:0 }
  .brand svg { display:none }
  form { border-radius:0 0 18px 18px }
}
</style>
