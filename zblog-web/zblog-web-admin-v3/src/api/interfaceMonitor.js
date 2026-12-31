import api from '@/utils/request'

const interfacesApi = '/api/interfaces'

export default {
  getInterfaces: (params) => {
    return api.httpRequest().get(`${interfacesApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  exportInterfaces: (params) => {
    return api
      .httpRequest()
      .get(`${interfacesApi}/exportInterface`, params, { responseType: 'blob', silent: true, dataOnly: true })
  }
}
