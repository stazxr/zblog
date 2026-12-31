import api from '@/utils/request'

const journalApi = '/api/journal'

export default {
  upload: (body) => {
    return api.httpRequest().post(`${journalApi}/upload`, body, { silent: true, dataOnly: true, timeout: 120000 })
  }
}
