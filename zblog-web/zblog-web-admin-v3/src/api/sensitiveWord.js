import api from '@/utils/request'

const sensitiveWordsApi = '/api/sensitiveWords'

export default {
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
