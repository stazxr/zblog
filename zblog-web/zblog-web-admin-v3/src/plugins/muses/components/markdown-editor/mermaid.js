import scriptUrl from 'mermaid/dist/mermaid.min.js?url'

let loading
let options

// 多个预览共用一次脚本加载，加载失败时允许下一次绘图重试。
function loadMermaid() {
  if (loading) return loading
  loading = new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = scriptUrl
    script.onload = () => resolve(window.mermaid)
    script.onerror = () => {
      script.remove()
      loading = null
      reject(new Error('流程图组件加载失败，请重试'))
    }
    document.head.append(script)
  })
  return loading
}

export default {
  initialize(config) {
    options = { ...config, startOnLoad: false, securityLevel: 'strict' }
  },
  async render(id, source, container) {
    const config = options
    const mermaid = await loadMermaid()
    mermaid.initialize(config)
    return mermaid.render(id, source, container)
  }
}
