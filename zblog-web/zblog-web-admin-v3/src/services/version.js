import api from '@/api/version'

export const { versions, versionDetail, deleteVersion } = api

export const saveVersion = (data) => (data.id == null ? api.addVersion(data) : api.editVersion(data))
