const centres = [
  { title: '日志中心', views: ['monitor/interfaceLog', 'monitor/operationLog', 'monitor/loginLog'] },
  { title: '内容分析', views: ['analytics/hotArticle', 'analytics/hotCategory'] }
]

function belongs(entry, centre) {
  return !entry.hidden && entry.component && centre.views.some((view) => entry.viewKey === 'admin/' + view + '/index')
}

export function findCentre(entries, path) {
  for (const centre of centres) {
    const pages = visiblePages(entries).filter((entry) => belongs(entry, centre))
    if (pages.some((entry) => entry.path === path)) return { title: centre.title, pages }
  }
}

function visiblePages(entries) {
  return entries
    .filter((entry) => !entry.hidden)
    .flatMap((entry) => (entry.component ? [entry, ...visiblePages(entry.children)] : visiblePages(entry.children)))
}

export function centreNavigation(entries, path) {
  const pages = visiblePages(entries)
  const groups = centres.map((centre) => ({
    ...centre,
    entries: pages.filter((entry) => belongs(entry, centre))
  }))
  const rendered = new Set()
  function project(nodes) {
    return nodes.flatMap((entry) => {
      const group = groups.find((item) => item.entries.includes(entry))
      if (!group) {
        const children = project(entry.children)
        return [
          { ...entry, children, hidden: entry.hidden || (!entry.href && !entry.component && !children.some((child) => !child.hidden)) }
        ]
      }
      if (rendered.has(group)) return []
      rendered.add(group)
      const target = group.entries.find((page) => page.path === path) || group.entries[0]
      return [{ ...target, title: group.title }]
    })
  }
  return project(entries)
}
