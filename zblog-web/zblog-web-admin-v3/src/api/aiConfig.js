import api from '@/utils/request'

const aiConfigApi = '/api/ai/config'

export default {
  // 近 30 天模型用量
  usage: () => {
    return api.httpRequest().get('/api/ai/usage', {}, { silent: true, dataOnly: true })
  },
  // 查看小隅 AI 配置
  detail: params => {
    return api.httpRequest().get(`${aiConfigApi}/detail`, params, { silent: true, dataOnly: true })
  },
  // 保存小隅 AI 配置
  save: params => {
    return api.httpRequest().post(`${aiConfigApi}/save`, params, { silent: true, dataOnly: true })
  }
}
