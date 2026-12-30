import api from '@/utils/request'

const usersApi = '/api/users'
const rolesApi = '/api/roles'
const permsApi = '/api/perms'
const dictApi = '/api/dict'

export default {
  userPageList: (params) => {
    return api.httpRequest().get(`${usersApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  userQueryUserDetail: (params) => {
    return api.httpRequest().get(`${usersApi}/queryUserDetail`, params, { silent: true, dataOnly: true })
  },
  userAddUser: (params) => {
    return api.httpRequest().post(`${usersApi}/addUser`, params, { silent: true, dataOnly: true })
  },
  userEditUser: (params) => {
    return api.httpRequest().post(`${usersApi}/editUser`, params, { silent: true, dataOnly: true })
  },
  userDeleteUser: (params) => {
    return api.httpRequest().post(`${usersApi}/deleteUser`, params, { silent: true, dataOnly: true })
  },
  rolePageList: (params) => {
    return api.httpRequest().get(`${rolesApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  roleQueryRoleDetail: (params) => {
    return api.httpRequest().get(`${rolesApi}/queryRoleDetail`, params, { silent: true, dataOnly: true })
  },
  roleAddRole: (params) => {
    return api.httpRequest().post(`${rolesApi}/addRole`, params, { silent: true, dataOnly: true })
  },
  roleEditRole: (params) => {
    return api.httpRequest().post(`${rolesApi}/editRole`, params, { silent: true, dataOnly: true })
  },
  roleDeleteRole: (params) => {
    return api.httpRequest().post(`${rolesApi}/deleteRole`, params, { silent: true, dataOnly: true })
  },
  permQueryPermTree: (params) => {
    return api.httpRequest().get(`${permsApi}/queryPermTree`, params, { silent: true, dataOnly: true })
  },
  permQueryPermDetail: (params) => {
    return api.httpRequest().get(`${permsApi}/queryPermDetail`, params, { silent: true, dataOnly: true })
  },
  permAddPerm: (params) => {
    return api.httpRequest().post(`${permsApi}/addPerm`, params, { silent: true, dataOnly: true })
  },
  permEditPerm: (params) => {
    return api.httpRequest().post(`${permsApi}/editPerm`, params, { silent: true, dataOnly: true })
  },
  permDeletePerm: (params) => {
    return api.httpRequest().post(`${permsApi}/deletePerm`, params, { silent: true, dataOnly: true })
  },
  dictPageList: (params) => {
    return api.httpRequest().get(`${dictApi}/pageList`, params, { silent: true, dataOnly: true })
  },
  dictQueryDictDetail: (params) => {
    return api.httpRequest().get(`${dictApi}/queryDictDetail`, params, { silent: true, dataOnly: true })
  },
  dictAddDict: (params) => {
    return api.httpRequest().post(`${dictApi}/addDict`, params, { silent: true, dataOnly: true })
  },
  dictEditDict: (params) => {
    return api.httpRequest().post(`${dictApi}/editDict`, params, { silent: true, dataOnly: true })
  },
  dictDeleteDict: (params) => {
    return api.httpRequest().post(`${dictApi}/deleteDict`, params, { silent: true, dataOnly: true })
  },
  childItems: (pid) => {
    return api.httpRequest().get(`${dictApi}/queryChildList`, { pid }, { silent: true, dataOnly: true })
  },
  roles: () => {
    return api.httpRequest().get(`${rolesApi}/list`, undefined, { silent: true, dataOnly: true })
  },
  menus: () => {
    return api.httpRequest().get(`${permsApi}/queryPermTree`, { onlyShowMenu: true }, { silent: true, dataOnly: true })
  },
  codes: () => {
    return api.httpRequest().get(`${permsApi}/queryPermCodes`, undefined, { silent: true, dataOnly: true })
  },
  resource: (permCode) => {
    return api.httpRequest().get(`${permsApi}/queryResourceByPermCode`, { permCode }, { silent: true, dataOnly: true })
  },
  publicTree: () => {
    return api.httpRequest().get(`${permsApi}/queryPublicPermTree`, undefined, { silent: true, dataOnly: true })
  },
  assigned: (roleId) => {
    return api.httpRequest().get(`${rolesApi}/queryPermIdsByRoleId`, { roleId }, { silent: true, dataOnly: true })
  },
  authorize: (roleId, permIds, version) => {
    return api.httpRequest().post(`${rolesApi}/authRole`, { roleId, permIds, version }, { silent: true, dataOnly: true })
  },
  pagePublicUsers: (params) => {
    return api.httpRequest().get(`${usersApi}/pageListOfPublic`, params, { silent: true, dataOnly: true })
  },
  batchAddUserRole: (params) => {
    return api.httpRequest().post(`${rolesApi}/batchAddUserRole`, params, { silent: true, dataOnly: true })
  },
  batchDeleteUserRole: (params) => {
    return api.httpRequest().post(`${rolesApi}/batchDeleteUserRole`, params, { silent: true, dataOnly: true })
  }
}
