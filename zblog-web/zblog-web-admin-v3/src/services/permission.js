import api from '@/api/permission'

export const { menus, codes, resource, publicTree } = api

async function list({ blurry, enabled, onlyShowMenu }) {
  const records = await api.permQueryPermTree({ blurry, enabled, onlyShowMenu })
  return { records, total: records.length }
}

export default {
  list,
  detail: (id) => api.permQueryPermDetail({ permId: id }),
  save: (data) => (data.id == null ? api.permAddPerm(data) : api.permEditPerm(data)),
  remove: (id) => api.permDeletePerm(new URLSearchParams({ permId: id }))
}
