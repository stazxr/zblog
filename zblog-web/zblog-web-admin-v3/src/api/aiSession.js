import api from '@/utils/request'

const adminApi = '/api/ai/admin'

export default {
  sessions: (params) => api.httpRequest().get(`${adminApi}/sessions`, params, { dataOnly: true }),
  remove: (params) => api.httpRequest().post(`${adminApi}/delete`, params, { dataOnly: true })
}
