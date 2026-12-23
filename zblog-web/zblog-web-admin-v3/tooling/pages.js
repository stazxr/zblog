import { readFileSync, readdirSync } from 'node:fs'
import { join, relative } from 'node:path'
import { parse, compileScript } from 'vue/compiler-sfc'

const id = 'virtual:admin-pages'

// index.vue 为默认入口，其他独立路由使用 @page 标记。
export function scanPages(root) {
  const paths = Object.create(null)
  function visit(dir) {
    for (const entry of readdirSync(dir, { withFileTypes: true })) {
      const file = join(dir, entry.name)
      if (entry.isDirectory()) {
        if (!['components', 'dashboard'].includes(entry.name)) visit(file)
        continue
      }
      if (!entry.name.endsWith('.vue')) continue
      const source = readFileSync(file, 'utf8')
      if (entry.name !== 'index.vue' && !source.includes('<!-- @page -->')) continue
      const { descriptor } = parse(source, { filename: file })
      const script = compileScript(descriptor, { id: file })
      const statements = [...(script.scriptAst || []), ...(script.scriptSetupAst || [])]
      const options = statements.map((node) => {
        if (node.type === 'ExportDefaultDeclaration') return node.declaration
        if (node.expression?.callee?.name === 'defineOptions') return node.expression.arguments[0]
      })
      const name = options.flatMap((o) => o?.properties || []).find((p) => p.key?.name === 'name')?.value?.value
      if (!name || !/^[A-Z]\w*$/.test(name)) throw Error('页面缺少有效组件名 ' + file)
      if (paths[name]) throw Error('页面重名 ' + name + ' ' + paths[name] + ' ' + file)
      paths[name] = relative(root, file).replaceAll('\\', '/')
    }
  }
  visit(root)
  return paths
}

export default function adminPages() {
  let root
  let previous
  return {
    name: 'admin-pages',
    configResolved(config) {
      root = join(config.root, 'src/views/admin')
    },
    resolveId(name) {
      if (name === id) return '\0' + id
    },
    load(name) {
      if (name !== '\0' + id) return
      const pages = scanPages(root)
      previous = JSON.stringify(pages)
      const imports = Object.entries(pages).map(
        ([key, path]) => key + ':()=>import(' + JSON.stringify('/src/views/admin/' + path) + ')'
      )
      return 'export const paths=' + previous + ';export default {' + imports.join(',') + '}'
    },
    configureServer(server) {
      server.watcher.on('all', (event, file) => {
        if (!file.endsWith('.vue') || relative(root, file).startsWith('..')) return
        const mod = server.moduleGraph.getModuleById('\0' + id)
        if (!mod) return
        try {
          if (JSON.stringify(scanPages(root)) === previous) return
        } catch (error) {
          server.config.logger.error(error.message)
        }
        server.moduleGraph.invalidateModule(mod)
        server.ws.send({ type: 'full-reload' })
      })
    }
  }
}
