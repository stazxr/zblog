import api from '@/utils/request'

const sessionsApi = '/api/sessions'

export default {
  // 查询在线用户列表
  sessions: () => {
    return api.httpRequest().get(`${sessionsApi}/list`, undefined, {
      silent: true, dataOnly: true
    })
  },
  // 踢出用户
  kickout: (userId) => {
    return api.httpRequest().post(`${sessionsApi}/kickout`, new URLSearchParams({ userId }), {
      silent: true, dataOnly: true
    })
  }
}
