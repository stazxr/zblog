# ZBlog 统一登录

使用 Node 22，分别进入本目录和 ../zblog-web-admin-v3 执行 npm install、npm run dev。默认代理 localhost:8081，可在各自 .env.local 设置 API_TARGET。开发时请统一使用 localhost，避免 Cookie 主机不一致。

- 管理端入口 http://localhost:31945/?app=admin ，成功后返回 http://localhost:31944/
- 门户入口 http://localhost:31945/?app=portal ，成功后返回 http://localhost:31943/（需另行启动门户 v3）

只根据 app 选择配置好的目的地，其他值默认门户。可用 VITE_ADMIN_URL 和 VITE_PORTAL_URL 指定可信入口。使用 /api/loginCode、/api/common/querySystemPublicKey、/api/login 和后端 Cookie，不通过 URL 传凭证。

npm run build 后将 dist 部署在同一 HTTPS 站点的 /login/，管理端放 /admin/，门户放 /。将 /api/ 代理至同一后端，保留 Set-Cookie。跨域部署需另外设计会话共享。

首次登录由 /api/auth/loginId 返回的 user.passwordExpireTime 为空触发，密码过期由 EAUTHN004 触发。两者都进入 forceUpdatePass 页面，通过 /api/user/center/forceUpdatePass 提交加密数据，成功后请求退出并返回登录。生产环境需将 /login/forceUpdatePass 回退到 /login/index.html。

旧应用尚未切换。上线前验证门户账号及管理账号会话、过期密码和首次改密流程，再移除旧入口。

## 可选入口

以下为前端预留契约，仓库当前没有启用对应服务。默认不配置。路径均相对 /api/，不含开头斜杠和查询串。部署需将 /login/register 和 /login/forgotPassword 回退至 /login/index.html。

- VITE_REGISTER_API 对应 register 页面。POST 的 _f 为 RSA 加密后的 username、email、code、uuid、password 对象。
- VITE_RECOVERY_API 对应 forgotPassword 页面。与注册使用相同约定，省略 username。
- VITE_QQ_START_API 对应服务端 QQ 授权入口。服务端接收 app，负责授权、回调校验、创建会话和按白名单回跳。

开启邮箱流程前，后端需将 common/sendEmailCode 返回的 uuid 与邮箱、用途绑定，验证成功后一次性消费。当前实现仅缓存验证码。联调时需确认 RSA 密钥支持实际表单长度，并核对响应成功码 000000000。
