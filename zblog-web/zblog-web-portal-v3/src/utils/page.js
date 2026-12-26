/** 页面规则与封面分开解析，避免没有上传图片时丢失 NONE 或自定义高度。 */
export function resolveBanner(pages, label, cover, config) {
  const rows = Array.isArray(pages[label]) ? pages[label] : []
  const defaults = Array.isArray(pages.default) ? pages.default : []
  const rule = rows[0] || defaults[0] || {}
  const mode = rule.displayMode || 'BANNER'
  const recommended = { home: 480, article: 360, articles: 300, about: 300 }
  const height = Number(rule.bannerHeight) || (mode === 'MINI' ? 180 : recommended[label] || 260)

  // 同一页面随机选首图，其余图片作为加载失败时的备选。
  function covers(list) {
    const urls = list.map(item => item.pageCover).filter(Boolean)
    if (urls.length < 2) return urls
    const start = Math.floor(Math.random() * urls.length)
    return urls.slice(start).concat(urls.slice(0, start))
  }

  const candidates = [
    cover, ...covers(rows), ...covers(defaults),
    label === 'article' && config.defaultArticleCover, config.websiteCover
  ].filter(url => typeof url === 'string' && url.trim()).map(url => url.trim())
  return {
    mode,
    height: Math.min(900, Math.max(120, height)),
    opacity: Math.max(0, Math.min(100, rule.maskOpacity ?? 35)) / 100,
    images: [...new Set(candidates)]
  }
}
