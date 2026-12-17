import api from '@/utils/request'

const userApi = '/api/user'
const commonApi = '/api/common'
const fileApi = '/api/file'

export default {
  saveProfile: (params) => {
    return api.httpRequest().post(`${userApi}/center/updateUserProfileInfo`, params, { silent: true, dataOnly: true })
  },
  getWechat: (params) => {
    return api
      .httpRequest()
      .get(`${userApi}/center/queryUserWechatAccountInfo`, params, { silent: true, dataOnly: true })
  },
  saveWechat: (params) => {
    return api
      .httpRequest()
      .post(`${userApi}/center/updateUserWechatAccountInfo`, params, { silent: true, dataOnly: true })
  },
  saveEmail: (params) => {
    return api.httpRequest().post(`${userApi}/center/updateUserEmail`, params, { silent: true, dataOnly: true })
  },
  loginLogs: (params) => {
    return api.httpRequest().get(`${userApi}/center/pageUserLoginLogList`, params, { silent: true, dataOnly: true })
  },
  operationLogs: (params) => {
    return api.httpRequest().get(`${userApi}/center/pageUserLogList`, params, { silent: true, dataOnly: true })
  },
  publicKey: (params) => {
    return api.httpRequest().get(`${commonApi}/querySystemPublicKey`, params, { silent: true, dataOnly: true })
  },
  savePassword: (params) => {
    return api.httpRequest().post(`${userApi}/center/updateUserPass`, params, { silent: true, dataOnly: true })
  },
  saveAvatar: (params) => {
    return api.httpRequest().post(`${userApi}/center/updateUserHeadImg`, params, { silent: true, dataOnly: true })
  },
  sendCode: (email) => {
    return api.httpRequest().post(`${commonApi}/sendEmailCode`, new URLSearchParams({ email, scene: '修改邮箱' }), {
      silent: true,
      dataOnly: true
    })
  },
  uploadAvatar: (data) => {
    return api.httpRequest().post(`${fileApi}/uploadFile`, data, { timeout: 120000, silent: true, dataOnly: true })
  }
}
