import api from '@/utils/request'

const adminApi = '/api/ai/admin'

export default {
  overview: () => api.httpRequest().get(`${adminApi}/overview`, {}, { dataOnly: true })
}
