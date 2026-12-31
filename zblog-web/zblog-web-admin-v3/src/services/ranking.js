import api from '@/api/ranking'

export async function articleStats(period = {}, source = 'ARTICLES') {
  const query = source === 'HCATQ001' ? api.categoryStats : api.articleStats
  const data = await query(period)
  if (!Array.isArray(data)) throw new Error('统计数据格式不正确')
  return data
}
