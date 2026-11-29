/**
 * 获取页面随机封面配置
 *
 * 优先使用页面专属配置，没有时使用 default 兜底。
 *
 * @param {Object} pages 页面配置
 * @param {String} pageLabel 页面标识
 * @param {String} defaultCover 默认封面
 * @returns {Object|null} 页面配置对象
 */
export function getPageRandomCover(pages, pageLabel, defaultCover = '') {
  if (!pages || typeof pages !== 'object') {
    return buildPageConfig(null, pageLabel, defaultCover)
  }

  // 优先获取页面专属配置
  let pageList = pages[pageLabel]

  // 页面没有专属配置时，使用 default 兜底
  if (!Array.isArray(pageList) || pageList.length === 0) {
    pageList = pages.default
  }

  // 过滤无效配置
  const validPages = Array.isArray(pageList) ? pageList.filter(item => { return item && typeof item === 'object' }) : []

  // 没有可用配置时，返回默认配置
  if (validPages.length === 0) {
    return buildPageConfig(null, pageLabel, defaultCover)
  }

  // 优先从有封面图片的配置中随机选择
  const pagesWithCover = validPages.filter(item => {
    return typeof item.pageCover === 'string' && item.pageCover.trim()
  })

  const candidates = pagesWithCover.length > 0 ? pagesWithCover : validPages
  const index = Math.floor(Math.random() * candidates.length)
  const selectedPage = candidates[index]
  return buildPageConfig(selectedPage, pageLabel, defaultCover)
}

/**
 * 构建页面配置
 *
 * @param {Object|null} page 页面配置
 * @param {String} pageLabel 页面标识
 * @param {String} defaultCover 默认封面
 * @returns {Object} 页面配置
 */
function buildPageConfig(page, pageLabel, defaultCover) {
  return {
    ...(page || {}),
    pageLabel: page?.pageLabel || pageLabel,
    pageCover: String(page?.pageCover || defaultCover || '').trim()
  }
}
