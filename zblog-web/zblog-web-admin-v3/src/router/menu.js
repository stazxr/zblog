const pages = import.meta.glob('../views/**/*.vue')
const names = {
  'admin/analytics/hotArticle/index': 'HotArticle',
  'admin/content/article/index': 'MyArticle',
  'admin/content/article/template/addOrEditArticle': 'AddOrEditArticle',
  'admin/audit/article/index': 'Article'
}

export function buildMenu(nodes, perms, parent = '', ancestors = [], paths = new Set()) {
  if (!Array.isArray(nodes)) return []
  return nodes.flatMap((node) => {
    if (!node || typeof node.path !== 'string') return []
    if ([node.enabled, node.meta?.enabled].some((value) => [false, 0, '0', 'false'].includes(value))) return []
    const invisible =
      [node.show, node.meta?.show].some((value) => [false, 0, '0', 'false'].includes(value)) ||
      [node.hidden, node.meta?.hidden].some((value) => [true, 1, '1', 'true'].includes(value))
    if (/^https?:\/\//i.test(node.path)) {
      // 一级外链的标题和图标由后端放在唯一子节点上。
      const link = node.component === 'Layout' ? node.children?.[0] : node
      if (invisible || !link || link.hidden || link.show === false || link.enabled === false) return []
      try {
        const url = new URL(node.path)
        if (url.username || url.password) return []
        return [{ path: url.href, href: url.href, title: link.meta?.title || node.name || url.hostname,
          icon: link.meta?.icon || node.icon, children: [], hidden: false }]
      } catch {
        return []
      }
    }
    if (!node.path.trim() || /^(?:[a-z]+:|\/\/)|[?#\\()*]|(?:^|\/)\.{1,2}(?:\/|$)/i.test(node.path)) return []
    const path = (node.path.startsWith('/') ? node.path : parent + '/' + node.path).replace(/\/{2,}/g, '/')
    if (['/', '/login', '/forceUpdatePass', '/dashboard', '/403', '/404'].includes(path)) return []
    // 后端为独立一级页面生成 Layout/index，保留真实路由与缓存配置。
    const only = node.children?.length === 1 ? node.children[0] : null
    if (!parent && node.component === 'Layout' && !node.meta && only?.path === 'index') {
      const direct = buildMenu([only], perms, path, ancestors, paths)
      if (invisible)
        direct.forEach((entry) => {
          entry.hidden = true
        })
      return direct
    }
    const title = node.meta?.title || node.name || path
    const trail = [...ancestors, title]
    const component = pages['../views/' + node.component + '.vue']
    if (component && paths.has(path)) return []
    if (component) paths.add(path)
    const children = buildMenu(node.children || [], perms, path, trail, paths)
    const emptyGroup = !component && !children.some((child) => !child.hidden)
    const hidden = emptyGroup || invisible
    return [
      {
        path,
        title,
        trail,
        viewKey: node.component,
        cache: [true, 1, '1', 'true'].includes(node.meta?.cache),
        name: names[node.component] || (typeof node.name === 'string' ? node.name.trim() : undefined),
        icon: node.meta?.icon || node.icon,
        component,
        hidden,
        children
      }
    ]
  })
}
let removers = []
export function registerMenu(router, entries) {
  for (const remove of removers) remove()
  removers = []
  function add(entry) {
    if (entry.component) {
      const meta = { trail: entry.trail, cache: entry.cache, view: entry.component }
      // 权限配置重名时保留已有路由，后续页面仍可通过路径访问。
      const name = entry.name && !router.hasRoute(entry.name) ? entry.name : undefined
      removers.push(router.addRoute({ name, path: entry.path, component: entry.component, meta }))
    }
    entry.children.forEach(add)
  }
  try {
    entries.forEach(add)
  } catch (error) {
    for (const remove of removers) remove()
    removers = []
    throw error
  }
}
