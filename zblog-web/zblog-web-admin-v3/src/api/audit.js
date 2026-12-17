import api from '@/utils/request'

const commentsApi = '/api/comments'
const barrageMessagesApi = '/api/barrageMessages'
const autoAuditsApi = '/api/autoAudits'
const sensitiveWordsApi = '/api/sensitiveWords'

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
  },
  pageBarrageMessageList: (params) => {
    return api.httpRequest().get(`${barrageMessagesApi}/pageList`, params)
  },
  queryBarrageMessageDetail: (params) => {
    return api.httpRequest().get(`${barrageMessagesApi}/queryBarrageMessageDetail`, params)
  },
  auditBarrageMessage: (params, options) => {
    return api.httpRequest().post(`${barrageMessagesApi}/auditBarrageMessage`, params, options)
  },
  deleteBarrageMessage: (params) => {
    return api.httpRequest().post(`${barrageMessagesApi}/deleteBarrageMessage`, new URLSearchParams(params))
  },
  pageAutoAuditRecordList: (params) => {
    return api.httpRequest().get(`${autoAuditsApi}/pageList`, params)
  },
  queryAutoAuditRecordDetail: (params) => {
    return api.httpRequest().get(`${autoAuditsApi}/queryAutoAuditRecordDetail`, params)
  },
  pageSensitiveWordList: (params) => {
    return api.httpRequest().get(`${sensitiveWordsApi}/pageList`, params)
  },
  addSensitiveWord: (params, options) => {
    return api.httpRequest().post(`${sensitiveWordsApi}/addSensitiveWord`, params, options)
  },
  editSensitiveWord: (params, options) => {
    return api.httpRequest().post(`${sensitiveWordsApi}/editSensitiveWord`, params, options)
  },
  deleteSensitiveWord: (params) => {
    return api.httpRequest().post(`${sensitiveWordsApi}/deleteSensitiveWord`, new URLSearchParams(params))
  }
}
