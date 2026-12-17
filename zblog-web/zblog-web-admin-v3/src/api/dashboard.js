import api from '@/utils/request'

const articlesApi = '/api/articles'
const commentsApi = '/api/comments'
const visitorLogApi = '/api/visitorLog'

export default {
  pageMyList: (params) => {
    return api.httpRequest().get(`${articlesApi}/pageMyList`, params, { silent: true, dataOnly: true })
  },
  queryAuditAndPublishCountInfo: (params) => {
    return api
      .httpRequest()
      .get(`${articlesApi}/queryAuditAndPublishCountInfo`, params, { silent: true, dataOnly: true })
  },
  pageCommentList: (params) => {
    return api.httpRequest().get(`${commentsApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  pageVisitorLogList: (params) => {
    return api.httpRequest().get(`${visitorLogApi}/pageList`, params, { silent: true, dataOnly: true })
  }
}
