import api from '@/utils/request'

const commonApi = '/api/common'

export default {
  publicKey: (params) => {
    return api.httpRequest().get(`${commonApi}/querySystemPublicKey`, params, { silent: true, dataOnly: true })
  },
  sendCode: (email) => {
    return api.httpRequest().post(`${commonApi}/sendEmailCode`, new URLSearchParams({ email, scene: '修改邮箱' }), {
      silent: true,
      dataOnly: true
    })
  }
}
