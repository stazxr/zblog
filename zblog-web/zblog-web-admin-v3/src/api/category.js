import api from '@/utils/request'

const categoriesApi = '/api/categories'

export default {
  queryPublicCategoryTree: () => {
    return api.httpRequest().get(`${categoriesApi}/queryPublicCategoryTree`)
  },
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
  }
}
