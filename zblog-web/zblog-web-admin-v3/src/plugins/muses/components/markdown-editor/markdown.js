import Cropper from 'cropperjs'
import 'cropperjs/dist/cropper.css'
import katex from 'katex'
import 'katex/dist/katex.min.css'
import hljs from 'highlight.js/lib/common'
import 'highlight.js/styles/github.css'
import screenfull from 'screenfull'
import mermaid from './mermaid'
import { config } from 'md-editor-v3'
import MarkdownIt from 'markdown-it'
import DOMPurify from 'dompurify'
import { createIndentPlugin } from './markdown-container'
import 'md-editor-v3/lib/style.css'
import './media.css'
import { previewUrl } from '@/utils/previewUrl'
export { previewUrl }

export function previewHtml(html) {
  const clean = sanitize(html)
  if (!clean.includes('/file/')) return clean
  const template = document.createElement('template')
  template.innerHTML = clean
  for (const node of template.content.querySelectorAll('img[src],video[src],source[src]')) {
    const src = node.getAttribute('src')
    node.setAttribute('src', previewUrl(src))
  }
  return template.innerHTML
}

// 只解析工具栏支持的内联标签。禁用 HTML 块，避免视频吞掉紧随其后的 Markdown。
function configureArticle(md) {
  md.set({ html: true })
  md.disable('html_block')
  md.renderer.rules.html_inline = (tokens, index) => {
    const tag = tokens[index].content
    return /^<\/?(?:u|sup|sub|br|video|source)(?=[\s/>])/i.test(tag) ? tag : md.utils.escapeHtml(tag)
  }
  createIndentPlugin(md)
  return md
}

const fallback = configureArticle(new MarkdownIt({ linkify: true }))
let parser = fallback
config({
  editorExtensions: {
    cropper: { instance: Cropper },
    mermaid: { instance: mermaid, enableZoom: true },
    katex: { instance: katex },
    highlight: { instance: hljs },
    screenfull: { instance: screenfull }
  },
  markdownItConfig(md) {
    parser = configureArticle(md)
  }
})
export function sanitize(html) {
  if (html.includes('md-editor-mermaid') && html.includes('data-processed')) {
    html = restoreDiagramSource(html)
  }
  return DOMPurify.sanitize(html, { USE_PROFILES: { html: true }, FORBID_TAGS: ['style', 'form'] })
}

// 缓存 SVG 及带箭头的 data-content 会被过滤，先在惰性模板中还原源码，再统一清理。
function restoreDiagramSource(html) {
  const template = document.createElement('template')
  template.innerHTML = html
  for (const cached of template.content.querySelectorAll('p.md-editor-mermaid[data-content]')) {
    const block = document.createElement('div')
    block.className = 'md-editor-mermaid'
    for (const key of ['mermaidTheme', 'mermaidBlock', 'mermaidRevision', 'line', 'closed']) {
      if (cached.dataset[key] != null) block.dataset[key] = cached.dataset[key]
    }
    block.textContent = cached.dataset.content
    cached.replaceWith(block)
  }
  return template.innerHTML
}

export function renderArticle(source) {
  const html = sanitize(parser.render(source || ''))
  if (!html.includes('md-editor-mermaid')) return html
  // 持久化源码，不保存运行期图形 ID 和编辑器状态。
  const template = document.createElement('template')
  template.innerHTML = html
  for (const block of template.content.querySelectorAll('.md-editor-mermaid')) {
    const pre = document.createElement('pre')
    const code = document.createElement('code')
    code.className = 'language-mermaid'
    code.textContent = block.textContent
    pre.append(code)
    block.replaceWith(pre)
  }
  return template.innerHTML
}
