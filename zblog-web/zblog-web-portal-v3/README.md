# Z-BLOG 门户 v3

## 本地运行

在本目录执行 `npm ci` 和 `npm run dev`，默认访问 http://localhost:31943/ 。
联调时启动 zblog-app 和 zblog-web-login，登录入口默认使用 http://localhost:31945/ ，可通过 VITE_LOGIN_URL 覆盖。

5.0.0 基线已包含 article_reaction 表。首次安装和升级请按 [数据库说明](../../zblog-services/zblog-database/README.md) 执行。

## 构建与部署

执行 `npm run lint` 和 `npm run build`。部署时先转发 /api 和 /ws，保留 Cookie 并支持 WebSocket 升级。生产登录入口默认位于 /login/，其余门户页面使用 history 路由，刷新时回退到 index.html。

## 联调检查

- 游客访问文章、专栏、随笔和相册，确认私密内容不可见。
- 从文章进入登录，确认回跳原文，点赞和收藏后在 /user 核对记录，取消后刷新复查。
- 在 /message 检查留言、审核和回复，在 /link 检查友链申请与进度。
- 两个浏览器同时打开 /message，发送公开弹幕后检查实时接收和刷新后的去重。

## License

MIT
