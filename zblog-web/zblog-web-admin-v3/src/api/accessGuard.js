import api from '@/utils/request'

const opsApi = '/api/ops'

export default {
  // 访问防护
  access: (params) => api.httpRequest().get(`${opsApi}/access`, params, { dataOnly: true }),
  // 保存防刷策略
  rule: (params) => api.httpRequest().post(`${opsApi}/rule`, params, { dataOnly: true }),
  // 添加黑名单
  block: (params) => api.httpRequest().post(`${opsApi}/block`, params, { dataOnly: true }),
  // 解除黑名单
  unblock: (params) => api.httpRequest().post(`${opsApi}/unblock`, params, { dataOnly: true })
}
