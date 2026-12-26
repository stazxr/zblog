import assert from 'node:assert/strict'
import test from 'node:test'
import { placePopup } from './placement.mjs'

const screens = [[320, 568], [390, 844], [844, 390], [375, 320], [768, 1024], [1536, 864]]
for (const [w, h] of screens) {
  test('菜单避让小隅，对话框拖动不越界 ' + w + '×' + h, () => {
    for (const x of [12, w / 2 - 36, w - 84]) {
      for (const y of [8, h / 2 - 36, h - 80]) {
        const menu = placePopup(w, h, x, y, true)
        assert.ok(menu.x >= x + 84 || menu.x + menu.width <= x - 12 ||
          menu.y >= y + 84 || menu.y + menu.height <= y - 12)
        for (const box of [menu, placePopup(w, h, x, y, false),
          placePopup(w, h, x, y, false, { x: -500, y: -500 }),
          placePopup(w, h, x, y, false, { x: 3000, y: 3000 })]) {
          assert.ok(box.x >= 12 && box.y >= 12)
          assert.ok(box.width > 0 && box.height > 0)
          assert.ok(box.x + box.width <= w - 12 && box.y + box.height <= h - 12)
        }
      }
    }
  })
}
