<template>
  <el-tooltip :visible="hover || pinned" placement="top" :enterable="false" :show-arrow="true">
    <template #content>
      <div class="hint-text">{{ tips[field] }}</div>
    </template>
    <button
      type="button"
      class="hint-button"
      :aria-label="field + '填写说明'"
      :aria-expanded="hover || pinned"
      @pointerenter="hover = $event.pointerType === 'mouse'"
      @pointerleave="hover = false"
      @click.prevent.stop="toggle"
      @blur="close"
      @keydown.esc.stop="close"
    >
      ?
    </button>
  </el-tooltip>
</template>
<script setup>
import { ref } from 'vue'
import { ElTooltip } from 'element-plus'
defineProps({ field: { type: String, required: true } })
const hover = ref(false)
function toggle() {
  pinned.value = !pinned.value
  hover.value = false
}
const pinned = ref(false)
function close() {
  hover.value = false
  pinned.value = false
}
const tips = {
  '启用邮件': '开启并保存后，全站可发送验证码和通知。未配置或停用后，全站停止发信。',
  '服务商预设': '选择发件邮箱所属服务商，自动填入服务器、端口和加密方式。切换预设会清空刚输入的授权码。列表中没有时选自定义 SMTP。',
  'SMTP 服务器':
    '填写服务商提供的发信服务器域名，例如 smtp.qq.com。不要加 https:// 或端口。自定义域名需由管理员加入 ZBLOG_MAIL_HOSTS。',
  '端口': '与连接加密方式配套填写。通常 SSL/TLS 用 465，STARTTLS 用 587，以邮箱服务商的设置为准。',
  '连接加密': 'SSL/TLS 从建立连接时就加密。STARTTLS 在连接后先升级为加密通道，再进行认证。使用 QQ 邮箱预设时选 SSL/TLS 和 465。',
  'SMTP 身份认证': '决定发信时是否提交账号和授权码。个人邮箱通常需要开启，仅在邮件服务器明确允许免认证时关闭。关闭并保存会清除已存授权码。',
  '发件人名称': '收件箱里显示的名字，可填写博客名，例如「Z-BLOG」。',
  '发件邮箱': '收件人看到的发件地址，例如 blog@example.com。一般与 SMTP 账号相同，使用别名时需先获得服务商授权。',
  'SMTP 账号': '登录发信服务器的账号。QQ 邮箱填完整邮箱地址，例如 123456@qq.com。企业邮箱请按管理员提供的账号填写。',
  '授权码': '在邮箱设置中开启 SMTP 后生成的授权码或应用专用密码。连接参数未变时可留空沿用。请勿在截图或日志中展示。',
  '连接': '等待连接服务器的最长时间。建议 5000 毫秒（5 秒），可填 1000 至 30000。',
  '读取': '等待服务器响应的超时时间。建议 10000 毫秒（10 秒），可填 1000 至 60000。',
  '写入': '向服务器写入邮件数据的超时时间。建议 10000 毫秒（10 秒），附件较大时可适当提高，最多 60000。',
  '测试收件邮箱': '填一个你能查收的邮箱。测试连接不会发信，确认发送测试邮件后才会向此地址发信。该地址不会保存。'
}
</script>
<style scoped>
.hint-button {
  display: inline-grid;
  place-items: center;
  width: 16px;
  height: 16px;
  margin-left: 6px;
  padding: 0;
  border: 1px solid currentColor;
  border-radius: 50%;
  color: var(--el-text-color-secondary);
  background: transparent;
  font: 600 12px/1 sans-serif;
  vertical-align: middle;
  cursor: help;
}
.hint-button:is(:hover, :focus-visible, [aria-expanded='true']) {
  color: var(--el-color-primary);
}
.hint-text {
  max-width: min(280px, 75vw);
  line-height: 1.7;
  overflow-wrap: anywhere;
}
</style>
