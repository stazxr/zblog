import api from '@/api/systemConfig'

const fields = {
  registration: false,
  maxFailCount: 5,
  lockMinutes: 15,
  passwordMinLength: 8,
  passwordDays: 90,
  fileMiB: 10,
  requestMiB: 20,
  articleReview: true,
  commentReview: true,
  maintenance: false,
  notice: '网站维护中，请稍后再试。'
}

export function validate(values) {
  const ranges = {
    maxFailCount: [0, 99, '登录失败次数'],
    lockMinutes: [1, 1440, '锁定时长'],
    passwordMinLength: [6, 20, '密码最小长度'],
    passwordDays: [1, 3650, '密码有效期'],
    fileMiB: [1, 2048, '单文件上限'],
    requestMiB: [1, 4096, '请求上限']
  }
  for (const [field, [min, max, label]] of Object.entries(ranges)) {
    const n = values[field]
    if (!Number.isInteger(n) || n < min || n > max) return label + '应为 ' + min + '～' + max + ' 的整数'
  }
  if (values.requestMiB < values.fileMiB) return '整次请求上限不能小于单文件上限'
  if (values.maintenance && !values.notice.trim()) return '开启维护模式前请填写维护公告'
  if (values.notice.length > 300) return '维护公告不能超过 300 字'
  return ''
}

export async function loadPolicy() {
  const data = await api.detail()
  if (!data || Object.keys(fields).some((k) => typeof data[k] !== typeof fields[k]) || !Number.isInteger(data.version))
    throw new Error('配置字段不完整，请检查配置来源')
  const error = validate(data)
  if (error) throw new Error(error)
  return data
}

export async function savePolicy(values) {
  const body = Object.fromEntries(Object.keys(fields).map((k) => [k, values[k]]))
  const result = await api.save({ ...body, version: values.version })
  if (!Number.isInteger(result?.version)) throw new Error('未收到配置版本号，请重新加载确认保存结果')
  return { ...body, version: result.version }
}
