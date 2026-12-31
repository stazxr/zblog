import api from '@/utils/request'

const albumsApi = '/api/albums'

export default {
  photos: (params) => {
    return api.httpRequest().post(`${albumsApi}/photos`, params, { silent: true, dataOnly: true })
  },
  removePhotos: (params) => {
    return api.httpRequest().post(`${albumsApi}/removePhotos`, params, { silent: true, dataOnly: true })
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
  }
}
