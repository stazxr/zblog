export const columns = {
  permName: '菜单标题',
  permCode: '权限编码',
  routerPath: '路由地址',
  componentName: '组件名称',
  componentPath: '组件路径',
  hidden: '可见性',
  cacheable: '缓存',
  permType: '类型',
  permLevel: '访问级别',
  enabled: '权限状态',
  sort: '排序'
}

export const choices = {
  permType: {
    '1': '目录',
    '2': '菜单',
    '3': '按钮',
    '4': '外链'
  },
  permLevel: {
    '1': '公开',
    '2': '认证',
    '4': '授权',
    '8': '禁止'
  },
  hidden: {
    true: '隐藏',
    false: '显示'
  },
  cacheable: {
    true: '是',
    false: '否'
  },
  enabled: {
    true: '启用',
    false: '禁用'
  }
}

export const filters = [
  'blurry',
  'enabled',
  'onlyShowMenu'
]
export const dicts = {
  enabled: 'COMMON_ENABLED_CONFIG',
  onlyShowMenu: 'IS_ONLY_SHOW_MENU_CONFIG'
}
