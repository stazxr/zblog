// 只对已授权的侧栏叶子分组，保留原始路由、权限和组件缓存标识。
const sections = [
  { key: 'records', title: '日志查询', names: ['LoginLog', 'OperationLog', 'InterfaceLog', 'LogAudit'] },
  { key: 'diagnostics', title: '异常与性能', names: ['LogErrors', 'LogSlow', 'LogTrace', 'LogSql'] }
]

export function groupLogEntries(root) {
  const entries = root.children.filter((entry) => !entry.hidden)
  if (!sections.some(({ names }) => entries.filter((entry) => names.includes(entry.viewKey)).length > 1)) return root
  const result = []
  for (const entry of entries) {
    const section = sections.find((group) => group.names.includes(entry.viewKey))
    if (!section || entry.children.length) {
      result.push(entry)
      continue
    }
    const children = entries.filter((item) => !item.children.length && section.names.includes(item.viewKey))
    if (children.length === 1) {
      result.push(entry)
    } else if (children[0] === entry) {
      result.push({ title: section.title, path: '/@group/logs/' + section.key, children })
    }
  }
  return { ...root, children: result }
}
