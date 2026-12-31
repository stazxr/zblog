import api from '@/utils/request'

export default {
  // 消息通知中心
  inbox: (params) => api.httpRequest().get(`/api/notices/inbox`, params, { dataOnly: true, silent: true }),
  // 标记消息已读
  read: (params) => api.httpRequest().post(`/api/notices/read`, params, { dataOnly: true }),
  // 发布后台公告
  publish: (params) => api.httpRequest().post(`/api/notices/publish`, params, { dataOnly: true }),
  reports: (params) => api.httpRequest().get('/api/notices/reports', params, { dataOnly: true }),
  recipients: (params) => api.httpRequest().get('/api/notices/recipients', params, { dataOnly: true }),
  retry: (params) => api.httpRequest().post('/api/notices/retry', params, { dataOnly: true })
}
