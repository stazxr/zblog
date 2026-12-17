import api from '@/utils/request'

const columnsApi = '/api/columns'

export default {
  // 分页查询专栏列表
  pageColumnList: (params) => {
    return api.httpRequest().get(`${columnsApi}/pageColumnList`, params, { silent: true, dataOnly: true })
  },
  // 查询专栏详情
  queryColumnDetail: (params) => {
    return api.httpRequest().get(`${columnsApi}/queryColumnDetail`, params, { silent: true, dataOnly: true })
  },
  // 新增专栏
  addColumn: (params) => {
    return api.httpRequest().post(`${columnsApi}/addColumn`, params, { silent: true, dataOnly: true })
  },
  // 编辑专栏
  editColumn: (params) => {
    return api.httpRequest().post(`${columnsApi}/editColumn`, params, { silent: true, dataOnly: true })
  },
  // 删除专栏
  deleteColumn: (params) => {
    return api
      .httpRequest()
      .post(`${columnsApi}/deleteColumn`, new URLSearchParams(params), { silent: true, dataOnly: true })
  }
}
