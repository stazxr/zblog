import { request } from '@/utils/request'

const paths = { user:'users', role:'roles', perm:'perms', dict:'dict' }
export function systemApi(kind) {
  const base = paths[kind] + '/'
  const name = kind[0].toUpperCase() + kind.slice(1)
  const key = kind + 'Id'
  return {
    async list(params) {
      if (kind !== 'perm') return request({ url:base + 'pageList', params })
      const { blurry, enabled, onlyShowMenu } = params
      const records = await request({ url:base + 'queryPermTree', params:{ blurry, enabled, onlyShowMenu } })
      return { records, total:records.length }
    },
    detail: id => request({ url:base + 'query' + name + 'Detail', params:{ [key]:id } }),
    save: data => request({ url:base + (data.id == null ? 'add' : 'edit') + name, method:'post', data }),
    remove: id => request({ url:base + 'delete' + name, method:'post', data:new URLSearchParams({ [key]:id }) })
  }
}
export const childItems = pid => request({ url:'dict/queryChildList', params:{ pid } })
export const roles = () => request({ url:'roles/list' })
export const menus = () => request({ url:'perms/queryPermTree', params:{ onlyShowMenu:true } })
export const codes = () => request({ url:'perms/queryPermCodes' })
export const resource = permCode => request({ url:'perms/queryResourceByPermCode', params:{ permCode } })
export const publicTree = () => request({ url:'perms/queryPublicPermTree' })
export const assigned = roleId => request({ url:'roles/queryPermIdsByRoleId', params:{ roleId } })
export const authorize = (roleId,permIds) => request({ url:'roles/authRole', method:'post', data:{ roleId, permIds } })
