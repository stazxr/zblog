// 小隅占 72px，四周预留 12px，面板与小隅之间另留 12px。
const clamp = (value, max) => Math.max(12, Math.min(value, max - 12))

/** 优先放在小隅左右，窄屏改用上下空间，剩余高度不足时由菜单内部滚动。 */
export function placePopup(width, height, x, y, isMenu, manual) {
  let w = Math.min(isMenu ? 240 : 380, width - 24)
  let h = Math.min(isMenu ? 360 : 560, height - 24)
  const right = width - x - 96
  const left = x - 24
  const above = y - 24
  const below = height - y - 96
  let px = x + 36 - w / 2
  let py = y + 36 - h / 2
  if (!isMenu && manual) {
    px = manual.x
    py = manual.y
  } else if (Math.max(left, right) >= w) {
    px = right >= left ? x + 84 : x - w - 12
  } else if (isMenu && Math.max(above, below) < 160 && Math.max(left, right) >= 160) {
    w = Math.max(left, right)
    px = right >= left ? x + 84 : x - w - 12
  } else if (isMenu || Math.max(above, below) >= h) {
    h = Math.max(1, Math.min(h, Math.max(above, below)))
    py = below >= above ? y + 84 : y - h - 12
  } else {
    // 窄屏对话框使用底部可用空间，保留标题栏和输入区。
    py = height - h - 12
  }
  return { x: clamp(px, width - w), y: clamp(py, height - h), width: w, height: h }
}
