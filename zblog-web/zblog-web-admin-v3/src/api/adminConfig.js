import api from '@/utils/request'

const adminConfigApi = '/api/adminConfig'

export default {
  detail: (params) => {
    return api.httpRequest().get(`${adminConfigApi}/detail`, params, { silent: true, dataOnly: true })
  },
  save: (params) => {
    return api.httpRequest().post(`${adminConfigApi}/save`, params, { silent: true, dataOnly: true })
  }
}
