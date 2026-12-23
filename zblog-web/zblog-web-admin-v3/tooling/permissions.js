import { parse } from 'vue/compiler-sfc'

// 在 Vue 处理 v-if 之前转换，支持 template 分组和组件，未授权时不创建子树。
export default function permissions() {
  return {
    name: 'muses-permission',
    enforce: 'pre',
    transform(source, id) {
      if (!id.endsWith('.vue') || !source.includes('v-perm')) return
      const edits = []
      function visit(node) {
        const directives = node.props?.filter((prop) => prop.type === 7) || []
        const perm = directives.find((prop) => prop.name === 'perm')
        if (perm) {
          const condition = directives.find((prop) => ['if', 'else-if', 'else'].includes(prop.name))
          if (!perm.exp || perm.arg || perm.modifiers.some((m) => m.content !== 'any') || condition?.name === 'else') {
            throw new Error('无效的 v-perm 用法 ' + id + ' 行 ' + perm.loc.start.line)
          }
          const check = '$perm(' + perm.exp.content + (perm.modifiers.length ? ', true)' : ')')
          const expression = condition ? '(' + condition.exp.content + ') && ' + check : check
          const attr =
            'v-' +
            (condition?.name || 'if') +
            '="' +
            expression.replaceAll('&', '&amp;').replaceAll('"', '&quot;') +
            '"'
          edits.push([perm.loc, attr])
          if (condition) edits.push([condition.loc, ''])
        }
        node.children?.forEach(visit)
      }
      parse(source, { filename: id }).descriptor.template?.ast?.children.forEach(visit)
      if (!edits.length) return
      for (const [loc, text] of edits.sort(([a], [b]) => b.start.offset - a.start.offset)) {
        source = source.slice(0, loc.start.offset) + text + source.slice(loc.end.offset)
      }
      return source
    }
  }
}
