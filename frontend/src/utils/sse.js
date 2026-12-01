/**
 * 用 fetch + ReadableStream 消费 SSE。
 * 不用 EventSource：它不支持自定义 Authorization 请求头。
 */
export async function fetchSSE(url, { onEvent } = {}) {
  const resp = await fetch(url, {
    headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
  })
  if (!resp.ok || !resp.body) {
    throw new Error(`SSE 连接失败（HTTP ${resp.status}）`)
  }

  const reader = resp.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })

    // 按空行切分 SSE 帧
    let idx
    while ((idx = buffer.indexOf('\n\n')) !== -1) {
      const frame = buffer.slice(0, idx)
      buffer = buffer.slice(idx + 2)

      let event = 'message'
      const dataLines = []
      for (const raw of frame.split('\n')) {
        const line = raw.trimEnd()
        if (line.startsWith('event:')) event = line.slice(6).trim()
        else if (line.startsWith('data:')) dataLines.push(line.slice(5).trim())
      }
      if (!dataLines.length) continue

      const payload = dataLines.join('\n')
      let data
      try {
        data = JSON.parse(payload)
      } catch {
        data = payload
      }
      onEvent?.(event, data)
    }
  }
}
