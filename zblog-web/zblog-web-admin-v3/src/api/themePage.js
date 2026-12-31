import api from '@/utils/request'

const themesApi = '/api/themes'

export default {
  queryThemePageList: (params) => {
    return api.httpRequest().get(`${themesApi}/queryThemePageList`, params)
  },
  queryThemePageDetail: (params) => {
    return api.httpRequest().get(`${themesApi}/queryThemePageDetail`, params)
  },
  addThemePage: (params, options) => {
    return api.httpRequest().post(`${themesApi}/addThemePage`, params, options)
  },
  editThemePage: (params, options) => {
    return api.httpRequest().post(`${themesApi}/editThemePage`, params, options)
  },
  deleteThemePage: (params) => {
    return api.httpRequest().post(`${themesApi}/deleteThemePage`, new URLSearchParams(params))
  }
}
