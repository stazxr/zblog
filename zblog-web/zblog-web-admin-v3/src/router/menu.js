import pages from 'virtual:admin-pages'
import { h } from 'vue'

export function buildMenu(nodes, perms, ancestors = [], paths = new Set()) {
  if (!Array.isArray(nodes)) return []
  return nodes.flatMap((node) => {
    if (!node || typeof node.path !== 'string') return []
    if ([node.enabled, node.meta?.enabled].some((value) => [false, 0, '0', 'false'].includes(value))) return []
    const invisible =
      [node.show, node.meta?.show].some((value) => [false, 0, '0', 'false'].includes(value)) ||
      [node.hidden, node.meta?.hidden].some((value) => [true, 1, '1', 'true'].includes(value))
    if (/^https?:\/\//i.test(node.path)) {
      const link = node
      if (invisible || !link || link.hidden || link.show === false || link.enabled === false) return []
      try {
        const url = new URL(node.path)
        if (url.username || url.password) return []
        return [
          {
            path: url.href,
            href: url.href,
            title: link.meta?.title || node.name || url.hostname,
            icon: link.meta?.icon || node.icon,
            children: [],
            hidden: false
          }
        ]
      } catch {
        return []
      }
    }
    if (!node.path.trim() || /^(?:[a-z]+:|\/\/)|[?#\\()*]|(?:^|\/)\.{1,2}(?:\/|$)/i.test(node.path)) return []
    // 页面直接使用权限配置的路由，目录使用独立标识以免与页面路径冲突
    const path = node.name ? node.path : '/@group/' + node.path
    if (
      node.name &&
      (!path.startsWith('/') || ['/', '/login', '/forceUpdatePass', '/dashboard', '/403', '/404'].includes(path))
    )
      return []
    const title = node.meta?.title || node.name || path
    const trail = [...ancestors, title]
    const component = !node.name
      ? undefined
      : Object.hasOwn(pages, node.name)
        ? pages[node.name]
        : { render: () => h('p', { role: 'alert' }, '未注册页面组件，请检查权限配置 ' + node.name) }
    if (component && paths.has(path)) return []
    if (component) paths.add(path)
    const children = buildMenu(node.children || [], perms, trail, paths)
    const emptyGroup = !component && !children.some((child) => !child.hidden)
    const hidden = emptyGroup || invisible
    return [
      {
        path,
        title,
        trail,
        viewKey: node.name,
        cache: [true, 1, '1', 'true'].includes(node.meta?.cache),
        name: node.name,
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
    if (entry.component && !router.getRoutes().some((route) => route.path === entry.path)) {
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
