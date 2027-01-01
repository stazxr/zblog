import { dataRequest } from '@/utils/request'

const versionApi = '/api/version'

export default {
  versions: (params) => {
    return dataRequest.get(`${versionApi}/pageList`, params)
  },
  versionDetail: (versionId) => {
    return dataRequest.get(`${versionApi}/queryVersionDetail`, { versionId })
  },
  addVersion: (params) => {
    return dataRequest.post(`${versionApi}/addVersion`, params)
  },
  editVersion: (params) => {
    return dataRequest.post(`${versionApi}/editVersion`, params)
  },
  deleteVersion: (versionId, version) => {
    return dataRequest.post(`${versionApi}/deleteVersion`, new URLSearchParams({ versionId, version }))
  },
  latestRelease: () => {
    return dataRequest.get(`${versionApi}/queryLatestVersionName`)
  }
}
