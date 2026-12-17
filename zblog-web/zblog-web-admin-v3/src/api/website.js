import api from '@/utils/request'

const friendLinksApi = '/api/friendLinks'
const pagesApi = '/api/pages'
const themesApi = '/api/themes'
const websiteConfigApi = '/api/websiteConfig'
const websiteLinksApi = '/api/websiteLinks'
const usersApi = '/api/users'
const dictApi = '/api/dict'

export default {
  pageFriendLinkList: (params) => {
    return api.httpRequest().get(`${friendLinksApi}/pageList`, params)
  },
  queryFriendLinkDetail: (params) => {
    return api.httpRequest().get(`${friendLinksApi}/queryFriendLinkDetail`, params)
  },
  addFriendLink: (params, options) => {
    return api.httpRequest().post(`${friendLinksApi}/addFriendLink`, params, options)
  },
  editFriendLink: (params, options) => {
    return api.httpRequest().post(`${friendLinksApi}/editFriendLink`, params, options)
  },
  auditFriendLink: (params, options) => {
    return api.httpRequest().post(`${friendLinksApi}/auditFriendLink`, params, options)
  },
  deleteFriendLink: (params) => {
    return api.httpRequest().post(`${friendLinksApi}/deleteFriendLink`, new URLSearchParams(params))
  },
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
  },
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
  },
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
  },
  queryWebsiteConfigDetail: (params) => {
    return api.httpRequest().get(`${websiteConfigApi}/detail`, params)
  },
  editWebsiteConfig: (params) => {
    return api.httpRequest().post(`${websiteConfigApi}/edit`, params)
  },
  pageWebsiteLinkList: (params) => {
    return api.httpRequest().get(`${websiteLinksApi}/pageList`, params)
  },
  queryWebsiteLinkDetail: (params) => {
    return api.httpRequest().get(`${websiteLinksApi}/queryWebsiteLinkDetail`, params)
  },
  addWebsiteLink: (params, options) => {
    return api.httpRequest().post(`${websiteLinksApi}/addWebsiteLink`, params, options)
  },
  editWebsiteLink: (params, options) => {
    return api.httpRequest().post(`${websiteLinksApi}/editWebsiteLink`, params, options)
  },
  deleteWebsiteLink: (params) => {
    return api.httpRequest().post(`${websiteLinksApi}/deleteWebsiteLink`, new URLSearchParams(params))
  },
  pageListOfPublic: (params) => {
    return api.httpRequest().get(`${usersApi}/pageListOfPublic`, params)
  },
  queryConfListByDictKey: (params) => {
    return api.httpRequest().get(`${dictApi}/queryConfListByDictKey`, params)
  }
}
