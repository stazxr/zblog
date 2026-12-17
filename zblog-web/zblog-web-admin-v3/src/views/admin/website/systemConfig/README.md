# 系统配置对接

菜单组件 admin/website/systemConfig/index。读取失败时禁止保存。

| 接口                         | 权限     | 说明                                       |
| ---------------------------- | -------- | ------------------------------------------ |
| GET /api/systemConfig/detail | WEBCQ003 | 返回完整配置及整数版本号                   |
| POST /api/systemConfig/save  | WEBCU003 | 提交完整配置及原版本号，返回更新后的版本号 |

沿用系统响应包。以下为查询返回的 data 和保存请求体示例，数值仅用于演示。

```json
{
  "version": 1,
  "registration": false,
  "maxFailCount": 5,
  "lockMinutes": 15,
  "passwordMinLength": 8,
  "passwordDays": 90,
  "fileMiB": 10,
  "requestMiB": 20,
  "articleReview": true,
  "commentReview": true,
  "maintenance": false,
  "notice": "网站维护中，请稍后再试。"
}
```

保存成功时 data 返回 {"version":2}。服务端校验权限、字段类型和取值，按版本号原子更新。冲突时拒绝覆盖并提示重新读取。建议记录变更人和变更内容。

- registration 只控制门户新用户注册。
- maxFailCount 为 0–99，0 表示不锁定。lockMinutes 为 1–1440 分钟。
- passwordMinLength 为 6–20，passwordDays 为 1–3650 天。现有登录端仍按固定规则校验，需另行同步策略。
- fileMiB 为 1–2048，requestMiB 为 1–4096，后者不小于前者。还需要与网关及 multipart 限制协调。
- articleReview 和 commentReview 分别表示发布和展示前是否要求人工审核。自动审核与访客评论开关独立。
- maintenance 仅适用于门户，保留管理员登录和关闭维护的通路。notice 为纯文本，最长 300 字，维护开启时不能为空。

所有策略需由后端实际执行。本页只负责读取、校验与提交。
