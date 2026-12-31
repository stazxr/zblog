import api from '@/api/userCenter'
import commonApi from '@/api/common'
import fileApi from '@/api/file'

export const { saveProfile, getWechat, saveWechat, saveEmail } = api
export const { sendCode } = commonApi
export const personalLogs = (login, params) => (login ? api.loginLogs(params) : api.operationLogs(params))

export async function savePassword(data) {
  const { default: JSEncrypt } = await import('jsencrypt')
  const rsa = new JSEncrypt()
  rsa.setPublicKey(await commonApi.publicKey())
  const payload = rsa.encrypt(JSON.stringify(data))
  if (!payload) throw new Error('密码加密失败')
  return api.savePassword({ _f: payload })
}
export async function saveAvatar(userId, file) {
  const data = new FormData()
  data.append('file', file, 'avatar.jpg')
  const uploaded = await fileApi.uploadAvatar(data)
  const fileId = uploaded?.[0]?.fileId
  if (!fileId) throw new Error('头像上传未返回文件编号')
  await api.saveAvatar({ userId, fileId })
}
