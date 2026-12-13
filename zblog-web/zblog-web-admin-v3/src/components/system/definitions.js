const audit = { createUsername:'创建用户', createTime:'创建时间', updateUsername:'更新用户', updateTime:'更新时间' }
export const definitions = {
  user: {
    title:'用户', name:'username',
    filters:['username','nickname','email','userType','userStatus','loginType','loginAddress'],
    dicts:{ userType:'USER_TYPE_CONFIG', userStatus:'USER_STATUS_CONFIG', loginType:'LOGIN_TYPE_CONFIG' },
    columns:{ username:'用户名', nickname:'用户昵称', email:'邮箱', userType:'用户类型', userStatus:'用户状态', loginPlatform:'登录平台', loginType:'登录方式', loginAddress:'登录地址', successLoginTime:'登录时间', createTime:'创建时间' },
    defaults:{ username:'', email:'', userType:null, userStatus:0, expireTime:null, roleIds:[] }
  },
  role: {
    title:'角色', name:'roleName',
    filters:['roleName','roleCode','enabled'], dicts:{ enabled:'COMMON_ENABLED_CONFIG' },
    columns:{ roleName:'角色名称', roleCode:'角色编码', roleDesc:'角色描述', enabled:'角色状态', ...audit },
    defaults:{ roleName:'', roleCode:'', roleDesc:'', enabled:true }
  },
  dict: {
    title:'字典', name:'dictName', filters:['dictName'], dicts:{},
    columns:{ dictName:'字典名称', dictKey:'字典 KEY', dictValue:'字典 VALUE', dictDesc:'字典描述', dictType:'字典类型', subCount:'配置项个数', dictSort:'字典排序', enabled:'字典状态' },
    defaults:{ pid:null, dictName:'', dictKey:null, dictValue:null, dictType:1, dictSort:99999, dictDesc:'', enabled:true }
  },
  perm: {
    title:'权限', name:'permName', filters:['blurry','enabled','onlyShowMenu'],
    dicts:{ enabled:'COMMON_ENABLED_CONFIG', onlyShowMenu:'IS_ONLY_SHOW_MENU_CONFIG' },
    columns:{ permName:'菜单标题', permCode:'权限编码', routerPath:'路由地址', componentName:'组件名称', componentPath:'组件路径', hidden:'可见性', cacheable:'缓存', permType:'类型', permLevel:'访问级别', enabled:'权限状态', sort:'排序' },
    defaults:{ pid:0, permName:'', permCode:null, permType:1, permLevel:4, routerPath:'', componentName:null, componentPath:null, sort:99999, icon:null, enabled:true, cacheable:null, hidden:false }
  }
}
export const labels = { ...audit, blurry:'名称或权限编码', onlyShowMenu:'仅显示菜单', expireTime:'到期时间', roleIds:'角色', pid:'上级编号', icon:'菜单图标', loginIp:'登录 IP', gender:'性别', loginChan:'登录渠道', id:'编号', remark:'备注', loginBrowser:'浏览器', loginBrowserVersion:'浏览器版本' }
export const choices = {
  permType:{1:'目录',2:'菜单',3:'按钮',4:'外链'},
  permLevel:{1:'公开',2:'认证',4:'授权',8:'禁止'},
  dictType:{1:'组',2:'项'},
  userType:{0:'系统用户',1:'普通用户',2:'管理员',3:'测试用户',4:'临时用户'},
  userStatus:{0:'正常',1:'禁用',2:'锁定'},
  hidden:{true:'隐藏',false:'显示'},
  cacheable:{true:'是',false:'否'},
  enabled:{true:'启用',false:'禁用'}
}
export const allowedTypes = { 2:[0,1,2,3,4], 1:[1,3,4], 3:[3], 4:[4] }
