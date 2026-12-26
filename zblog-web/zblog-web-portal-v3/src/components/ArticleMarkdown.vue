<template>
  <div>
    <details v-if="rendered.toc.length" class="toc">
      <summary>文章目录 · {{ rendered.toc.length }} 节</summary>
      <button
        v-for="entry in rendered.toc"
        :key="entry.line"
        :style="{ paddingLeft: entry.depth * 10 + 'px' }"
        @click="locate(entry.line)"
      >{{ entry.title }}</button>
    </details>
    <p v-if="stale" role="status">文章已更新，原引用位置可能已变化，以下展示最新公开版本。</p>
    <dialog ref="preview" aria-label="图片预览" @click="preview.close()">
      <button aria-label="关闭预览">×</button>
      <img :src="image || undefined" alt="文章插图">
    </dialog>
    <article ref="body" class="prose" @click="previewImage" v-html="rendered.html" />
  </div>
</template>

<script setup>
import { computed, ref, watch, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import MarkdownIt from 'markdown-it'
import DOMPurify from 'dompurify'
import hljs from 'highlight.js/lib/core'
import java from 'highlight.js/lib/languages/java'
import javascript from 'highlight.js/lib/languages/javascript'
import sql from 'highlight.js/lib/languages/sql'
import json from 'highlight.js/lib/languages/json'
import bash from 'highlight.js/lib/languages/bash'
import xml from 'highlight.js/lib/languages/xml'
import python from 'highlight.js/lib/languages/python'
import 'highlight.js/styles/github-dark.css'

const props = defineProps({ source: { type: Object, required: true }})
const route = useRoute()
const body = ref()
const preview = ref()
const image = ref('')

function previewImage(event) {
  if (event.target.tagName !== 'IMG') return
  event.preventDefault()
  image.value = event.target.src
  preview.value.showModal()
}
const stale = computed(() => !!route.query.rev && route.query.rev !== String(props.source.version))
for (const [name, lang] of Object.entries({ java, javascript, sql, json, bash, xml, python })) {
  hljs.registerLanguage(name, lang)
}
const md = new MarkdownIt({
  html: false,
  highlight(code, lang) {
    if (!lang || code.length > 30000 || !hljs.getLanguage(lang)) return ''
    return hljs.highlight(code, { language: lang, ignoreIllegals: true }).value
  }
})
const rendered = computed(() => {
  const tokens = md.parse(props.source.contentMd || '', {})
  const toc = []
  for (const [index, token] of tokens.entries()) {
    if (!token.map || token.nesting < 0 || token.type === 'inline') continue
    const line = token.map[0] + 1
    token.attrSet('data-line', String(line))
    if (token.type === 'heading_open') {
      toc.push({ line, depth: Number(token.tag[1]) - 1, title: tokens[index + 1].content })
    }
  }
  const html = DOMPurify.sanitize(md.renderer.render(tokens, md.options, {}), {
    USE_PROFILES: { html: true }, FORBID_TAGS: ['style', 'form'], FORBID_ATTR: ['style']
  })
  return { toc, html }
})

function locate(line) {
  const el = body.value
  if (!el) return
  el.querySelector('.cited')?.classList.remove('cited')
  if (!Number.isSafeInteger(line) || line < 1) return
  let target
  for (const block of el.querySelectorAll('[data-line]')) {
    if (Number(block.dataset.line) > line) break
    target = block
  }
  if (!target) return
  if (target.tagName === 'CODE' && target.parentElement.tagName === 'PRE') target = target.parentElement
  target.classList.add('cited')
  target.scrollIntoView({ block: 'center' })
}
watch([rendered, () => route.query.line, stale], async(_, previous, cleanup) => {
  let cancelled = false
  cleanup(() => { cancelled = true })
  await nextTick()
  requestAnimationFrame(() => {
    if (!cancelled) locate(stale.value ? 0 : Number(route.query.line))
  })
}, { immediate: true })
</script>

<style scoped>
.toc { padding: 14px 18px; margin: 20px 0; border: 1px solid rgba(var(--v-theme-on-surface), .16); border-radius: 12px; }
.toc summary { cursor: pointer; font-weight: 600; }
.toc button { display: block; margin-top: 8px; text-align: left; overflow-wrap: anywhere; }
.toc button:hover, .prose :deep(a) { color: rgb(var(--v-theme-primary)); }
.prose { font-size: 16px; line-height: 1.9; overflow-wrap: anywhere; min-width: 0; }
.prose :deep(:is(h1,h2,h3,h4,h5,h6)) { margin: 1.55em 0 .6em; line-height: 1.45; }
.prose :deep(p) { margin: 1em 0; }
.prose :deep(:is(ol,ul)) { padding-left: 1.6em; }
.prose :deep(img) { max-width: 100%; height: auto; border-radius: 8px; }
.prose :deep(blockquote) { padding: .1em 1em; border-left: 3px solid rgb(var(--v-theme-primary)); background: rgba(var(--v-theme-primary),.06); }
.prose :deep(pre) { padding: 18px; border-radius: 12px; background: #0d1726; color: #e6edf3; overflow-x: auto; font-size: 14px; line-height: 1.65; }
.prose :deep(:not(pre) > code) { background: rgba(var(--v-theme-on-surface),.08); padding: 2px 5px; border-radius: 4px; }
.prose :deep(table) { display: block; max-width: 100%; overflow-x: auto; border-collapse: collapse; }
.prose :deep(:is(th,td)) { border: 1px solid rgba(var(--v-theme-on-surface),.16); padding: 6px 12px; }
.prose :deep(.cited) { outline: 2px solid rgb(var(--v-theme-primary)); outline-offset: 4px; border-radius: 4px; }
.prose :deep(img) { cursor: zoom-in; }
dialog { margin: auto; background: transparent; border: none; cursor: zoom-out; }
dialog::backdrop { background: #101723e0; }
dialog img { display: block; max-width: 94vw; max-height: 90dvh; object-fit: contain; }
dialog button { position: fixed; top: 12px; right: 20px; color: white; font-size: 32px; }
</style>
