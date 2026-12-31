import api from '@/utils/request'

const dictApi = '/api/dict'

export default {
  queryConfListByDictKey: (params) => {
    return api.httpRequest().get(`${dictApi}/queryConfListByDictKey`, params)
  },
  getOptions: (dictKey) => {
    return api.httpRequest().get(`${dictApi}/queryConfListByDictKey`, { dictKey }, { silent: true, dataOnly: true })
  },
  dictPageList: (params) => {
    return api.httpRequest().get(`${dictApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  dictQueryDictDetail: (params) => {
    return api.httpRequest().get(`${dictApi}/queryDictDetail`, params, { silent: true, dataOnly: true })
  },
  dictAddDict: (params) => {
    return api.httpRequest().post(`${dictApi}/addDict`, params, { silent: true, dataOnly: true })
  },
  dictEditDict: (params) => {
    return api.httpRequest().post(`${dictApi}/editDict`, params, { silent: true, dataOnly: true })
  },
  dictDeleteDict: (params) => {
    return api.httpRequest().post(`${dictApi}/deleteDict`, params, { silent: true, dataOnly: true })
  },
  childItems: (pid) => {
    return api.httpRequest().get(`${dictApi}/queryChildList`, { pid }, { silent: true, dataOnly: true })
  }
}
