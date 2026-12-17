export function state(item, now) {
  if (!item.enabled) return '已停用'
  if (item.end && item.end <= now) return '已过期'
  if (item.start && item.start > now) return '待生效'
  return '生效中'
}

export function selectFeatured(position, articles, now) {
  const byId = new Map(articles.map((row) => [row.id, row]))
  const result = new Map()
  for (const item of position.items) {
    const article = byId.get(item.articleId)
    if (!article) continue
    byId.delete(item.articleId)
    if (position.mode !== 'auto' && state(item, now) === '生效中') {
      result.set(article.id, {
        ...article,
        title: item.title || article.title,
        summary: item.summary || article.summary,
        cover: item.cover || article.coverImageList?.[0],
        reason: item.reason || '人工精选'
      })
    }
  }
  if (position.mode !== 'manual') {
    const pool = position.mode === 'auto' ? articles : byId.values()
    for (const article of pool) {
      if (result.size >= position.limit) break
      result.set(article.id, { ...article, cover: article.coverImageList?.[0], reason: '热度补位' })
    }
  }
  return [...result.values()].slice(0, position.limit)
}
