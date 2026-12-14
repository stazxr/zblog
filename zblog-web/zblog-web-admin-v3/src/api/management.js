import { request } from '@/utils/request'
import { MusesMessage } from '@/plugins/muses/message'

export async function send(config) {
  try {
    const data = await request(config)
    return { data, message:'操作成功' }
  } catch (error) {
    MusesMessage.error(error.message)
    throw error
  }
}

export const queryConfListByDictKey = params => send({ url:'dict/queryConfListByDictKey', params })
