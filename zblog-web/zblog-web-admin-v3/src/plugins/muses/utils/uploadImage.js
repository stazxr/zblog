import { request } from '@/utils/request'

export async function uploadImage(file) {
  const data = new FormData()
  data.append('file', file, file.name || 'cover.png')
  const files = await request({ url:'file/uploadFile', method:'post', data, timeout:120000 })
  if (!files?.[0]?.fileAccessUrl) throw new Error('上传未返回图片地址')
  return files[0]
}
