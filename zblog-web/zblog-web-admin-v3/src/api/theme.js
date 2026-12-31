import api from '@/utils/request'

const themesApi = '/api/themes'

export default {
  pageThemeList: (params) => {
    return api.httpRequest().get(`${themesApi}/pageList`, params)
  },
  queryThemeDetail: (params) => {
    return api.httpRequest().get(`${themesApi}/queryThemeDetail`, params)
  },
  addTheme: (params, options) => {
    return api.httpRequest().post(`${themesApi}/addTheme`, params, options)
  },
  editTheme: (params, options) => {
    return api.httpRequest().post(`${themesApi}/editTheme`, params, options)
  },
  editUserThemeStatus: (params) => {
    return api.httpRequest().post(`${themesApi}/editUserThemeStatus`, params)
  },
  upgradeTheme: (params) => {
    return api.httpRequest().post(`${themesApi}/upgradeTheme`, new URLSearchParams(params))
  },
  editSystemThemeStatus: (params) => {
    return api.httpRequest().post(`${themesApi}/editSystemThemeStatus`, params)
  },
  deleteTheme: (params) => {
    return api.httpRequest().post(`${themesApi}/deleteTheme`, new URLSearchParams(params))
  }
}
