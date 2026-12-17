import api from '@/api/system'

export const { childItems, roles, menus, codes, resource, publicTree, assigned, authorize } = api

export function systemApi(kind) {
  const name = kind[0].toUpperCase() + kind.slice(1)
  const key = kind + 'Id'
  return {
    async list(params) {
      if (kind !== 'perm') return api[kind + 'PageList'](params)
      const { blurry, enabled, onlyShowMenu } = params
      const records = await api.permQueryPermTree({ blurry, enabled, onlyShowMenu })
      return { records, total: records.length }
    },
    detail: (id) => api[kind + 'Query' + name + 'Detail']({ [key]: id }),
    save: (data) => api[kind + (data.id == null ? 'Add' : 'Edit') + name](data),
    remove: (id) => api[kind + 'Delete' + name](new URLSearchParams({ [key]: id }))
  }
}
