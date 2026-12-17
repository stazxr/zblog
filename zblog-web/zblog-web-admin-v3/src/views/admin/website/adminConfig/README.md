# 后台配置对接

菜单路径 admin/website/adminConfig/index，查看权限 WEBCQ002，保存权限 WEBCU002。

GET /api/auth/loginId 的 data 增加 adminConfig，供所有已登录用户初始化公开的后台外观。POST /api/adminConfig/save 接受同结构 JSON，使用现有统一响应包，服务端校验 WEBCU002。保存后当前客户端即时生效，其他会话重新加载后生效。

```json
{
  "title": "一隅藏记",
  "subtitle": "管理后台",
  "logo": "",
  "favicon": "",
  "copyright": "© {year} Sun Tao",
  "icp": "",
  "mode": "light",
  "accent": "#2366dc",
  "size": "Medium",
  "collapsed": false,
  "restore": true,
  "footer": true,
  "watermark": false,
  "watermarkText": "",
  "statistics": true,
  "trend": true,
  "articles": true,
  "todos": true,
  "recent": true
}
```

名称必填，名称、副标题、水印文字最多 30 字，版权说明最多 80 字，备案号最多 50 字。图片使用 HTTP(S) 或站内路径。版权中的 {year} 自动替换。水印文本为空时使用昵称或用户名。

mode 为 light、dark 或 system。accent 和 size 的允许值见 src/stores/preferences.js。个人设置可覆盖外观、密度、侧边栏、标签恢复和页脚显示。最后五个字段控制工作台模块，不改变权限和菜单缓存。
