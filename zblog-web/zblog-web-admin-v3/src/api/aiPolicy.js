import api from '@/utils/request'

const adminApi = '/api/ai/admin'

export default {
  // 角色配置
  persona: () => api.httpRequest().get(`${adminApi}/persona`, {}, { dataOnly: true }),
  savePersona: (params) => api.httpRequest().post(`${adminApi}/persona/save`, params, { dataOnly: true }),
  // 模型参数
  generation: () => api.httpRequest().get(`${adminApi}/generation`, {}, { dataOnly: true }),
  saveGeneration: (params) => api.httpRequest().post(`${adminApi}/generation/save`, params, { dataOnly: true }),
  // 知识库配置
  knowledge: () => api.httpRequest().get(`${adminApi}/knowledge`, {}, { dataOnly: true }),
  saveKnowledge: (params) => api.httpRequest().post(`${adminApi}/knowledge/save`, params, { dataOnly: true }),
  // 安全策略
  safety: () => api.httpRequest().get(`${adminApi}/safety`, {}, { dataOnly: true }),
  saveSafety: (params) => api.httpRequest().post(`${adminApi}/safety/save`, params, { dataOnly: true })
}
