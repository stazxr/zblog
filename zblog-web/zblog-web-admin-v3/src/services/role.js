import api from '@/api/role'

export const { roles, assigned, authorize } = api

const list = api.rolePageList

export default {
  list,
  detail: (id) => api.roleQueryRoleDetail({ roleId: id }),
  save: (data) => (data.id == null ? api.roleAddRole(data) : api.roleEditRole(data)),
  remove: (id) => api.roleDeleteRole(new URLSearchParams({ roleId: id }))
}
