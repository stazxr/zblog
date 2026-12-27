/**
 * 应用网站配置
 *
 * @param {object} config 网站配置
 */
export function applyWebsiteConfig(config) {
  if (!config) {
    return
  }

  // 网站标题
  if (config.websiteTitle) {
    document.title = config.websiteTitle
  }

  // HTTPS 不安全请求自动升级
  if (config.httpsSwitch) {
    enableUpgradeInsecureRequests()
  }

  // SEO
  updateMeta('keywords', config.websiteKeywords)
  updateMeta('description', config.websiteDescription)

  // Favicon
  updateFavicon(config.websiteFavicon)
}

/**
 * 启用 HTTPS 不安全请求自动升级
 *
 * @description 添加 Content-Security-Policy 元标签
 */
function enableUpgradeInsecureRequests() {
  let meta = document.querySelector(
    'meta[http-equiv="Content-Security-Policy"]'
  )

  if (!meta) {
    meta = document.createElement('meta')
    meta.setAttribute('http-equiv', 'Content-Security-Policy')
    document.head.appendChild(meta)
  }

  const content = meta.getAttribute('content') || ''
  if (!content.includes('upgrade-insecure-requests')) {
    meta.setAttribute('content', content ? `${content}; upgrade-insecure-requests` : 'upgrade-insecure-requests')
  }
}

/**
 * 更新 SEO Meta 标签
 *
 * @param {string} name Meta 名称
 * @param {string} content Meta 内容
 */
export function updateMeta(name, content) {
  if (!content) {
    document.querySelector(`meta[name="${name}"]`)?.remove()
    return
  }

  let meta = document.querySelector(`meta[name="${name}"]`)

  if (!meta) {
    meta = document.createElement('meta')
    meta.name = name
    document.head.appendChild(meta)
  }

  meta.content = content
}

/**
 * 更新网站 Favicon
 *
 * @param {string} url 图标地址
 */
function updateFavicon(url) {
  if (!url) {
    return
  }

  let link = document.querySelector('link[rel="icon"]')

  if (!link) {
    link = document.createElement('link')
    link.rel = 'icon'
    document.head.appendChild(link)
  }

  link.href = url
}

/** 清理旧页面分享信息，只为公开内容生成可收录的规范链接。 */
export function shareMeta(path, visible, article) {
  updateMeta('robots', visible ? 'index,follow' : 'noindex,nofollow')
  document.head.querySelectorAll('meta[property^="og:"],link[rel="canonical"]').forEach(el => el.remove())
  if (!visible) return
  const canonical = document.createElement('link')
  canonical.rel = 'canonical'
  canonical.href = new URL(path, location.origin).href
  document.head.appendChild(canonical)
  const fields = {
    type: article ? 'article' : 'website',
    title: document.title,
    url: canonical.href,
    description: document.querySelector('meta[name="description"]')?.content,
    image: article?.coverImageList?.find(Boolean)
  }
  for (const [key, value] of Object.entries(fields)) {
    if (!value) continue
    const node = document.createElement('meta')
    node.setAttribute('property', 'og:' + key)
    node.content = value
    document.head.appendChild(node)
  }
}
