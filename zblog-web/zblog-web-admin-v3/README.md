# ZBLOG 管理中心

ZBLOG 5.0 后台管理系统，基于 Vue 3、Vite、Element Plus 和 Pinia 构建。

## 技术栈

- Vue 3
- Vue Router 4
- Element Plus
- Pinia
- Axios
- Vite
- ESLint
- Prettier

## 开发环境

- Node.js 22（最低 22.13.0）
- npm 10 或以上版本

## 快速启动

在当前工程目录执行：

```bash
npm ci
npm run dev
```

默认访问地址：http://localhost:31944/

默认后端服务地址：http://localhost:8081

如需修改后端服务地址或其他环境变量，请参考 `.env.example`，创建 `.env.development.local` 文件。

后端服务位于当前 Git 仓库的 `zblog-services` 目录。

## 常用命令

| 命令                   | 说明         |
|----------------------|------------|
| npm run dev          | 启动开发环境     |
| npm run build        | 构建生产环境     |
| npm run preview      | 本地预览构建产物   |
| npm run lint         | 检查代码规范     |
| npm run lint:fix     | 自动修复代码规范   |
| npm run format       | 格式化代码      |
| npm run format:check | 检查代码排版     |
| npm run fix          | 自动修复规范及排版  |
| npm run check        | 综合检查，不修改代码 |

## 生产部署

执行以下命令：

```bash
npm ci
npm run check
npm run build
```

构建产物位于 `dist` 目录。

管理中心默认部署路径为 `/admin/`，生产环境需要通过 Web 服务器配置静态资源访问、前端路由回退及后端接口反向代理。

## 代码规范

- 文件编码：UTF-8，无 BOM
- 换行符：LF
- 缩进：2 个空格
- JavaScript 字符串：单引号
- JavaScript 语句：默认不使用分号
- Vue 文件区块顺序：template、script、style

依赖版本统一使用精确版本，并通过 `package-lock.json` 锁定完整依赖树。

## 许可证

遵循 ZBLOG 根目录中的 LICENSE 文件。
