import api from '@/utils/request'

const cacheApi = '/api/cache'

export default {
  scan: (params) => {
    return api.httpRequest().get(`${cacheApi}/scan`, params, {
      silent: true, dataOnly: true
    })
  },
  cacheValue: (key) => {
    return api.httpRequest().get(`${cacheApi}/value`, { key }, {
      silent: true, dataOnly: true
    })
  },
  deleteCache: (key) => {
    return api.httpRequest().post(`${cacheApi}/delete`, new URLSearchParams({ key }), {
      silent: true, dataOnly: true
    })
  }
}
