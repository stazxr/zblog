import api from '@/utils/request'

const authApi = '/api/auth'
const rootApi = '/api'

export default {
  getSession: () => {
    return api.httpRequest().get(`${authApi}/loginId`, undefined, { silent: true, dataOnly: true })
  },
  logoutSession: () => {
    return api.httpRequest().post(`${rootApi}/logout`, undefined, { silent: true, dataOnly: true })
  }
}
