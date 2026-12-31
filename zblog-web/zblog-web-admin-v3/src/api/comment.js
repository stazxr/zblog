import api from '@/utils/request'

const commentsApi = '/api/comments'

export default {
  pageCommentList: (params) => {
    return api.httpRequest().get(`${commentsApi}/pageList`, params)
  },
  queryCommentDetail: (params) => {
    return api.httpRequest().get(`${commentsApi}/queryCommentDetail`, params)
  },
  auditComment: (params, options) => {
    return api.httpRequest().post(`${commentsApi}/auditComment`, params, options)
  },
  deleteComment: (params) => {
    return api.httpRequest().post(`${commentsApi}/deleteComment`, new URLSearchParams(params))
  }
}
