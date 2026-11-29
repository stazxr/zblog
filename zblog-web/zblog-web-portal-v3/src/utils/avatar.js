/**
 * 默认头像
 */
import defaultAvatar from '@/assets/avatar/default.png'

/**
 * 加载本地头像资源
 *
 * eager: true 表示构建时加载资源映射
 * query: '?url' 表示获取资源 URL
 */
const avatarModules = import.meta.glob('../assets/avatar/**/*.{png,jpg,jpeg}', {
  eager: true,
  query: '?url',
  import: 'default'
})

/**
 * 获取访客头像
 *
 * @param {string} path 头像路径
 * @returns {string} 头像资源地址
 */
export function getAvatar(path) {
  if (!path) {
    return defaultAvatar
  }

  // 外部头像地址
  if (/^https?:\/\//i.test(path)) {
    return path
  }

  try {
    // 兼容原有头像路径，例如 /avatar/default.png
    const relativePath = path.replace(/^\/avatar\//, '').replace(/^\/+/, '')
    const avatarPath = `../assets/avatar/${relativePath}`

    const avatarUrl = avatarModules[avatarPath]
    if (avatarUrl) {
      return avatarUrl
    }

    console.warn('avatar not found:', path)
  } catch (e) {
    console.warn('avatar load failed:', path, e)
  }

  return defaultAvatar
}
