import api from '@/utils/request'

const visitorLogApi = '/api/visitorLog'

export default {
  pageVisitorLogList: (params) => {
    return api.httpRequest().get(`${visitorLogApi}/pageList`, params)
  },
  queryVisitorLogDetail: (params) => {
    return api.httpRequest().get(`${visitorLogApi}/queryVisitorLogDetail`, params)
  }
}
