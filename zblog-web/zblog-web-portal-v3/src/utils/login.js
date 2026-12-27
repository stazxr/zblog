/** 登录站只接受固定应用标识，回跳路径留在本站当前标签页。 */
export function signIn() {
  sessionStorage.setItem('portal:return', location.pathname + location.search + location.hash)
  const entry = import.meta.env.VITE_LOGIN_URL || (import.meta.env.DEV ? 'http://localhost:31945/' : '/login/')
  const target = new URL(entry, location.origin)
  target.searchParams.set('app', 'portal')
  location.assign(target.href)
}
