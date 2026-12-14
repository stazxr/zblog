export const columns = {
  roleName: '角色名称',
  roleCode: '角色编码',
  roleDesc: '角色描述',
  enabled: '角色状态',
  createUsername: '创建用户',
  createTime: '创建时间',
  updateUsername: '更新用户',
  updateTime: '更新时间'
}

export const choices = {
  enabled: {
    true: '启用',
    false: '禁用'
  }
}

export const filters = [
  'roleName',
  'roleCode',
  'enabled'
]
export const dicts = {
  enabled: 'COMMON_ENABLED_CONFIG'
}
