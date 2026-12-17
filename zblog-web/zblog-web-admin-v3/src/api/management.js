import api from '@/utils/request'

const dictApi = '/api/dict'

export default {
  queryConfListByDictKey: (params) => {
    return api.httpRequest().get(`${dictApi}/queryConfListByDictKey`, params)
  }
}
