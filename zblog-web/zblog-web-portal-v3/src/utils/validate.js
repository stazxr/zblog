/**
 * 是否为合法 JSON 字符串
 *
 * @param {string} str 待校验字符串
 * @returns {boolean} 是否为合法 JSON
 */
export function isJson(str) {
  if (typeof str !== 'string' || !str.trim()) {
    return false
  }

  try {
    JSON.parse(str)
    return true
  } catch (e) {
    return false
  }
}

/**
 * 是否为移动端设备
 *
 * @returns {boolean} 是否为移动端
 */
export function isMobile() {
  const userAgent = navigator.userAgent.toLowerCase()
  return /mobile|android|iphone|ipad|phone|ipod/i.test(userAgent) ||
    (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1)
}
