import JSEncrypt from 'jsencrypt'

export async function request(path, body) {
  const response = await fetch('/api/' + path, {
    method: body ? 'POST' : 'GET',
    headers: {
      'Content-Type': body instanceof URLSearchParams ? 'application/x-www-form-urlencoded' : 'application/json',
      'x-client-type': /mobile|android|iphone|ipad|phone/i.test(navigator.userAgent) ? '01' : '02'
    },
    body: body instanceof URLSearchParams ? body : JSON.stringify(body),
    signal: AbortSignal.timeout(20000)
  })
  const result = await response.json().catch(() => null)
  if (!response.ok || result?.code !== '000000000') {
    const error = new Error(result?.message || '登录服务暂不可用')
    error.code = result?.code
    error.status = response.status
    throw error
  }
  return result.data
}

export async function encryptedPost(path, field, data) {
  const rsa = new JSEncrypt()
  rsa.setPublicKey(await request('common/querySystemPublicKey'))
  const payload = rsa.encrypt(JSON.stringify(data))
  if (!payload) throw new Error('信息加密失败，请检查输入长度后重试')
  return request(path, { [field]: payload })
}
