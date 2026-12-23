import test from 'node:test'
import assert from 'node:assert/strict'
import { compile, createSSRApp } from 'vue'
import { renderToString } from 'vue/server-renderer'
import permissions from './permissions.js'

test('权限分组、任一权限及附加条件', async () => {
  const source = `<template><div><template v-perm="['A','B']"><b>both</b><i>group</i></template><span v-if="active" v-perm.any="['A','B']">one</span></div></template>`
  const result = permissions().transform(source, 'demo.vue')
  const render = compile(result.slice(10, -11))
  for (const [codes, active] of [[[], true], [['B'], true], [['A','B'], false], [['A','B'], true]]) {
    const app = createSSRApp({ render, data: () => ({ active }) })
    app.config.globalProperties.$perm = (list, any) => list[any ? 'some' : 'every'](code => codes.includes(code))
    const html = await renderToString(app)
    assert.equal(html.includes('both'), codes.length === 2)
    assert.equal(html.includes('group'), codes.length === 2)
    assert.equal(html.includes('one'), active && codes.length > 0)
  }
})
