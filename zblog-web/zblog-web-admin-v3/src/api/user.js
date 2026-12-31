import api from '@/utils/request'

const usersApi = '/api/users'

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
  pagePublicUsers: (params) => {
    return api.httpRequest().get(`${usersApi}/pageListOfPublic`, params, { silent: true, dataOnly: true })
  },
  pageListOfPublic: (params) => {
    return api.httpRequest().get(`${usersApi}/pageListOfPublic`, params)
  }
}
