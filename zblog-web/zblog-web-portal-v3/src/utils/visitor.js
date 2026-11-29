import portal from '@/api/portal'
import { v4 as uuidv4 } from 'uuid'
import storage from '@/utils/storage'
import { STORAGE_KEYS } from '@/constants/storage'

/**
 * 获取访客id
 */
export function getVisitorId() {
  let visitorId = storage.get(STORAGE_KEYS.VISITOR_ID)
  if (!visitorId) {
    visitorId = uuidv4().replace(/-/g, '')
    storage.set(STORAGE_KEYS.VISITOR_ID, visitorId)
  }
  return visitorId
}

/**
 * 获取访客日志
 */
export async function recordVisitorLog() {
  // return portal.recordVisitorLog().catch(e => {
  //  console.error('记录操作日志异常', e)
  // })
  try {
    await portal.recordVisitorLog()
  } catch (e) {
    console.error('记录操作日志异常', e)
  }
}
