import api from '@/utils/request'

const rolesApi = '/api/roles'

export default {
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
  roles: () => {
    return api.httpRequest().get(`${rolesApi}/list`, undefined, { silent: true, dataOnly: true })
  },
  assigned: (roleId) => {
    return api.httpRequest().get(`${rolesApi}/queryPermIdsByRoleId`, { roleId }, { silent: true, dataOnly: true })
  },
  authorize: (roleId, permIds, version) => {
    return api
      .httpRequest()
      .post(`${rolesApi}/authRole`, { roleId, permIds, version }, { silent: true, dataOnly: true })
  },
  batchAddUserRole: (params) => {
    return api.httpRequest().post(`${rolesApi}/batchAddUserRole`, params, { silent: true, dataOnly: true })
  },
  batchDeleteUserRole: (params) => {
    return api.httpRequest().post(`${rolesApi}/batchDeleteUserRole`, params, { silent: true, dataOnly: true })
  }
}
