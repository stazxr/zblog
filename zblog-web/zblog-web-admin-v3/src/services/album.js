import api from '@/api/album'

export const list = api.albumsList
export const save = (record) => (record.id ? api.albumsEdit(record) : api.albumsAdd(record))
export const remove = (id) => api.albumsDelete({ id })

export function photos(albumId, action, payload) {
  const submit = ['trash', 'purge'].includes(action) ? api.removePhotos : api.photos
  return submit({ albumId, action, ...payload })
}
