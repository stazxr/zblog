# Admin V3 迁移进度

系统管理已接入用户、角色、权限和字典。共用 SystemList、SystemEditor 及 MusesList，角色授权使用独立勾选树，字典组按需加载子项。生产环境真实账号及权限变更待联调。

系统运维已接入版本维护、四种存储、全局缓存、会话管理和接口文档。MusesList 提供查询、选行、分页与重试。Edge 模拟验证版本编辑与删除、切换存储、上传、缓存详情和删除、结束会话。Knife4j 已通过开发代理打开。部署时可用 VITE_DOC_URL 指向文档站点，默认 /doc.html。真实写入及云存储仍待联调。

系统监控六个页面均已接入。接口监控支持六项筛选、调用及性能指标、详情和按 INTEE001 权限导出。主机监控每 10 秒刷新，保留七次 CPU 与内存采样。应用监控默认使用 /druid/index.html，生产环境需代理 /druid/ 或配置 VITE_DRUID_URL。

独立 Edge 使用模拟会话和数据验证接口查询、详情、下载参数、主机刷新及离页停止轮询。Druid 实际登录页已在内嵌窗口加载。真实数据、Excel 内容及 Druid 登录后的仪表盘待联调。

登录日志已接入七项筛选、登录方式和结果字典、分页及 LOGLE001 权限控制的 Excel 导出。独立 Edge 使用模拟接口验证了查询、重置、权限、导出条件与文件名，以及三种日志列表加载。真实导出文件内容待联调。

接口日志已接入与操作日志共用的 MonitorLogList。两页按各自菜单分别加载，独立使用后端接口和权限码。公共布局已调整导航选中态、字号、页面间距和表格工具栏。两条菜单路由、ESLint 和生产构建已验证，接口日志的带会话操作和浏览器视觉回归待验收。

第一阶段接入统一登录、会话查询、受控续签和退出。API 请求层将超出安全整数范围的 ID 保留为字符串。部署时 /admin/、/login/ 和 /api/ 共用站点；开发环境通过 Vite 的 API_TARGET 代理连接后端。

公共组件维护在 src/plugins/muses。MusesSearchForm 和 MusesSearchFormItem 支持 item-width、item-padding、offset、label-width、btn 及展开收起文案。操作提示统一调用 MusesMessage.success、error、warning、info 或 confirm。菜单使用 meta.icon 或 icon 对应的 src/assets/icons 图标。

后续按页面依赖依次迁移 MusesPagination、MusesEmpty、MusesImageUpload、MusesImageCropUpload、MusesMarkdownEditor、MusesMarkdownPreview。上传验收包含旧文件回显、上传结果、裁剪及错误反馈。编辑器验收包含已有文章的编辑和预览。

布局已接入侧栏、面包屑与按用户菜单注册的页面路由。操作日志已接入八项筛选、分页、行展开、异常堆栈、条件删除与 XLSX 导出，复用 Muses 搜索表单、分页和空状态。批量操作使用最近一次执行的查询条件。ESLint、生产构建与三个操作权限的 MD5 编码检查通过。真实账号登录回跳、授权菜单、退出、并发续签以及日志操作仍需运行环境验收。
