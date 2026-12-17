import md5 from 'crypto-js/md5'
import { useSession } from '../stores/session'

export function includesPermission(perms, code) {
  return perms.includes(md5(code).toString())
}

export function usePermission() {
  const session = useSession()
  return (code) => includesPermission(session.perms, code)
}
