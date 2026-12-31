import api from '@/utils/request'

const friendLinksApi = '/api/friendLinks'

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
  }
}
