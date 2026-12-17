import api from '@/api/maintain'

export async function uploadImage(file) {
  const data = new FormData()
  data.append('file', file, file.name || 'cover.png')
  const files = await api.uploadImage(data)
  if (!files?.[0]?.fileAccessUrl) throw new Error('上传未返回图片地址')
  return files[0]
}
