import { request } from '@/utils/request'

const center = 'user/center/'
const post = (method,data) => request({ method:'post', url:center + method, data })
export const saveProfile = data => post('updateUserProfileInfo',data)
export const getWechat = () => request({ url:center + 'queryUserWechatAccountInfo' })
export const saveWechat = data => post('updateUserWechatAccountInfo',data)
export const personalLogs = (login,params) => request({
  url:center + (login ? 'pageUserLoginLogList' : 'pageUserLogList'), params
})
export const sendCode = email => request({
  method:'post', url:'common/sendEmailCode', data:new URLSearchParams({ email, scene:'修改邮箱' })
})
export const saveEmail = data => post('updateUserEmail',data)
export async function savePassword(data) {
  const { default:JSEncrypt } = await import('jsencrypt')
  const rsa = new JSEncrypt()
  rsa.setPublicKey(await request({ url:'common/querySystemPublicKey' }))
  const payload = rsa.encrypt(JSON.stringify(data))
  if (!payload) throw new Error('密码加密失败')
  return post('updateUserPass',{ _f:payload })
}
export async function saveAvatar(userId,file) {
  const data = new FormData()
  data.append('file',file,'avatar.jpg')
  const uploaded = await request({ url:'file/uploadFile', method:'post', data, timeout:120000 })
  const fileId = uploaded?.[0]?.fileId
  if (!fileId) throw new Error('头像上传未返回文件编号')
  await post('updateUserHeadImg',{ userId, fileId })
}
