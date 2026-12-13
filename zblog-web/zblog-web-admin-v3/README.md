# ZBlog 管理中心

使用 Node 22。执行 npm install 和 npm run dev，访问 http://localhost:31944/。同时启动 [统一登录](../zblog-web-login/README.md)。可在 .env.local 配置 API_TARGET 和 VITE_LOGIN_URL。

执行 npm run build，部署 dist 到 /admin/，配置 SPA 回退到 /admin/index.html。默认登录地址为 /login/?app=admin。

当前仅提供工作台和会话初始化。/api/auth/loginId 返回 HTTP 401 时转到统一登录，其他错误显示重试。菜单和权限存入 Pinia，业务路由与权限控制待迁移。
