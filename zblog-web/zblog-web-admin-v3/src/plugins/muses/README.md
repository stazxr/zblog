# Muses · Vue 3

应用在 src/main.js 通过 app.use(Muses) 安装，插件入口为 src/plugins/muses/index.js。

## 目录约定

- components 下每个独立组件使用短横线命名的目录，index.js 对外导出，组件实现保留 Muses 前缀。
- search-form 和 search-form-item 配套使用。list、pagination 和 empty 提供列表基础交互。
- dialog、form、descriptions 由页面按需导入，例如 import MusesDialog from '@/plugins/muses/components/dialog'。
- markdown-editor 同时维护编辑器、预览、渲染和缩进样式。编辑器与预览分别异步加载。
- image-upload 和 image-crop-upload 共用 utils/uploadImage.js。
- message 维护消息服务和样式，原有 @/plugins/muses/message 导入路径保持有效。

## 新增组件

先在组件目录中实现并导出。需要全局使用时再加入根入口的 components 对象。大体积依赖使用异步加载。业务字段、接口联动与权限规则留在对应业务目录。
