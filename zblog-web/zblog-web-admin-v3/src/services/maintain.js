import api from '@/api/maintain'

export const {
  versions,
  versionDetail,
  deleteVersion,
  sessions,
  kickout,
  scan,
  cacheValue,
  deleteCache,
  files,
  downloadFile,
  deleteFile
} = api
export const saveVersion = (data) => (data.id == null ? api.addVersion(data) : api.editVersion(data))

export function uploadFile(uploadType, file) {
  const data = new FormData()
  data.append('file', file)
  return api.uploadFile(uploadType, data)
}
