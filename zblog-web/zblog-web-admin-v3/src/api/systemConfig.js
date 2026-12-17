import api from '@/utils/request'

const systemConfigApi = '/api/systemConfig'

export default {
  detail: (params) => {
    return api.httpRequest().get(`${systemConfigApi}/detail`, params, { silent: true, dataOnly: true })
  },
  save: (params) => {
    return api.httpRequest().post(`${systemConfigApi}/save`, params, { silent: true, dataOnly: true })
  }
}
