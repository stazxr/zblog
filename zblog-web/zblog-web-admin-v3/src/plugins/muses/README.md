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

## Markdown 编辑与预览

- 工具栏支持上标 x^2^、下标 H~2~O、行内公式 $x^2$ 和独立公式 $$x^2$$。
- 带 mermaid 标记的围栏代码块使用本地 Mermaid 绘制。首次渲染图表时加载脚本，普通文章不请求图表资源。
- 编辑器支持目录、分屏、纯预览、HTML 预览、滚动同步与下载 Markdown。Ctrl+S 调用业务层的草稿保存。
- 保存时保留 Markdown 源文。HTML 中的图表保留为 language-mermaid 代码块，其他展示端需自行渲染图表并加载 KaTeX 样式。

## 表格工具栏

通过 useTableTools(唯一标识, 字段映射) 创建页面独立的列与密度偏好。标识跨页面不可重复。第一列保留用于识别记录。MusesList 通过 tools 属性接入，普通表格使用 MusesTableToolbar 并监听 refresh。工具栏只处理表格偏好，查询条件、权限、提交和业务列渲染由各页面维护。
