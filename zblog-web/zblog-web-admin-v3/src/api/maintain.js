import { request } from '@/utils/request'

function postForm(url, fields) {
  return request({ url, method:'post', data:new URLSearchParams(fields) })
}
export const versions = params => request({ url:'version/pageList', params })
export const versionDetail = versionId => request({ url:'version/queryVersionDetail', params:{ versionId } })
export const saveVersion = data => request({
  url:data.id == null ? 'version/addVersion' : 'version/editVersion', method:'post', data
})
export const deleteVersion = versionId => postForm('version/deleteVersion', { versionId })
export const sessions = () => request({ url:'sessions/list' })
export const kickout = userId => postForm('sessions/kickout', { userId })
export const scan = pattern => request({ url:'cache/scan', params:{ pattern } })
export const cacheValue = key => request({ url:'cache/value', params:{ key } })
export const deleteCache = key => postForm('cache/delete', { key })
export const files = params => request({ url:'file/pageFileList', params })
export const downloadFile = fileId => request({
  url:'file/downloadFile', params:{ fileId, isDown:false }, responseType:'blob'
})
export const deleteFile = fileId => postForm('file/deleteFileTest', { fileId })
export function uploadFile(uploadType, file) {
  const data = new FormData()
  data.append('file', file)
  return request({ url:'file/uploadFileTest', method:'post', params:{ uploadType }, data, timeout:120000 })
}
