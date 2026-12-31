import api from '@/utils/request'

const fileApi = '/api/file'

export default {
  deleteArticleFile: (params) => {
    return api.httpRequest().post(`${fileApi}/deleteFile`, new URLSearchParams(params))
  },
  files: (params) => {
    return api.httpRequest().get(`${fileApi}/pageFileList`, params, { silent: true, dataOnly: true })
  },
  downloadFile: (fileId) => {
    return api
      .httpRequest()
      .get(`${fileApi}/downloadFile`, { fileId, isDown: false }, { responseType: 'blob', silent: true, dataOnly: true })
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
  },
  uploadAvatar: (data) => {
    return api.httpRequest().post(`${fileApi}/uploadFile`, data, { timeout: 120000, silent: true, dataOnly: true })
  }
}
