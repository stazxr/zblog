import api from '@/utils/request'

const hostApi = '/api/host'
const interfacesApi = '/api/interfaces'
const dictApi = '/api/dict'

const logsApi = '/api/logs'
export default {
  getHost: (signal) => {
    return api.httpRequest().get(`${hostApi}/data`, undefined, { signal, silent: true, dataOnly: true })
  },
  getInterfaces: (params) => {
    return api.httpRequest().get(`${interfacesApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  getOptions: (dictKey) => {
    return api.httpRequest().get(`${dictApi}/queryConfListByDictKey`, { dictKey }, { silent: true, dataOnly: true })
  },
  exportInterfaces: (params) => {
    return api
      .httpRequest()
      .get(`${interfacesApi}/exportInterface`, params, { responseType: 'blob', silent: true, dataOnly: true })
  },
  queryLogException: (resource, params) => {
    return api.httpRequest().get(`${logsApi}/query${resource}ExpDetail`, params, { silent: true, dataOnly: true })
  },
  deleteLogs: (resource, params) => {
    return api.httpRequest().post(`${logsApi}/delete${resource}`, params, { silent: true, dataOnly: true })
  },
  exportLogs: (resource, params) => {
    return api
      .httpRequest()
      .get(`${logsApi}/export${resource}`, params, { responseType: 'blob', silent: true, dataOnly: true })
  },
  pageLogs: (resource, params) => {
    return api.httpRequest().get(`${logsApi}/page${resource}List`, params, { silent: true, dataOnly: true })
  }
}
