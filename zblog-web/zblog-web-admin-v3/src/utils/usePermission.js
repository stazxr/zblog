import md5 from 'crypto-js/md5'
import { useSession } from '../stores/session'

export function usePermission() {
  const session = useSession()
  return code => session.perms.includes(md5(code).toString())
}
