import api from '@/utils/request'

const analyticsApi = '/api/analytics'

export default {
  articleStats: (params) => {
    return api.httpRequest().get(`${analyticsApi}/articleStats`, params, { silent: true, dataOnly: true })
  },
  categoryStats: (params) => {
    return api.httpRequest().get(`${analyticsApi}/categoryStats`, params, { silent: true, dataOnly: true })
  }
}
