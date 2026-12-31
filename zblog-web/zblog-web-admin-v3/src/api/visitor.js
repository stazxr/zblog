import api from '@/utils/request'

const visitorApi = '/api/visitor'

export default {
  pageVisitorList: (params) => {
    return api.httpRequest().get(`${visitorApi}/pageList`, params)
  },
  queryVisitorDetail: (params) => {
    return api.httpRequest().get(`${visitorApi}/queryVisitorDetail`, params)
  }
}
