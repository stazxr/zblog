import api from '@/api/journalImage'

export async function image(file) {
  if (!['image/jpeg', 'image/png', 'image/webp', 'image/gif'].includes(file.type))
    throw new Error('请选择 JPG、PNG、WebP 或 GIF 图片')
  if (file.size > 10 * 1024 * 1024) throw new Error('单张图片不能超过 10 MiB')
  const body = new FormData()
  body.append('file', file)
  const result = await api.upload(body)
  return result.url
}
