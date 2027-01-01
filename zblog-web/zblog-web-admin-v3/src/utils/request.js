import axios from 'axios'
import { saveReturnPath } from '@/router/recovery'
import JsonBig from 'json-bigint'
import settings from '@/settings'
import { MusesMessage } from '@/plugins/muses/message'

const SUCCESS_CODE = '000000000'
const TIMEOUT_MESSAGE = '请求超时，请稍后重试'
const STATUS_MESSAGES = {
  400: '请求参数错误',
  401: '登录状态已失效，请重新登录',
  403: '没有访问权限，请联系管理员',
  404: '请求的资源不存在',
  408: TIMEOUT_MESSAGE,
  429: '操作过于频繁，请稍后再试',
  500: '服务器内部错误，请联系管理员',
  502: '网关异常，请稍后再试',
  503: '系统繁忙，请稍后再试',
  504: '服务器响应超时，请稍后重试'
}

const json = JsonBig({
  storeAsString: true,
  protoAction: 'error',
  constructorAction: 'error'
})

// 在 Axios 默认 JSON 解析之前保留长整型编号，非 JSON 错误页交给状态码处理。
function parseBody(value) {
  if (typeof value !== 'string' || !/^\s*[[{]/.test(value)) return value
  try {
    return json.parse(value)
  } catch {
    return value
  }
}

const client = axios.create({
  timeout: settings.timeout,
  withCredentials: true,
  responseType: 'json',
  transformResponse: [parseBody]
})

let sessionVersion = 0
let renewal = null
let redirecting = false

client.interceptors.request.use((config) => {
  config.headers['x-client-type'] = /mobile|android|iphone|ipad|phone/i.test(navigator.userAgent) ? '01' : '02'
  config.sessionVersion = sessionVersion
  return config
})

export function redirectToLogin(path = '', returnPath = location.pathname.slice(import.meta.env.BASE_URL.length - 1) + location.search + location.hash) {
  if (redirecting) return false
  saveReturnPath(returnPath)
  const url = new URL(import.meta.env.VITE_LOGIN_URL, location.origin)
  url.pathname = url.pathname.replace(/\/?$/, '/') + path
  url.searchParams.set('app', 'admin')
  redirecting = true
  location.replace(url)
  return false
}

async function renewSession() {
  const result = await client.post('/api/auth/refresh', null, { skipRenewal: true })
  if (result.data !== true) throw new Error(STATUS_MESSAGES[401])
  sessionVersion++
}

async function handle401(error) {
  const { config, response } = error
  const type = response.data?.type
  if (config.skipRenewal || type === 'ST000001') throw error
  if (type === 'ST000002') {
    if (!redirecting) MusesMessage.error(STATUS_MESSAGES[401])
    redirectToLogin()
    throw error
  }
  if (type !== 'ST000003') throw error
  if (config.retried || redirecting) {
    redirectToLogin()
    throw error
  }

  // 同一轮过期只续签一次。迟到的旧会话响应直接重试，最多一次。
  if (config.sessionVersion === sessionVersion) {
    renewal ??= renewSession().finally(() => {
      renewal = null
    })
    try {
      await renewal
    } catch (cause) {
      redirectToLogin()
      throw cause
    }
  }
  return client({ ...config, retried: true })
}

async function decodeDownload(data) {
  return data instanceof Blob && /json/i.test(data.type) ? parseBody(await data.text()) : data
}

async function handleResponse(response) {
  const { config, status } = response
  const data = await decodeDownload(response.data)
  if (status === 204 || status === 205) return null
  if (data instanceof Blob || (config.responseType !== 'json' && config.responseType !== 'blob')) return data
  if (config.responseType === 'json' && data?.code === SUCCESS_CODE) return data
  const fallback = config.responseType === 'blob' ? '导出失败' : '请求失败'
  const error = new Error(data?.message || fallback)
  error.code = data?.code
  error.type = data?.type
  error.response = response
  throw error
}

async function handleError(error) {
  if (axios.isCancel(error)) throw error
  const { response } = error
  if (response) {
    response.data = await decodeDownload(response.data)
    error.message = response.data?.message || STATUS_MESSAGES[response.status] || '服务异常，请稍后再试'
    if (response.status === 401) return handle401(error)
  } else if (error.code === 'ECONNABORTED' || error.code === 'ETIMEDOUT') {
    error.message = TIMEOUT_MESSAGE
  } else if (error.request) {
    error.message = navigator.onLine ? '暂时无法连接服务器，请稍后再试' : '网络连接异常，请检查网络后重试'
  }
  throw error
}

client.interceptors.response.use(handleResponse, handleError)

// 完整业务响应由旧版迁移页面使用。提示放在重试链外，避免重复弹出。
async function send({ dataOnly, silent, ...config }) {
  try {
    const result = await client(config)
    return dataOnly && result?.code === SUCCESS_CODE ? result.data : result
  } catch (error) {
    if (!silent && !axios.isCancel(error) && !redirecting) {
      MusesMessage.error(error.message)
      window.dispatchEvent(new Event('xiaoyu-failed'))
    }
    throw error
  }
}

export function get(url, params, options = {}) {
  return send({ ...options, url, method: 'get', params })
}

export function post(url, data, options = {}) {
  // 交由 Axios 区分 JSON、URLSearchParams 和带 boundary 的 FormData。
  return send({ ...options, url, method: 'post', data })
}

// 页面自行提示错误，成功时直接获取业务数据
export const dataRequest = {
  get: (url, params, options) => get(url, params, {
    silent: true,
    dataOnly: true,
    ...options
  }),
  post: (url, data, options) => post(url, data, {
    silent: true,
    dataOnly: true,
    ...options
  })
}

const methods = { get, post }
export default {
  httpRequest() {
    return methods
  }
}
