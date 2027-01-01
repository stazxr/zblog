import { ref } from 'vue'
import api from '@/api/version'

export const { versions, versionDetail, deleteVersion } = api

export const releaseRevision = ref(0)

export async function latestReleaseName() {
  const name = await api.latestRelease()
  return /^\d/.test(name) ? `v${name}` : name
}

export async function saveVersion(data) {
  const result = await (data.id == null ? api.addVersion(data) : api.editVersion(data))
  releaseRevision.value++
  return result
}
