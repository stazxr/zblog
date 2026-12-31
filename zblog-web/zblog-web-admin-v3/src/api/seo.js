import api from '@/utils/request'
const base = '/api/center'
export default {
  // SEO 管理中心
  seo: (params) => api.httpRequest().get(`${base}/seo`, params, { dataOnly: true }),
  // 保存文章 SEO
  meta: (params) => api.httpRequest().post(`${base}/meta`, params, { dataOnly: true })
}
