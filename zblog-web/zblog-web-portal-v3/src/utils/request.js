import axios from 'axios'
import JsonBig from 'json-bigint'
import defaultSettings from '@/settings'
import { isJson, isMobile } from '@/utils/validate'
import { getVisitorId } from '@/utils/visitor'
import { HEADER_KEYS } from '@/constants/header'

/**
 * 默认请求超时时间
 */
const DEFAULT_TIMEOUT = defaultSettings.timeout

/**
 * 通用异常提示
 */
const DEFAULT_ERROR_MESSAGE = '服务内部异常，请稍后再试'

/**
 * 网络异常提示
 */
const NETWORK_ERROR_MESSAGE = '网络连接异常，请检查网络后重试'

/**
 * 服务无响应提示
 */
const SERVER_UNAVAILABLE_MESSAGE = '暂时无法连接服务器，请稍后再试'

/**
 * 请求超时提示
 */
const REQUEST_TIMEOUT_MESSAGE = '请求超时，请稍后重试'

/**
 * HTTP 状态码对应的默认提示
 */
const DEFAULT_STATUS_MESSAGE_MAP = {
  400: '请求信息错误',
  401: '登录状态已失效，请重新登录',
  403: '暂无权限访问该内容',
  404: '未找到请求的内容，可能功能已下线',
  408: '请求超时，请稍后重试',
  429: '操作过于频繁，请稍后再试',
  500: DEFAULT_ERROR_MESSAGE,
  502: '服务暂时不可用，请稍后再试',
  503: '当前访问人数较多，请稍后再试',
  504: '服务响应超时，请稍后再试'
}

/**
 * 业务接口成功状态码
 */
const SUCCESS_CODE = '000000000'

/**
 * Axios 实例
 */
const instance = axios.create({
  timeout: DEFAULT_TIMEOUT, // 超时时间
  withCredentials: true, // 是否允许携带凭证

  // 统一处理超过 16 位数字的精度丢失问题
  transformResponse: [
    (data) => {
      if (!data || !isJson(data)) {
        return data
      }

      try {
        return JsonBig.parse(data, {
          // 指定在解析过程中是否严格检查 JSON 格式的语法
          strict: false,
          // 指定解析后的值是否应该存储为字符串而不是 BigNumber 类型
          storeAsString: true,
          // 指定是否始终将所有数字解析为 BigNumber 类型，默认情况下，只有超出 JavaScript 数字范围的数字才会解析为 BigNumber 类型
          alwaysParseAsBig: false,
          // 指定是否使用本地的 BigInt 类型而不是 bignumber.js 库来表示大整数
          useNativeBigInt: false,
          // 指定在解析 JSON 时如何处理原型污染（prototype pollution）问题
          // 默认为 "error"，表示在遇到原型污染时抛出错误；可以设置为 "remove"，表示移除原型污染属性；或者设置为 "ignore"，表示忽略原型污染问题
          protoAction: 'error',
          // 指定在解析 JSON 时如何处理 JavaScript 构造函数的问题
          // 默认为 "error"，表示在遇到 JavaScript 构造函数时抛出错误；可以设置为 "remove"，表示移除构造函数；或者设置为 "ignore"，表示忽略构造函数问题
          constructorAction: 'error'
        })
      } catch (error) {
        console.warn('transform response error:', error)
        return data
      }
    }
  ],

  // 仅接受 HTTP 2xx 状态码
  validateStatus: (status) => status >= 200 && status < 300
})

/**
 * 请求拦截器
 */
let renewal = null
let sessionVersion = 0
instance.interceptors.request.use(
  (config) => {
    config.sessionVersion = sessionVersion
    config.headers = config.headers || {}

    // 客户端类型：01 移动端、02 PC端
    config.headers[HEADER_KEYS.CLIENT_TYPE] = isMobile() ? '01' : '02'

    // 访客 ID
    config.headers[HEADER_KEYS.VISITOR_ID] = getVisitorId()

    // 当前页面信息
    config.headers[HEADER_KEYS.PAGE_TITLE] = encodeURIComponent(document.title)
    config.headers[HEADER_KEYS.PAGE_PATH] = location.pathname
    config.headers[HEADER_KEYS.PAGE_TYPE] = 'DEFAULT'

    return config
  },
  (error) => Promise.reject(error)
)

/**
 * 响应拦截器
 */
