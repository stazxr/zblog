// 列表每次激活只重查一次，后台连续保存不会重复发请求。
export const listChanges = { articles: 0, users: 0, roles: 0 }
