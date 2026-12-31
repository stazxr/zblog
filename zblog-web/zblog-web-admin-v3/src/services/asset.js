import api from '@/api/asset'
import { usePagedTask } from '@/utils/usePagedTask'

export const refs = api.refs

export function useLibrary() {
  return usePagedTask(api.library, {}, false)
}

export function useAssets() {
  const query = (params) => (params.filter === 'logs' ? api.logs(params) : api.assets(params))
  const action =
    (submit) =>
    ({ id, kind }) =>
      submit({ id, kind })
  return usePagedTask(query, {
    inspect: action(api.inspect),
    trash: action(api.trash),
    restore: action(api.restore),
    purge: action(api.purge)
  })
}
