const pages = import.meta.glob('../views/**/*.vue')

export function buildMenu(nodes, parent = '', ancestors = []) {
  return nodes.flatMap(node => {
    if (!node.path || /^(?:[a-z]+:|\/\/)/i.test(node.path)) return []
    const path = (node.path.startsWith('/') ? node.path : parent + '/' + node.path).replace(/\/{2,}/g, '/')
    const title = node.meta?.title || node.name || path
    const trail = [...ancestors, title]
    const component = pages['../views/' + node.component + '.vue']
    const children = buildMenu(node.children || [], path, trail)
    return [{ path, title, trail, icon: node.meta?.icon || node.icon, component, hidden: node.hidden, children }]
  })
}
export function registerMenu(router, entries) {
  for (const entry of entries) {
    if (entry.component) router.addRoute({ path: entry.path, component: entry.component, meta: { trail: entry.trail } })
    registerMenu(router, entry.children)
  }
}
