import api from '@/utils/request'

const versionApi = '/api/version'
const sessionsApi = '/api/sessions'
const cacheApi = '/api/cache'
const fileApi = '/api/file'

export default {
  addVersion: (params) => {
    return api.httpRequest().post(`${versionApi}/addVersion`, params, { silent: true, dataOnly: true })
  },
  editVersion: (params) => {
    return api.httpRequest().post(`${versionApi}/editVersion`, params, { silent: true, dataOnly: true })
  },
  versions: (params) => {
    return api.httpRequest().get(`${versionApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  versionDetail: (versionId) => {
    return api.httpRequest().get(`${versionApi}/queryVersionDetail`, { versionId }, { silent: true, dataOnly: true })
  },
  sessions: () => {
    return api.httpRequest().get(`${sessionsApi}/list`, undefined, { silent: true, dataOnly: true })
  },
  scan: (pattern) => {
    return api.httpRequest().get(`${cacheApi}/scan`, { pattern }, { silent: true, dataOnly: true })
  },
  cacheValue: (key) => {
    return api.httpRequest().get(`${cacheApi}/value`, { key }, { silent: true, dataOnly: true })
  },
  files: (params) => {
    return api.httpRequest().get(`${fileApi}/pageFileList`, params, { silent: true, dataOnly: true })
  },
  downloadFile: (fileId) => {
    return api
      .httpRequest()
      .get(`${fileApi}/downloadFile`, { fileId, isDown: false }, { responseType: 'blob', silent: true, dataOnly: true })
  },
  deleteVersion: (versionId) => {
    return api
      .httpRequest()
      .post(`${versionApi}/deleteVersion`, new URLSearchParams({ versionId }), { silent: true, dataOnly: true })
  },
  kickout: (userId) => {
    return api
      .httpRequest()
      .post(`${sessionsApi}/kickout`, new URLSearchParams({ userId }), { silent: true, dataOnly: true })
  },
  deleteCache: (key) => {
    return api.httpRequest().post(`${cacheApi}/delete`, new URLSearchParams({ key }), { silent: true, dataOnly: true })
  },
  deleteFile: (fileId) => {
    return api
      .httpRequest()
      .post(`${fileApi}/deleteFileTest`, new URLSearchParams({ fileId }), { silent: true, dataOnly: true })
  },
  uploadFile: (uploadType, data) => {
    return api.httpRequest().post(`${fileApi}/uploadFileTest`, data, {
      params: { uploadType },
      timeout: 120000,
      silent: true,
      dataOnly: true
    })
  },
  uploadImage: (data) => {
    return api.httpRequest().post(`${fileApi}/uploadFile`, data, { timeout: 120000, silent: true, dataOnly: true })
  }
}
