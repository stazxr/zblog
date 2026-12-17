import api from '@/api/journal'

export async function image(file) {
  if (!['image/jpeg', 'image/png', 'image/webp', 'image/gif'].includes(file.type))
    throw new Error('请选择 JPG、PNG、WebP 或 GIF 图片')
  if (file.size > 10 * 1024 * 1024) throw new Error('单张图片不能超过 10 MiB')
  const body = new FormData()
  body.append('file', file)
  const result = await api.upload(body)
  return result.url
}

export const list = (kind) => api[kind + 'List']()
export const save = (kind, record) => api[kind + (record.id ? 'Edit' : 'Add')](record)
export const remove = (kind, id) => api[kind + 'Delete']({ id })

export function photos(albumId, action, payload) {
  const submit = ['trash', 'purge'].includes(action) ? api.removePhotos : api.photos
  return submit({ albumId, action, ...payload })
}
