import api from '@/utils/request'

const aiApi = '/api/ai'

export default {
  display: () => api.httpRequest().get('/api/ai/admin/display', {}, { silent: true }),
  sessions: () => api.httpRequest().get(`${aiApi}/sessions`),
  turns: params => api.httpRequest().post(`${aiApi}/turns`, params),
  remove: params => api.httpRequest().post(`${aiApi}/delete`, params),
  memory: () => api.httpRequest().get(`${aiApi}/memory`),
  remember: params => api.httpRequest().post(`${aiApi}/remember`, params),
  // 读取公开文章来源
  article: params => {
    return api.httpRequest().get(`${aiApi}/article`, params)
  },
  // 千问流式对话
  chat: (params, options) => {
    return api.httpRequest().post(`${aiApi}/chat`, params, options)
  },
  // 向小隅提问
  ask: params => {
    return api.httpRequest().post(`${aiApi}/ask`, params)
  }
}
