<script setup>
import { ref, reactive, computed } from 'vue'
import { ElButton, ElInput, ElRadio, ElRadioGroup, ElTabs, ElTabPane } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/radio/style/css'
import 'element-plus/es/components/radio-group/style/css'
import 'element-plus/es/components/tabs/style/css'
import { getSession } from '@/api/auth'
import { saveProfile, saveAvatar, getWechat, saveWechat } from '@/api/userCenter'
import { useSession } from '@/stores/session'
import { MusesMessage as message } from '@/plugins/muses/message'
import { choices } from '@/views/admin/system/user/fields'
import AccountSecurity from './AccountSecurity.vue'
import PersonalLogs from './PersonalLogs.vue'
defineOptions({ name:'UserCenter' })
const session = useSession()
const user = computed(() => session.user)
const tab = ref('profile')
const security = ref('')
const busy = ref(false)
const profile = reactive({
  nickname:user.value.nickname || '', gender:Number(user.value.gender) || 3,
  website:user.value.website, signature:user.value.signature
})
const wechat = reactive({ accountName:'', appId:'', appSecret:'', enabled:true })
const verification = ref(0)
const loaded = ref(false)
async function refresh() {
  try { session.user = (await getSession()).user }
  catch { message.warning('修改已保存，刷新个人资料失败，请重新加载') }
}
async function upload(file) {
  await saveAvatar(user.value.id,file)
  message.success('头像已更新')
  await refresh()
}
async function loadWechat() {
  if (loaded.value || busy.value) return
  busy.value = true
  try {
    const data = await getWechat()
    if (data) {
      for (const key of Object.keys(wechat)) wechat[key] = data[key] ?? wechat[key]
      verification.value = data.verifyStatus
    }
    loaded.value = true
  } catch (e) { message.error(e.message) }
  finally { busy.value = false }
}
async function save(isWechat) {
  if (busy.value) return
  busy.value = true
  try {
    if (isWechat) {
      await saveWechat({ ...wechat })
      loaded.value = false
    } else {
      if (!profile.nickname.trim()) return message.warning('请填写昵称')
      await saveProfile({ userId:user.value.id, ...profile })
      await refresh()
    }
    message.success('配置已保存')
  } catch (e) { message.error(e.message) }
  finally { busy.value = false }
  if (isWechat && !loaded.value) await loadWechat()
}
</script>
<template>
  <section class="center">
    <div class="card">
      <h2>个人信息</h2>
      <MusesImageCropUpload :upload="upload">
        <img v-if="user.headImgUrl" :src="user.headImgUrl" alt="用户头像">
        <b v-else>{{ user.username?.slice(0,1).toUpperCase() }}</b>
        更换头像
      </MusesImageCropUpload>
      <dl>
        <div><dt>用户账号</dt><dd>{{ user.username }}</dd></div>
        <div><dt>用户昵称</dt><dd>{{ user.nickname }}</dd></div>
        <div><dt>用户邮箱</dt><dd>{{ user.email || '未绑定' }}</dd></div>
        <div><dt>用户类型</dt><dd>{{ choices.userType[user.userType] }}</dd></div>
        <div><dt>用户状态</dt><dd>{{ choices.userStatus[user.userStatus] }}</dd></div>
        <div><dt>上次登录</dt><dd>{{ [user.lastLoginAddress,user.lastLoginTime].filter(Boolean).join(' · ') || '—' }}</dd></div>
        <div><dt>安全设置</dt><dd>
          <ElButton size="small" plain type="primary" @click="security='password'">修改密码</ElButton>
          <ElButton size="small" plain type="warning" @click="security='email'">修改邮箱</ElButton>
        </dd></div>
      </dl>
    </div>
    <div class="card">
      <ElTabs v-model="tab" @tab-change="name => name === 'wechat' && loadWechat()">
        <ElTabPane label="基本信息" name="profile">
          <form @submit.prevent="save(false)">
            <label>昵称<ElInput v-model.trim="profile.nickname" required maxlength="25" show-word-limit /></label>
            <div>性别<ElRadioGroup v-model="profile.gender">
              <ElRadio :value="1">男</ElRadio><ElRadio :value="2">女</ElRadio><ElRadio :value="3">不显示</ElRadio>
            </ElRadioGroup></div>
            <label>个人网站<ElInput v-model.trim="profile.website" /></label>
            <label>个性签名<ElInput v-model="profile.signature" type="textarea" :rows="4" maxlength="100" show-word-limit /></label>
            <ElButton native-type="submit" type="primary" :loading="busy">保存配置</ElButton>
          </form>
        </ElTabPane>
        <ElTabPane label="公众号配置" name="wechat">
          <form v-if="loaded" @submit.prevent="save(true)">
            <label>公众号名称<ElInput v-model.trim="wechat.accountName" required maxlength="100" show-word-limit /></label>
            <label>AppId<ElInput v-model.trim="wechat.appId" required maxlength="64" show-word-limit /></label>
            <label>AppSecret<ElInput v-model.trim="wechat.appSecret" required type="password" autocomplete="new-password" maxlength="512" /></label>
            <div>是否启用<ElRadioGroup v-model="wechat.enabled"><ElRadio :value="true">是</ElRadio><ElRadio :value="false">否</ElRadio></ElRadioGroup></div>
            <div>验证结果<span>{{ ['未验证','验证成功','验证失败'][verification] || '—' }}</span></div>
            <ElButton native-type="submit" type="primary" :loading="busy">保存配置</ElButton>
          </form>
          <ElButton v-else :loading="busy" @click="loadWechat">重新加载</ElButton>
        </ElTabPane>
        <ElTabPane label="登录日志" name="login" lazy><PersonalLogs login /></ElTabPane>
        <ElTabPane label="操作日志" name="operation" lazy><PersonalLogs /></ElTabPane>
      </ElTabs>
    </div>
    <AccountSecurity v-if="security" :mode="security" @close="security=''" @updated="refresh" />
  </section>
</template>
<style scoped>
.center { display:grid; grid-template-columns:minmax(280px,24%) minmax(0,1fr); gap:20px; align-items:start }
.card { padding:18px; border:1px solid #e3e9ef; border-radius:6px; box-shadow:0 3px 14px #233b5210; min-width:0 }
h2 { font-size:16px; font-weight:500; margin:0 0 20px; padding-bottom:14px; border-bottom:1px solid #e8edf3 }
.card img,.card b { display:block; border-radius:50%; width:116px; height:116px; object-fit:cover; margin:0 auto 8px; background:#e0f3ef; color:#27786c; font:40px/116px system-ui }
dl > div { display:flex; gap:10px; justify-content:space-between; padding:11px 0; font-size:13px; border-bottom:1px solid #edf1f5 }
dt { flex:none }
dd { margin:0; text-align:right; overflow-wrap:anywhere }
dd .el-button + .el-button { margin-left:4px }
form { max-width:440px; padding:12px 0 32px }
form > label,form > div { display:grid; grid-template-columns:94px 1fr; align-items:center; margin-bottom:18px }
form > button { margin-left:94px; width:calc(100% - 94px) }
@media(max-width:950px){
  .center { grid-template-columns:minmax(0,1fr); gap:12px }
  .card { padding:12px }
  .card img,.card b { width:72px; height:72px; font-size:26px; line-height:72px }
  form > label,form > div { grid-template-columns:1fr; gap:6px }
  form > button { width:100%; margin:0 }
}
</style>
