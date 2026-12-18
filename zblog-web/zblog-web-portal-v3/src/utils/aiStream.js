// Axios progress reports cumulative XHR text. Only consume complete SSE records.
export function streamOptions(signal, onDelta, onSources, onSession) {
  let offset = 0
  let done = false
  let error = ''
  function consume(text) {
    if (typeof text !== 'string' || done || error) return
    const records = /event: (\w+)\r?\ndata: ([^\r\n]*)\r?\n\r?\n/g
    records.lastIndex = offset
    let match
    while ((match = records.exec(text))) {
      offset = records.lastIndex
      let value
      try {
        value = JSON.parse(match[2])
        if (match[1] === 'session') onSession?.(value)
        if (match[1] === 'sources') onSources?.(JSON.parse(value))
      } catch {
        error = '对话数据不完整，请重试。'
        break
      }
      if (match[1] === 'delta') onDelta(value)
      if (match[1] === 'error') {
        error = value
        break
      }
      if (match[1] === 'done') {
        done = true
        break
      }
    }
  }
  return {
    config: {
      signal,
      timeout: 75000,
      adapter: 'xhr',
      responseType: 'text',
      onDownloadProgress: progress => consume(progress.event?.target?.responseText)
    },
    finish(text) {
      consume(text)
      if (!done) throw new Error(error || text?.message || '连接中断，请重试。')
    }
  }
}
