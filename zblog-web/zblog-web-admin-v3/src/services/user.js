import api from '@/api/user'

const list = api.userPageList

export default {
  list,
  detail: (id) => api.userQueryUserDetail({ userId: id }),
  save: (data) => (data.id == null ? api.userAddUser(data) : api.userEditUser(data)),
  remove: (id) => api.userDeleteUser(new URLSearchParams({ userId: id }))
}
