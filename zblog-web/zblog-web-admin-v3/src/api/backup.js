import api from '@/utils/request'

const opsApi = '/api/ops'

export default {
  // 查看数据库备份
  backups: (params) => api.httpRequest().get(`${opsApi}/backups`, params, { dataOnly: true }),
  // 执行数据库备份
  backup: (params) => api.httpRequest().post(`${opsApi}/backup`, params, { dataOnly: true }),
  // 校验备份文件
  verify: (params) => api.httpRequest().post(`${opsApi}/verify`, params, { dataOnly: true })
}
