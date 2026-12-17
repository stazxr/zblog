import api from '@/api/userCenter'

export const { saveProfile, getWechat, saveWechat, sendCode, saveEmail } = api
export const personalLogs = (login, params) => (login ? api.loginLogs(params) : api.operationLogs(params))

export async function savePassword(data) {
  const { default: JSEncrypt } = await import('jsencrypt')
  const rsa = new JSEncrypt()
  rsa.setPublicKey(await api.publicKey())
  const payload = rsa.encrypt(JSON.stringify(data))
  if (!payload) throw new Error('密码加密失败')
  return api.savePassword({ _f: payload })
}
export async function saveAvatar(userId, file) {
  const data = new FormData()
  data.append('file', file, 'avatar.jpg')
  const uploaded = await api.uploadAvatar(data)
  const fileId = uploaded?.[0]?.fileId
  if (!fileId) throw new Error('头像上传未返回文件编号')
  await api.saveAvatar({ userId, fileId })
}
