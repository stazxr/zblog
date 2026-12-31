import api from '@/utils/request'
const base = '/api/center'
export default {
  // 任务管理中心
  jobs: (params) => api.httpRequest().get(`${base}/jobs`, params, { dataOnly: true }),
  // 重试任务
  retry: (params) => api.httpRequest().post(`${base}/retry`, params, { dataOnly: true })
}
