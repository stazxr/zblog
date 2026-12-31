import api from '@/utils/request'

const opsApi = '/api/ops'

export default {
  // 检查服务状态
  health: (params) => api.httpRequest().post(`${opsApi}/health`, params, { dataOnly: true })
}
