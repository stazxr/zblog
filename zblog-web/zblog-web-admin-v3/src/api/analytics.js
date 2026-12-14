import { send } from './management'

export const pageVisitorList = params => send({ url:'visitor/pageList', params })
export const queryVisitorDetail = params => send({ url:'visitor/queryVisitorDetail', params })
export const pageVisitorLogList = params => send({ url:'visitorLog/pageList', params })
export const queryVisitorLogDetail = params => send({ url:'visitorLog/queryVisitorLogDetail', params })
