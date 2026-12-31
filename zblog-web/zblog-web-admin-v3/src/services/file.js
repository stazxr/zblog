import api from '@/api/file'

export const { files, downloadFile, deleteFile } = api

export function uploadFile(uploadType, file) {
  const data = new FormData()
  data.append('file', file)
  return api.uploadFile(uploadType, data)
}
