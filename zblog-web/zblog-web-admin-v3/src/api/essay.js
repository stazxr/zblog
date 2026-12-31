import api from '@/utils/request'

const essaysApi = '/api/essays'

export default {
  essaysList: (params) => {
    return api.httpRequest().get(`${essaysApi}/list`, params, { silent: true, dataOnly: true })
  },
  essaysAdd: (params) => {
    return api.httpRequest().post(`${essaysApi}/add`, params, { silent: true, dataOnly: true })
  },
  essaysEdit: (params) => {
    return api.httpRequest().post(`${essaysApi}/edit`, params, { silent: true, dataOnly: true })
  },
  essaysDelete: (params) => {
    return api.httpRequest().post(`${essaysApi}/delete`, params, { silent: true, dataOnly: true })
  }
}
