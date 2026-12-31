import api from '@/utils/request'

const autoAuditsApi = '/api/autoAudits'

export default {
  pageAutoAuditRecordList: (params) => {
    return api.httpRequest().get(`${autoAuditsApi}/pageList`, params)
  },
  queryAutoAuditRecordDetail: (params) => {
    return api.httpRequest().get(`${autoAuditsApi}/queryAutoAuditRecordDetail`, params)
  }
}
