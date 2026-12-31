import api from '@/api/seo'
import { usePagedTask } from '@/utils/usePagedTask'

export function useSeo() {
  return usePagedTask(api.seo, { meta: api.meta })
}
