import api from '@/utils/request'

const versionApi = '/api/version'

export default {
  versions: (params) => {
    return api.httpRequest().get(`${versionApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  versionDetail: (versionId) => {
    return api.httpRequest().get(`${versionApi}/queryVersionDetail`, { versionId }, { silent: true, dataOnly: true })
  },
  addVersion: (params) => {
    return api.httpRequest().post(`${versionApi}/addVersion`, params, { silent: true, dataOnly: true })
  },
  editVersion: (params) => {
    return api.httpRequest().post(`${versionApi}/editVersion`, params, { silent: true, dataOnly: true })
  },
  deleteVersion: (versionId, version) => {
    return api.httpRequest().post(`${versionApi}/deleteVersion`, new URLSearchParams({ versionId, version }), {
        silent: true, dataOnly: true
    })
  }
}
