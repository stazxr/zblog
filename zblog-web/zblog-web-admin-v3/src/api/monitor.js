import api from '@/utils/request'

const hostApi = '/api/host'
const interfacesApi = '/api/interfaces'
const dictApi = '/api/dict'

const logsApi = '/api/logs'
export default {
  handleIncident: (params) => api.httpRequest().post(logsApi + '/incident', params, { silent: true, dataOnly: true }),
  logCenter: (path, params = {}) =>
    api.httpRequest().get(logsApi + '/' + path, params, { silent: true, dataOnly: true }),
  logAction: (path, body = {}) => api.httpRequest().post(logsApi + '/' + path, body, { silent: true, dataOnly: true }),
  downloadArchive: (name) =>
    api
      .httpRequest()
      .get(logsApi + '/downloadArchive', { name }, { responseType: 'blob', silent: true, dataOnly: true }),
  cleanupLogs: (version) => api.httpRequest().post(logsApi + '/cleanup', { version }, { silent: true, dataOnly: true }),
  saveLogs: (params) => api.httpRequest().post(logsApi + '/saveSettings', params, { silent: true, dataOnly: true }),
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
