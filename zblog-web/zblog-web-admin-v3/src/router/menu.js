const pages = import.meta.glob('../views/**/*.vue')
const names = {
  'admin/analytics/hotArticle/index': 'HotArticle',
  'admin/content/article/index': 'MyArticle',
  'admin/content/article/template/addOrEditArticle': 'AddOrEditArticle',
  'admin/audit/article/index': 'Article'
}

export function buildMenu(nodes, perms, parent = '', ancestors = []) {
  return nodes.flatMap((node) => {
    if ([node.enabled, node.meta?.enabled].some((value) => [false, 0, '0', 'false'].includes(value))) return []
    if (!node.path || /^(?:[a-z]+:|\/\/)/i.test(node.path)) return []
    const path = (node.path.startsWith('/') ? node.path : parent + '/' + node.path).replace(/\/{2,}/g, '/')
    // 后端为独立一级页面生成 Layout/index，保留真实路由与缓存配置。
    const only = node.children?.length === 1 ? node.children[0] : null
    if (!parent && node.component === 'Layout' && !node.meta && only?.path === 'index') {
      const direct = buildMenu([only], perms, path, ancestors)
      if (node.hidden || node.show === false)
        direct.forEach((entry) => {
          entry.hidden = true
        })
      return direct
    }
    const title = node.meta?.title || node.name || path
    const trail = [...ancestors, title]
    const component = pages['../views/' + node.component + '.vue']
    const children = buildMenu(node.children || [], perms, path, trail)
    const emptyGroup = !component && !children.some((child) => !child.hidden)
    const hidden =
      emptyGroup ||
      [node.show, node.meta?.show].some((value) => [false, 0, '0', 'false'].includes(value)) ||
      [node.hidden, node.meta?.hidden].some((value) => [true, 1, '1', 'true'].includes(value))
    return [
      {
        path,
        title,
        trail,
        viewKey: node.component,
        cache: [true, 1, '1', 'true'].includes(node.meta?.cache),
        name: names[node.component],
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
      removers.push(router.addRoute({ name: entry.name, path: entry.path, component: entry.component, meta }))
    }
    entry.children.forEach(add)
  }
  entries.forEach(add)
}
