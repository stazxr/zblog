import api from '@/utils/request'

const websiteConfigApi = '/api/websiteConfig'

export default {
  queryWebsiteConfigDetail: (params) => {
    return api.httpRequest().get(`${websiteConfigApi}/detail`, params)
  },
  editWebsiteConfig: (params) => {
    return api.httpRequest().post(`${websiteConfigApi}/edit`, params)
  }
}
