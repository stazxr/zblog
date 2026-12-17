export function dailyVisits(log, days, now) {
  const earliest = log.dates.at(-1)
  return Array.from({ length: days }, (_, i) => {
    const date = new Date(now)
    date.setDate(date.getDate() - days + i + 1)
    const key = [
      date.getFullYear(),
      String(date.getMonth() + 1).padStart(2, '0'),
      String(date.getDate()).padStart(2, '0')
    ].join('-')
    const unknown = log.partial && (!earliest || key < earliest)
    const count = unknown ? null : log.dates.filter((day) => day === key).length
    const limited = log.partial && key === earliest
    return { key, count, label: unknown ? '暂无完整数据' : (limited ? '至少 ' : '') + count }
  })
}
