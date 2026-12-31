import api from '@/utils/request'

const pagesApi = '/api/pages'

export default {
  pagePageList: (params) => {
    return api.httpRequest().get(`${pagesApi}/pageList`, params)
  },
  pageList: (params) => {
    return api.httpRequest().get(`${pagesApi}/list`, params)
  },
  queryPageDetail: (params) => {
    return api.httpRequest().get(`${pagesApi}/queryPageDetail`, params)
  },
  addPage: (params, options) => {
    return api.httpRequest().post(`${pagesApi}/addPage`, params, options)
  },
  editPage: (params, options) => {
    return api.httpRequest().post(`${pagesApi}/editPage`, params, options)
  },
  deletePage: (params) => {
    return api.httpRequest().post(`${pagesApi}/deletePage`, new URLSearchParams(params))
  }
}
