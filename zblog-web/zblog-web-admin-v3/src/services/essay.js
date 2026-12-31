import api from '@/api/essay'

export const list = api.essaysList
export const save = (record) => (record.id ? api.essaysEdit(record) : api.essaysAdd(record))
export const remove = (id) => api.essaysDelete({ id })
