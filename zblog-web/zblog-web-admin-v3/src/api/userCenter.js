import api from '@/utils/request'

const userApi = '/api/user'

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
  savePassword: (params) => {
    return api.httpRequest().post(`${userApi}/center/updateUserPass`, params, { silent: true, dataOnly: true })
  },
  saveAvatar: (params) => {
    return api.httpRequest().post(`${userApi}/center/updateUserHeadImg`, params, { silent: true, dataOnly: true })
  }
}
