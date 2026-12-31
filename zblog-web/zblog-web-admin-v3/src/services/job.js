import api from '@/api/job'
import { usePagedTask } from '@/utils/usePagedTask'

export function useJobs() {
  return usePagedTask(api.jobs, { retry: ({ id, kind }) => api.retry({ id, kind }) })
}
