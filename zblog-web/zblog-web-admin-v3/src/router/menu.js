const pages = import.meta.glob('../views/**/*.vue')
const names = {
  'admin/content/article/index': 'MyArticle',
  'admin/content/article/template/addOrEditArticle': 'AddOrEditArticle',
  'admin/audit/article/index': 'Article'
}

export function buildMenu(nodes, parent = '', ancestors = []) {
  return nodes.flatMap(node => {
    if (!node.path || /^(?:[a-z]+:|\/\/)/i.test(node.path)) return []
    const path = (node.path.startsWith('/') ? node.path : parent + '/' + node.path).replace(/\/{2,}/g, '/')
    const title = node.meta?.title || node.name || path
    const trail = [...ancestors, title]
    const component = pages['../views/' + node.component + '.vue']
    const children = buildMenu(node.children || [], path, trail)
    const hidden = [node.show, node.meta?.show].some(value => [false, 0, '0', 'false'].includes(value)) ||
      [node.hidden, node.meta?.hidden].some(value => [true, 1, '1', 'true'].includes(value))
    return [{ path, title, trail, name:names[node.component], icon:node.meta?.icon || node.icon, component, hidden, children }]
  })
}
export function registerMenu(router, entries) {
  for (const entry of entries) {
    if (entry.component) router.addRoute({ name:entry.name, path: entry.path, component: entry.component, meta: { trail: entry.trail } })
    registerMenu(router, entry.children)
  }
}
