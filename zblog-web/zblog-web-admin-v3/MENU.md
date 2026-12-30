# 后台菜单与页面注册

## 开发库升级

数据库从 5.0.0 开始管理。菜单初始数据位于 zblog-services/zblog-database/data/v5.0.0/02-permission.sql。新库安装和已有库升级请按 [数据库说明](../../zblog-services/zblog-database/README.md) 执行。后续菜单变更和角色授权调整一并写入对应版本的增量脚本。

前后端一起更新。重新登录，核对普通角色和管理员的菜单、收藏、审核角标及工作台。接口授权仍由后端决定。迁移后不再提供旧版管理端的物理路径字段。

## 新增页面

1. 在 src/views/admin 下按业务模块建目录。base 放基础管理，content 放文章和文件资源，content-ext 放随笔、相册和专栏，log 放日志。菜单层级由 PID 与 SORT 控制。
2. 默认入口为 index.vue，独立编辑页等其他文件在首行加 HTML 注释 <!-- @page -->。局部组件放 components 目录或使用非 index 文件名。dashboard 与 components 目录不扫描。
3. 用 defineOptions({ name: 'ExamplePage' }) 或 export default 中的 name 声明唯一、首字母大写的静态名称。避免使用静态路由名。构建插件 tooling/pages.js 自动生成虚拟模块 virtual:admin-pages，按需加载页面。
4. 权限管理中选择上级、页面组件和接口权限，填写以 / 开头的独立地址。隐藏页面也要授权。目录无需地址，外链限 HTTP 和 HTTPS。按角色勾选页面和上级目录。
5. 同步维护初始化 SQL，并给已有环境提供迁移。执行 node --test tooling/pages.test.js、npx eslint src tooling 和 npm run build。

## 调整菜单

跨目录移动时同步核对角色对新父目录的授权，保留组件名和完整访问地址。收藏、历史标签和通知链接依赖地址。菜单搜索支持标题、拼音、路径和组件名称。修改源码目录无需更改数据库，代码内跳转优先使用路由名称。

升级验收覆盖顶级独立菜单、三级目录、隐藏编辑页、外链、切换角色、撤销权限、关闭标签和刷新缓存。未注册组件会显示配置错误，需在权限管理中重新选择。
