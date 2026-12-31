import api from '@/utils/request'

const tagsApi = '/api/tags'

export default {
  queryPublicTagList: () => {
    return api.httpRequest().get(`${tagsApi}/queryPublicTagList`)
  },
  pageTagList: (params) => {
    return api.httpRequest().get(`${tagsApi}/pageList`, params)
  },
  queryTagDetail: (params) => {
    return api.httpRequest().get(`${tagsApi}/queryTagDetail`, params)
  },
  addTag: (params, options) => {
    return api.httpRequest().post(`${tagsApi}/addTag`, params, options)
  },
  editTag: (params, options) => {
    return api.httpRequest().post(`${tagsApi}/editTag`, params, options)
  },
  deleteTag: (params) => {
    return api.httpRequest().post(`${tagsApi}/deleteTag`, new URLSearchParams(params))
  }
}
