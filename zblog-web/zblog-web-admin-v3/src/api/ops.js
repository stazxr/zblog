import api from '@/utils/request'

const opsApi = '/api/ops'

export default {
  // 消息通知中心
  inbox: params => api.httpRequest().get(`/api/notices/inbox`, params, { dataOnly: true, silent: true }),
  // 标记消息已读
  read: params => api.httpRequest().post(`/api/notices/read`, params, { dataOnly: true }),
  // 发布后台公告
  publish: params => api.httpRequest().post(`/api/notices/publish`, params, { dataOnly: true }),
  reports: params => api.httpRequest().get('/api/notices/reports', params, { dataOnly: true }),
  recipients: params => api.httpRequest().get('/api/notices/recipients', params, { dataOnly: true }),
  retry: params => api.httpRequest().post('/api/notices/retry', params, { dataOnly: true }),
  // 访问防护
  access: params => api.httpRequest().get(`${opsApi}/access`, params, { dataOnly: true }),
  // 保存防刷策略
  rule: params => api.httpRequest().post(`${opsApi}/rule`, params, { dataOnly: true }),
  // 添加黑名单
  block: params => api.httpRequest().post(`${opsApi}/block`, params, { dataOnly: true }),
  // 解除黑名单
  unblock: params => api.httpRequest().post(`${opsApi}/unblock`, params, { dataOnly: true }),
  // 检查服务状态
  health: params => api.httpRequest().post(`${opsApi}/health`, params, { dataOnly: true }),
  // 查看数据库备份
  backups: params => api.httpRequest().get(`${opsApi}/backups`, params, { dataOnly: true }),
  // 执行数据库备份
  backup: params => api.httpRequest().post(`${opsApi}/backup`, params, { dataOnly: true }),
  // 校验备份文件
  verify: params => api.httpRequest().post(`${opsApi}/verify`, params, { dataOnly: true })
}
