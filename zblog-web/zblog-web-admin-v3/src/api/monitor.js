import { request } from '@/utils/request'

export const getHost = signal => request({ url: 'host/data', signal })
export const getInterfaces = params => request({ url: 'interfaces/pageList', params })
export const getOptions = dictKey => request({ url: 'dict/queryConfListByDictKey', params: { dictKey } })
export const exportInterfaces = params => request({
  url: 'interfaces/exportInterface', params, responseType: 'blob'
})
