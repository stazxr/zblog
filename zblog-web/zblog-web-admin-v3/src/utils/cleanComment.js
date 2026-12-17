import DOMPurify from 'dompurify'

export function cleanComment(html) {
  return DOMPurify.sanitize(html, {
    ALLOWED_TAGS: ['p', 'br', 'span', 'img', 'strong', 'em', 'code', 'pre', 'blockquote', 'a'],
    ALLOWED_ATTR: ['src', 'alt', 'title', 'href', 'class']
  })
}
