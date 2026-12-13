import settings from '@/settings'
import axios from 'axios'
import JSONbig from 'json-bigint'

const json = JSONbig({ storeAsString: true })
const client = axios.create({
  baseURL: '/api/', timeout: 15000, withCredentials: true,
  headers: { 'x-client-type': /mobile|android|iphone|ipad|phone/i.test(navigator.userAgent) ? '01' : '02' },
  transformResponse: [value => typeof value === 'string' && value ? json.parse(value) : value]
})
let renewal
export async function request(config, retry = true) {
  try {
    const { data } = await client.request(config)
    if (data instanceof Blob) {
      if (/json/i.test(data.type)) throw new Error(json.parse(await data.text()).message || '导出失败')
      return data
    }
    if (data?.code !== '000000000') throw new Error(data?.message || '请求失败')
    return data.data
  } catch (error) {
    if (error.response?.data instanceof Blob && /json/i.test(error.response.data.type)) {
      error.response.data = json.parse(await error.response.data.text())
    }
    if (error.response?.status !== 401) throw error
    if (error.response.data?.type === 'ST000003' && retry) {
      renewal ??= client.post('auth/refresh').then(({ data }) =>
        data.code === '000000000' && data.data === true).finally(() => { renewal = null })
      if (await renewal) return request(config, false)
    }
    if (error.response.data?.type !== 'ST000001') redirectToLogin()
    throw error
  }
}

export function redirectToLogin(path = '') {
  const base = settings.loginUrl
  const url = new URL(base, location.origin)
  url.pathname = url.pathname.replace(/\/?$/, '/') + path
  url.searchParams.set('app', 'admin')
  location.replace(url)
  return false
}
