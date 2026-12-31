import api from '@/utils/request'

const permsApi = '/api/perms'

export default {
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
  }
}
