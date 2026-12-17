import api from '@/api/dashboard'
import { systemApi } from './system'

const first = { page: 1, pageSize: 1 }

export const myArticles = () => api.pageMyList({ ...first, pageSize: 5, tagStatus: '1' })
export const articleReview = () => api.queryAuditAndPublishCountInfo()
export const comments = () => api.pageCommentList(first)
export const pendingComments = () => api.pageCommentList({ ...first, status: 0 })
export const users = () => systemApi('user').list(first)

// 只在工作台保留日期，不保留日志中的用户信息。
export async function visits() {
  const { records, total } = await api.pageVisitorLogList({ ...first, pageSize: 100 })
  const dates = records.map((row) => row.visitTime?.slice(0, 10))
  if (dates.some((date) => !/^\d{4}-\d{2}-\d{2}$/.test(date)) || !Number.isFinite(Number(total)))
    throw new Error('访问日期不可用')
  return { dates, partial: Number(total) > dates.length }
}
