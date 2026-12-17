import api from '@/utils/request'

const categoriesApi = '/api/categories'
const tagsApi = '/api/tags'

export default {
  queryCategoryTree: (params) => {
    return api.httpRequest().get(`${categoriesApi}/queryCategoryTree`, params)
  },
  queryFirstCategoryList: (params) => {
    return api.httpRequest().get(`${categoriesApi}/queryFirstCategoryList`, params)
  },
  queryCategoryDetail: (params) => {
    return api.httpRequest().get(`${categoriesApi}/queryCategoryDetail`, params)
  },
  addCategory: (params, options) => {
    return api.httpRequest().post(`${categoriesApi}/addCategory`, params, options)
  },
  editCategory: (params, options) => {
    return api.httpRequest().post(`${categoriesApi}/editCategory`, params, options)
  },
  deleteCategory: (params) => {
    return api.httpRequest().post(`${categoriesApi}/deleteCategory`, new URLSearchParams(params))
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
