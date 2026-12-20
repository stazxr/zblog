import api from '@/utils/request'
const base = '/api/mailCenter'
export default {
  // 查看邮件配置
  detail: (params) =>
    api.httpRequest().get(`${base}/detail`, params, { dataOnly: true, silent: true, timeout: 150000 }),
  // 保存邮件配置
  save: (params) => api.httpRequest().post(`${base}/save`, params, { dataOnly: true, silent: true, timeout: 150000 }),
  // 测试邮件连接
  check: (params) => api.httpRequest().post(`${base}/check`, params, { dataOnly: true, silent: true, timeout: 150000 }),
  // 发送测试邮件
  test: (params) => api.httpRequest().post(`${base}/test`, params, { dataOnly: true, silent: true, timeout: 150000 }),
  // 查看邮件记录
  history: (params) =>
    api.httpRequest().get(`${base}/history`, params, { dataOnly: true, silent: true, timeout: 150000 }),
  // 重试失败邮件
  retry: (params) => api.httpRequest().post(`${base}/retry`, params, { dataOnly: true, silent: true, timeout: 150000 })
}
