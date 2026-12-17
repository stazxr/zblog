import api from '@/utils/request'

const albumsApi = '/api/albums'
const essaysApi = '/api/essays'
const journalApi = '/api/journal'

export default {
  photos: (params) => {
    return api.httpRequest().post(`${albumsApi}/photos`, params, { silent: true, dataOnly: true })
  },
  removePhotos: (params) => {
    return api.httpRequest().post(`${albumsApi}/removePhotos`, params, { silent: true, dataOnly: true })
  },
  essaysList: (params) => {
    return api.httpRequest().get(`${essaysApi}/list`, params, { silent: true, dataOnly: true })
  },
  essaysAdd: (params) => {
    return api.httpRequest().post(`${essaysApi}/add`, params, { silent: true, dataOnly: true })
  },
  essaysEdit: (params) => {
    return api.httpRequest().post(`${essaysApi}/edit`, params, { silent: true, dataOnly: true })
  },
  essaysDelete: (params) => {
    return api.httpRequest().post(`${essaysApi}/delete`, params, { silent: true, dataOnly: true })
  },
  albumsList: (params) => {
    return api.httpRequest().get(`${albumsApi}/list`, params, { silent: true, dataOnly: true })
  },
  albumsAdd: (params) => {
    return api.httpRequest().post(`${albumsApi}/add`, params, { silent: true, dataOnly: true })
  },
  albumsEdit: (params) => {
    return api.httpRequest().post(`${albumsApi}/edit`, params, { silent: true, dataOnly: true })
  },
  albumsDelete: (params) => {
    return api.httpRequest().post(`${albumsApi}/delete`, params, { silent: true, dataOnly: true })
  },
  upload: (body) => {
    return api.httpRequest().post(`${journalApi}/upload`, body, { silent: true, dataOnly: true, timeout: 120000 })
  }
}
