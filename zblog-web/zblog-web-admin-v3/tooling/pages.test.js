import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync, mkdtempSync, writeFileSync, unlinkSync, rmdirSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { createServer } from 'vite'
import { createRouter, createMemoryHistory } from 'vue-router'
import adminPages, { scanPages } from './pages.js'

test('权限表、注册表与动态路由保持一致', async () => {
  const sql = readFileSync('../../zblog-services/zblog-database/data/v5.0.0/permission.sql', 'utf8')
  const nodes = []
  for (const match of sql.matchAll(/^INSERT INTO permission \((.+?)\) VALUES \((.*)\);/gm)) {
    const values = match[2].split(/, */).map((v) => v.replaceAll("'", ''))
    const fields = match[1].split(/, */)
    assert.equal(fields.length, values.length)
    const row = Object.fromEntries(fields.map((key, i) => [key, values[i]]))
    if (row.PERM_TYPE === '2')
      nodes.push({ name: row.COMPONENT_NAME, path: row.ROUTER_PATH, hidden: row.HIDDEN === '1' })
  }
  assert.deepEqual(nodes.map((n) => n.name).sort(), Object.keys(scanPages('src/views')).sort())
  const server = await createServer({
    configFile: false,
    plugins: [adminPages()],
    server: { middlewareMode: true, hmr: false, watch: null },
    optimizeDeps: { noDiscovery: true }
  })
  try {
    const { buildMenu, registerMenu } = await server.ssrLoadModule('/src/router/menu.js')
    const router = createRouter({ history: createMemoryHistory(), routes: [] })
    const entries = buildMenu([{ path: 'dir-1', children: nodes }])
    registerMenu(router, entries)
    for (const node of nodes) {
      assert.equal(router.resolve(node.path.replace(':themeId', '1')).name, node.name)
      assert.equal(entries[0].children.find((n) => n.name === node.name).hidden, node.hidden)
    }
    assert.equal(router.resolve('/version').name, 'Version')
    const session = nodes.find((n) => n.name === 'Session')
    registerMenu(router, buildMenu([{ path: 'dir-2', children: [session] }]))
    assert.equal(router.resolve('/maintain/session').name, 'Session')
    assert.equal(router.hasRoute('User'), false)
    assert.equal(buildMenu([{ path: 'https://example.org' }])[0].href, 'https://example.org/')
    assert.equal(buildMenu([{ path: '/bad', name: 'Missing' }])[0].component.render().props.role, 'alert')
  } finally {
    await server.close()
  }
})
test('拒绝重复注册和未声明名称的页面', () => {
  const root = mkdtempSync(join(tmpdir(), 'admin-pages-'))
  const a = join(root, 'index.vue'),
    b = join(root, 'detail.vue')
  try {
    writeFileSync(a, '<script setup>const value=1</script>')
    assert.throws(() => scanPages(root), /缺少/)
    const source = "<script setup>defineOptions({name:'Demo'})</script>"
    writeFileSync(a, source)
    writeFileSync(b, '<!-- @page -->' + source)
    assert.throws(() => scanPages(root), /重名/)
  } finally {
    unlinkSync(a)
    unlinkSync(b)
    rmdirSync(root)
  }
})
