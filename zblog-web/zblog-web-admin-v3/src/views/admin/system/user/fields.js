export const columns = {
  username: '用户名',
  nickname: '用户昵称',
  email: '邮箱',
  userType: '用户类型',
  userStatus: '用户状态',
  loginPlatform: '登录平台',
  loginType: '登录方式',
  loginAddress: '登录地址',
  successLoginTime: '登录时间',
  createTime: '创建时间'
}

export const choices = {
  gender: {
    '1': '男',
    '2': '女',
    '3': '不显示'
  },
  loginChan: {
    '01': '移动端',
    '02': 'PC端'
  },
  loginType: {
    '99': '未知',
    '00': '访客',
    '01': '密码',
    '02': 'QQ互信'
  },
  userType: {
    '0': '系统用户',
    '1': '普通用户',
    '2': '管理员',
    '3': '测试用户',
    '4': '临时用户'
  },
  userStatus: {
    '0': '正常',
    '1': '禁用',
    '2': '锁定'
  }
}

export const allowedTypes = {
  '1': [ 1, 3, 4 ],
  '2': [ 0, 1, 2, 3, 4 ],
  '3': [ 3 ],
  '4': [ 4 ]
}

export const filters = [
  'username',
  'nickname',
  'email',
  'userType',
  'userStatus',
  'loginType',
  'loginAddress'
]
export const dicts = {
  userType: 'USER_TYPE_CONFIG',
  userStatus: 'USER_STATUS_CONFIG',
  loginType: 'LOGIN_TYPE_CONFIG',
  loginChan: 'LOGIN_CHAN_CONFIG'
}
