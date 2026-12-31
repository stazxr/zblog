import api from '@/utils/request'

const barrageMessagesApi = '/api/barrageMessages'

export default {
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
  }
}