// 只重试明确未执行的鉴权失败请求及幂等读取，禁止重放已按游客处理的写操作。
async function renew(config) {
  if (config.sessionVersion !== sessionVersion) return
  renewal ??= instance.post('/api/auth/refresh', null, { skipRenewal: true, silent: true }).then(result => {
    if (result.data !== true) throw new Error('登录已过期')
    sessionVersion++
  }).finally(() => { renewal = null })
  await renewal
}

instance.interceptors.response.use(
  async(response) => {
    const { data, config } = response
    if (config.method === 'get' && !config.retried && response.headers['x-token-status'] === 'SUN_TAO_006') {
      try {
        await renew(config)
        return instance({ ...config, retried: true })
      } catch { /* 续签失败时沿用服务端返回的游客数据 */ }
    }

    // 非 JSON 响应直接返回响应数据
    if (config.responseType && config.responseType !== 'json') {
      return data
    }

    // 没有响应数据时，直接返回
    if (data === undefined || data === null) {
      return data
    }

    // 业务响应格式校验
    if (typeof data === 'object' && data.code !== undefined) {
      if (String(data.code) === SUCCESS_CODE) {
        return data
      }

      if (!config.silent) window.dispatchEvent(new Event('xiaoyu-failed'))
      return Promise.reject(new Error(data.message || '操作失败'))
    }

    return data
  },
  async(error) => {
    const { response, request, config } = error
    if (response?.status === 401 && response.data?.type === 'ST000003' && !config.skipRenewal && !config.retried) {
      await renew(config)
      return instance({ ...config, retried: true })
    }
    if (!error.config?.silent && !axios.isCancel(error)) window.dispatchEvent(new Event('xiaoyu-failed'))

    if (response) {
      // 请求成功发出且服务器也响应了状态码，但状态代码超出了 2xx 的范围
      const status = response.status
      const result = response.data
      const errorMessage = (result && result.message) || DEFAULT_STATUS_MESSAGE_MAP[status] || DEFAULT_ERROR_MESSAGE
      return Promise.reject(new Error(errorMessage))
    }

    if (request) {
      // 请求已发出，但没有收到服务器响应
      if (!navigator.onLine) {
        return Promise.reject(new Error(NETWORK_ERROR_MESSAGE))
      }

      if (error.code === 'ECONNABORTED' || error.message?.includes('timeout')) {
        return Promise.reject(new Error(REQUEST_TIMEOUT_MESSAGE))
      }

      return Promise.reject(new Error(SERVER_UNAVAILABLE_MESSAGE))
    }

    // 请求配置或其他异常
    return Promise.reject(error instanceof Error ? error : new Error(DEFAULT_ERROR_MESSAGE))
  }
)

/**
 * GET 请求
 *
 * @param {string} url 请求地址
 * @param {object} params URL 请求参数
 * @param {object} requestItem Axios 自定义配置
 * @returns {Promise}
 */
export const get = (url, params, requestItem = {}) => {
  return instance({
    method: 'get',
    url,
    // 是与请求一起发送的 URL 参数，必须是一个简单对象或 URLSearchParams 对象
    params,
    // 浏览器将要响应的数据类型，['arraybuffer', 'document', 'json', 'text', 'stream', 'blob'(浏览器专属)]
    responseType: 'json',
    ...requestItem,
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
      ...(requestItem.headers || {})
    }
  })
}

/**
 * POST 请求
 *
 * @param {string} url 请求地址
 * @param {object|FormData|string} data 请求数据
 * @param {object} requestItem Axios 自定义配置
 * @returns {Promise}
 */
export const post = (url, data, requestItem = {}) => {
  const isFormData = data instanceof FormData

  return instance({
    method: 'post',
    url,
    // 作为请求体被发送的数据，[string, plain object, ArrayBuffer, ArrayBufferView, URLSearchParams]
    // 浏览器专属: FormData, File, Blob; Node 专属: Stream, Buffer
    // 可选语法，Country=China&City=Xian，只有 value 会被发送，key 则不会
    data,
    // 浏览器将要响应的数据类型，['arraybuffer', 'document', 'json', 'text', 'stream', 'blob'(浏览器专属)]
    responseType: 'json',
    ...requestItem,
    headers: {
      // FormData 不主动设置 Content-Type，由浏览器自动生成 boundary
      ...(isFormData ? {} : { 'Content-Type': 'application/json;charset=UTF-8' }),
      ...(requestItem.headers || {})
    }
  })
}

/**
 * 请求工具
 *
 * httpRequest().get(...)
 * httpRequest().post(...)
 */
export default {
  httpRequest() {
    return {
      get,
      post
    }
  }
}
