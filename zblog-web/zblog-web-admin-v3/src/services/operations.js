import api from '@/api/operations'

export async function readPosition() {
  const data = await api.detail({ position: 'HOME' })
  if (!Array.isArray(data?.items) || !Number.isInteger(data.version)) throw new Error('推荐配置格式不正确')
  return data
}
export async function writePosition(position) {
  const result = await api.save({ ...position, position: 'HOME' })
  if (!Number.isInteger(result?.version)) throw new Error('未收到配置版本号，请刷新确认')
  return { ...position, version: result.version }
}

export async function articleStats(period = {}, source = 'ARTICLES') {
  const query = source === 'HCATQ001' ? api.categoryStats : source === 'RECOQ001' ? api.candidates : api.articleStats
  const data = await query(period)
  if (!Array.isArray(data)) throw new Error('统计数据格式不正确')
  return data
}
