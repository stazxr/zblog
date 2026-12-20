import api from '@/utils/request'

const articlesApi = '/api/articles'
const categoriesApi = '/api/categories'
const tagsApi = '/api/tags'
const fileApi = '/api/file'

export default {
  pageMyArticleList: (params) => {
    return api.httpRequest().get(`${articlesApi}/pageMyList`, params)
  },
  queryMyArticleCountInfo: (params) => {
    return api.httpRequest().get(`${articlesApi}/queryMyArticleCountInfo`, params)
  },
  queryMyArticleDetail: (params) => {
    return api.httpRequest().get(`${articlesApi}/queryMyArticleDetail`, params)
  },
  initArticle: (params) => {
    return api.httpRequest().post(`${articlesApi}/initArticle`, params)
  },
  saveArticle: (params) => {
    return api.httpRequest().post(`${articlesApi}/saveArticle`, params)
  },
  publishArticle: (params) => {
    return api.httpRequest().post(`${articlesApi}/publishArticle`, params)
  },
  autoPublishArticle: (params) => {
    return api.httpRequest().post(`${articlesApi}/autoPublishArticle`, params)
  },
  deleteArticle: (params) => {
    return api.httpRequest().post(`${articlesApi}/deleteArticle`, new URLSearchParams(params))
  },
  deleteArticle2: (params) => {
    return api.httpRequest().post(`${articlesApi}/deleteArticle2`, new URLSearchParams(params))
  },
  deleteArticle3: (params) => {
    return api.httpRequest().post(`${articlesApi}/deleteArticle3`, params)
  },
  resetArticle: (params) => {
    return api.httpRequest().post(`${articlesApi}/resetArticle`, new URLSearchParams(params))
  },
  autoSaveArticleContent: (params) => {
    return api.httpRequest().post(`${articlesApi}/autoSaveArticleContent`, params)
  },
  queryAutoSaveArticleContentByPage: (params) => {
    return api.httpRequest().get(`${articlesApi}/queryAutoSaveArticleContentByPage`, params)
  },
  queryAutoSaveArticleContentById: (params) => {
    return api.httpRequest().get(`${articlesApi}/queryAutoSaveArticleContentById`, params)
  },
  queryLastArticleDraft: (params) => {
    return api.httpRequest().get(`${articlesApi}/queryLastArticleDraft`, params)
  },
  pageArticleOperationLogList: (params) => {
    return api.httpRequest().get(`${articlesApi}/pageArticleOperationLogList`, params)
  },
  pageArticleVersionList: (params) => {
    return api.httpRequest().get(`${articlesApi}/pageArticleVersionList`, params)
  },
  queryArticleVersionList: (params) => {
    return api.httpRequest().get(`${articlesApi}/queryArticleVersionList`, params)
  },
  queryWeChatSyncConfig: (params) => {
    return api.httpRequest().get(`${articlesApi}/queryWeChatSyncConfig`, params)
  },
  saveWeChatSyncConfig: (params) => {
    return api.httpRequest().post(`${articlesApi}/saveWeChatSyncConfig`, params)
  },
  publishWeChat: (params) => {
    return api.httpRequest().post(`${articlesApi}/publishWeChat`, params)
  },
  uploadFile: (params) => {
    return api.httpRequest().post(`${articlesApi}/uploadFile`, params, { silent: true, timeout: 120000 })
  },
  pageAuditAndPublishList: (params, options) => {
    return api.httpRequest().get(`${articlesApi}/pageAuditAndPublishList`, params, options)
  },
  queryAuditAndPublishCountInfo: (params) => {
    return api.httpRequest().get(`${articlesApi}/queryAuditAndPublishCountInfo`, params)
  },
  reviewArticle: (params, options) => {
    return api.httpRequest().post(`${articlesApi}/reviewArticle`, params, options)
  },
  queryPublicCategoryTree: () => {
    return api.httpRequest().get(`${categoriesApi}/queryPublicCategoryTree`)
  },
  queryPublicTagList: () => {
    return api.httpRequest().get(`${tagsApi}/queryPublicTagList`)
  },
  deleteFile: (params) => {
    return api.httpRequest().post(`${fileApi}/deleteFile`, new URLSearchParams(params))
  }
}
