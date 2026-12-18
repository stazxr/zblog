export function articleUrl(id) {
  const base = new URL(import.meta.env.VITE_PORTAL_URL, location.origin)
  base.search = ''
  base.hash = ''
  base.pathname = base.pathname.replace(/\/+$/, '') + '/article/' + encodeURIComponent(id)
  return base.href
}
