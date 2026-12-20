// 仅转换本地存储的预览地址，不持久化后台接口地址。
export function previewUrl(source) {
  if (!source) return source
  try {
    const url = new URL(source, window.location.origin)
    const local = ['localhost', '127.0.0.1', '[::1]', window.location.hostname].includes(url.hostname)
    if (!local || !url.pathname.startsWith('/file/') || !/\.(jpe?g|gif|png|webp|mp4|webm)$/i.test(url.pathname)) return source
    return '/api/center/media?path=' + encodeURIComponent(decodeURIComponent(url.pathname.slice(6)))
  } catch {
    return source
  }
}
