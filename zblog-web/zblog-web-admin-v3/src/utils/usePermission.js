import md5 from 'crypto-js/md5'
import { useSession } from '../stores/session'

export function includesPermission(perms, code) {
  return perms.includes(md5(code).toString())
}

export function usePermission() {
  const session = useSession()
  return (code) => includesPermission(session.perms, code)
}

// 多个权限默认全部满足，.any 表示满足任意一个。
export function checkPermission(value, any = false) {
  const codes = Array.isArray(value) ? value : [value]
  if (!codes.length || !codes.every((code) => typeof code === 'string' && code.trim())) return false
  const has = usePermission()
  return any ? codes.some(has) : codes.every(has)
}
