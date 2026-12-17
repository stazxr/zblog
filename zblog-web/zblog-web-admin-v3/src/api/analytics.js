import api from '@/utils/request'

const visitorApi = '/api/visitor'
const visitorLogApi = '/api/visitorLog'

export default {
  pageVisitorList: (params) => {
    return api.httpRequest().get(`${visitorApi}/pageList`, params)
  },
  queryVisitorDetail: (params) => {
    return api.httpRequest().get(`${visitorApi}/queryVisitorDetail`, params)
  },
  pageVisitorLogList: (params) => {
    return api.httpRequest().get(`${visitorLogApi}/pageList`, params)
  },
  queryVisitorLogDetail: (params) => {
    return api.httpRequest().get(`${visitorLogApi}/queryVisitorLogDetail`, params)
  }
}
