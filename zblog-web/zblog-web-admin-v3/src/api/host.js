import api from '@/utils/request'

const hostApi = '/api/host'

export default {
  getHost: (signal) => {
    return api.httpRequest().get(`${hostApi}/data`, undefined, { signal, silent: true, dataOnly: true })
  }
}
