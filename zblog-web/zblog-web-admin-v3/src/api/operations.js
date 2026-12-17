import api from '@/utils/request'

const recommendationsApi = '/api/recommendations'
const analyticsApi = '/api/analytics'

export default {
  detail: (params) => {
    return api.httpRequest().get(`${recommendationsApi}/detail`, params, { silent: true, dataOnly: true })
  },
  save: (params) => {
    return api.httpRequest().post(`${recommendationsApi}/save`, params, { silent: true, dataOnly: true })
  },
  candidates: (params) => {
    return api.httpRequest().get(`${recommendationsApi}/candidates`, params, { silent: true, dataOnly: true })
  },
  articleStats: (params) => {
    return api.httpRequest().get(`${analyticsApi}/articleStats`, params, { silent: true, dataOnly: true })
  },
  categoryStats: (params) => {
    return api.httpRequest().get(`${analyticsApi}/categoryStats`, params, { silent: true, dataOnly: true })
  }
}
