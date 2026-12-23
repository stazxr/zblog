// 同一次查询的翻页和排序共享快照，新的查询条件对象触发重新加载。
export function localPage(fetchRows, filterRows) {
  let previous
  let snapshot
  return async ({ page, pageSize }, criteria) => {
    if (previous !== criteria || !snapshot) {
      previous = criteria
      snapshot = fetchRows(criteria)
    }
    const current = snapshot
    try {
      const rows = filterRows((await current) || [], criteria)
      return {
        records: rows.slice((page - 1) * pageSize, page * pageSize),
        total: rows.length
      }
    } catch (error) {
      if (current === snapshot) {
        snapshot = null
      }
      throw error
    }
  }
}
