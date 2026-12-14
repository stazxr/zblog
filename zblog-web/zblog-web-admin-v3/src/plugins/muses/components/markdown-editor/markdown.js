import { config } from 'md-editor-v3'
import MarkdownIt from 'markdown-it'
import DOMPurify from 'dompurify'
import { createIndentPlugin } from './markdown-container'
import 'md-editor-v3/lib/style.css'

const fallback = new MarkdownIt({ html:true, linkify:true }).use(createIndentPlugin)
let parser = fallback
config({
  markdownItConfig(md) {
    createIndentPlugin(md)
    parser = md
  }
})
export function sanitize(html) {
  return DOMPurify.sanitize(html, { USE_PROFILES:{ html:true }, FORBID_TAGS:['style','form'] })
}
export function renderArticle(source) {
  return sanitize(parser.render(source || ''))
}
