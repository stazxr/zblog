/**
 * 浏览器本地存储工具
 */
class StorageUtil {
  /**
   * 设置缓存
   * @param {string} key 缓存 Key
   * @param {*} value 缓存值
   */
  set(key, value) {
    try {
      const data = JSON.stringify(value)
      localStorage.setItem(key, data)
      return true
    } catch (error) {
      console.error('[Storage] 设置缓存失败：', key, error)
      return false
    }
  }

  /**
   * 获取缓存
   * @param {string} key 缓存 Key
   * @param {*} defaultValue 默认值
   */
  get(key, defaultValue = null) {
    try {
      const data = localStorage.getItem(key)

      if (data === null) {
        return defaultValue
      }

      return JSON.parse(data)
    } catch (error) {
      console.error('[Storage] 获取缓存失败：', key, error)
      return defaultValue
    }
  }

  /**
   * 删除指定缓存
   * @param {string} key 缓存 Key
   */
  remove(key) {
    try {
      localStorage.removeItem(key)
      return true
    } catch (error) {
      console.error('[Storage] 删除缓存失败：', key, error)
      return false
    }
  }

  /**
   * 清空全部缓存
   */
  clear() {
    try {
      localStorage.clear()
      return true
    } catch (error) {
      console.error('[Storage] 清空缓存失败：', error)
      return false
    }
  }

  /**
   * 判断缓存是否存在
   * @param {string} key 缓存 Key
   */
  has(key) {
    try {
      return localStorage.getItem(key) !== null
    } catch (error) {
      console.error('[Storage] 判断缓存失败：', key, error)
      return false
    }
  }
}

export default new StorageUtil()
