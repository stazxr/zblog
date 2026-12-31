import api from '@/api/dict'

export const { childItems } = api

const list = api.dictPageList

export default {
  list,
  detail: (id) => api.dictQueryDictDetail({ dictId: id }),
  save: (data) => (data.id == null ? api.dictAddDict(data) : api.dictEditDict(data)),
  remove: (id) => api.dictDeleteDict(new URLSearchParams({ dictId: id }))
}
