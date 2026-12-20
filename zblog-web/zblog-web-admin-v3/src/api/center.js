import api from '@/utils/request'
const base = '/api/center'
export default {
  // 任务管理中心
  jobs: (params) => api.httpRequest().get(`${base}/jobs`, params, { dataOnly: true }),
  // 文件资源管理
  assets: (params) => api.httpRequest().get(`${base}/assets`, params, { dataOnly: true }),
  // SEO 管理中心
  seo: (params) => api.httpRequest().get(`${base}/seo`, params, { dataOnly: true }),
  // 重试任务
  retry: (params) => api.httpRequest().post(`${base}/retry`, params, { dataOnly: true }),
  // 文件检查
  inspect: (params) => api.httpRequest().post(`${base}/inspect`, params, { dataOnly: true }),
  // 回收资源
  trash: (params) => api.httpRequest().post(`${base}/trash`, params, { dataOnly: true }),
  // 恢复资源
  restore: (params) => api.httpRequest().post(`${base}/restore`, params, { dataOnly: true }),
  // 彻底删除资源
  purge: (params) => api.httpRequest().post(`${base}/purge`, params, { dataOnly: true }),
  // 保存文章 SEO
  meta: (params) => api.httpRequest().post(`${base}/meta`, params, { dataOnly: true }),
  // 我的素材
  library: (params) => api.httpRequest().get(`${base}/library`, params, { dataOnly: true }),
  // 清理记录
  logs: (params) => api.httpRequest().get(`${base}/logs`, params, { dataOnly: true }),
  // 资源引用
  refs: (params) => api.httpRequest().get(`${base}/refs`, params, { dataOnly: true })
}
