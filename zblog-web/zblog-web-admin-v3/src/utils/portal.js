import settings from '@/settings'

export function articleUrl(id) {
  const base = new URL(settings.portalUrl, location.origin)
  base.search = ''
  base.hash = ''
  base.pathname = base.pathname.replace(/\/+$/, '') + '/article/' + encodeURIComponent(id)
  return base.href
}
