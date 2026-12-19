import { MusesMessage } from '@/plugins/muses/message'
import { anyChanges } from './pageChanges'

const reloadKey = 'admin:chunk-retry'
const returnKey = 'admin:return-path'

function read(key) {
  try {
    return sessionStorage.getItem(key)
  } catch {
    return null
  }
}

function write(key, value) {
  try {
    if (value == null) sessionStorage.removeItem(key)
    else sessionStorage.setItem(key, value)
    return true
  } catch {
    return false
  }
}

// 同一标签页完成统一登录后再由管理端解析目标，避免把查询参数传给登录站点。
export function saveReturnPath(path) {
  write(returnKey, path ? JSON.stringify({ path, at: Date.now() }) : null)
}

export function takeReturnPath(router) {
  const raw = read(returnKey)
  write(returnKey, null)
  if (!raw) return
  try {
    const { path, at } = JSON.parse(raw)
    if (typeof path !== 'string' || !/^\/(?![/\\])/.test(path) || !Number.isFinite(at) || Date.now() - at > 1800000) return
    const target = router.resolve(path)
    if (target.meta.trail && !target.meta.status) return target.fullPath
  } catch {
    return
  }
}

export function finishNavigation(to, failure) {
  document.documentElement.classList.remove('admin-navigating')
  if (!failure && read(reloadKey) === to.fullPath) write(reloadKey, null)
}

export function navigationError(error, to) {
  finishNavigation(to, true)
  const text = String(error?.message || error)
  console.error('管理端页面加载失败', error)
  if (navigator.onLine === false || /network error|networkerror/i.test(text)) {
    return MusesMessage.error('网络异常，请检查连接后重试')
  }
  if (/timeout|timed out|超时/i.test(text)) return MusesMessage.error('页面加载超时，请稍后重试')
  if (/loading (css )?chunk|dynamically imported module|importing a module script|module script failed|preload css|chunkloaderror/i.test(text)) {
    if (anyChanges()) return MusesMessage.warning('页面资源已更新，请保存未提交的修改后刷新')
    if (to && read(reloadKey) !== to.fullPath && write(reloadKey, to.fullPath)) {
      const target = new URL(to.href, location.origin)
      if (target.origin === location.origin) {
        location.replace(target.href)
        return
      }
    }
    return MusesMessage.error('页面资源加载失败，请刷新或清除缓存后重试')
  }
  MusesMessage.error('页面加载失败，请稍后重试')
}
