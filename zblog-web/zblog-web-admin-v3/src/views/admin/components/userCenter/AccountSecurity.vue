<template>
  <muses-dialog
    :title="mode === 'email' ? '修改邮箱' : '修改密码'"
    editing
    :busy="busy"
    :width="440"
    @close="emit('close')"
  >
    <form id="account-security-form" @submit.prevent="submit">
      <template v-if="mode === 'email'">
        <label>新邮箱<el-input v-model.trim="mail.email" :disabled="busy" type="email" required /></label>
        <label
          >验证码<el-input v-model.trim="mail.code" maxlength="6" required>
            <template #append
              ><el-button :disabled="busy || seconds > 0" @click="send">{{
                seconds ? seconds + ' 秒' : '获取验证码'
              }}</el-button></template
            >
          </el-input></label
        >
      </template>
      <template v-else>
        <label v-for="(title, key) in { oldPass: '原密码', newPass: '新密码', confirmPass: '确认密码' }" :key="key">
          {{ title
          }}<el-input
            v-model="password[key]"
            required
            type="password"
            show-password
            :autocomplete="key === 'oldPass' ? 'current-password' : 'new-password'"
          />
        </label>
      </template>
    </form>
    <template #footer>
      <el-button :disabled="busy" @click="emit('close')">取消</el-button>
      <el-button native-type="submit" form="account-security-form" type="primary" :loading="busy">确认修改</el-button>
    </template>
  </muses-dialog>
</template>
<script setup>
import { ref, reactive, onBeforeUnmount, watch } from 'vue'
import { ElButton, ElInput } from 'element-plus'
import { savePassword, saveEmail, sendCode } from '@/services/userCenter'
import authApi from '@/api/auth'
const { logoutSession } = authApi
import { redirectToLogin } from '@/utils/request'
import { useSession } from '@/stores/session'
import { MusesMessage as message } from '@/plugins/muses/message'

const props = defineProps({ mode: String })
const emit = defineEmits(['close', 'updated'])
const session = useSession()
const password = reactive({ oldPass: '', newPass: '', confirmPass: '' })
const mail = reactive({ email: '', code: '', uuid: '' })
const busy = ref(false)
const seconds = ref(0)
let timer
onBeforeUnmount(() => clearInterval(timer))
watch(
  () => mail.email,
  () => {
    mail.code = mail.uuid = ''
  }
)
async function send() {
  if (busy.value || seconds.value) return
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(mail.email) || mail.email === session.user.email) {
    return message.warning('请填写有效的新邮箱')
  }
  busy.value = true
  try {
    mail.uuid = await sendCode(mail.email)
    seconds.value = 60
    timer = setInterval(() => {
      if (--seconds.value === 0) clearInterval(timer)
    }, 1000)
    message.success('验证码已发送，5 分钟内有效')
  } catch (e) {
    message.error(e.message)
  } finally {
    busy.value = false
  }
}
async function submit() {
  if (busy.value) return
  busy.value = true
  try {
    if (props.mode === 'email') {
      if (!mail.uuid || !mail.code) return message.warning('请获取并填写验证码')
      await saveEmail({ ...mail })
      message.success('邮箱已更新')
      emit('updated')
      emit('close')
    } else {
      const { oldPass, newPass, confirmPass } = password
      if (!oldPass || newPass !== confirmPass || oldPass === newPass)
        return message.warning('请检查原密码及两次新密码输入')
      const classes = [/[a-z]/, /[A-Z]/, /[0-9]/, /[^a-zA-Z0-9]/]
      if (newPass.length < 6 || newPass.length > 20 || classes.filter((re) => re.test(newPass)).length < 2) {
        return message.warning('新密码需为 6～20 位，并包含至少两类字符')
      }
      await savePassword({ ...password })
      message.success('密码已修改，请重新登录')
      try {
        await logoutSession()
      } finally {
        session.$reset()
        redirectToLogin()
      }
    }
  } catch (e) {
    message.error(e.message)
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
label {
  display: block;
  line-height: 30px;
  margin-bottom: 14px;
}
</style>
