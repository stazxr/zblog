import api from '@/utils/request'

const websiteLinksApi = '/api/websiteLinks'

export default {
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
  }
}
