# Z-BLOG 数据库

MySQL 8.0，Node.js 18+，本机 PATH 中需有 mysql 客户端。无需安装 npm 包。以下命令在 zblog-database 目录执行。示例使用 mysql_config_editor 配好的 zblog 登录路径，也可以传 --host、--port、--user 等连接参数。不要在命令行或仓库中保存生产密码。

## 目录与版本

| 位置                   | 用途                                                    |
|----------------------|-------------------------------------------------------|
| schema/v5.0.0/表名.sql        | 5.0.0 基线，每张表的结构与索引放在同一个文件                             |
| data/v5.0.0/表名.sql          | 只为有初始数据的表建文件，菜单权限见 permission.sql                     |
| release/v5.0.0.sql   | 可独立执行的全量安装包，每个版本一份，由工具生成                              |
| migration/v5.1.0.sql | 示例，从上一个版本升级到 5.1.0 的增量，详见 [编写规则](migration/README.md) |

sys_props 属于配置库 zblog_props，其他表属于 zblog。schema_migration 记录数据库升级历史，version 用于门户展示。

## 发布流程

1. 5.0.0 发布前直接修改 schema 和 data。新增表文件时在 db.mjs 的 schema 或 data 清单中按依赖顺序登记。
2. 首次发布后冻结基线。每个后续版本只维护一个增量文件，例如 migration/v5.1.0.sql。结构和数据变更按执行顺序合并在该文件中。
3. 执行 node db.mjs release。工具离线合并基线与所有增量，生成或覆盖最高版本的全量 SQL。不要手改生成文件，已发布版本不要回改。换行统一为 LF。
4. 全新环境可用 MySQL 直接执行对应 release 文件。已有库使用 migrate，禁止重复执行全量文件。使用工具部署时携带 db.mjs、schema、data 和完整 migration 目录。

## 首次安装

```sh
node db.mjs init --login-path=zblog
```

仅适用于 zblog、zblog_props 都不存在的实例。先确认 data/v5.0.0/sys_props.sql 的环境配置。初始化完成后按环境调整配置和初始账号。任一库存在会拒绝初始化。不要直接逐个执行拆出的文件。中途失败可能留下部分表，请核对并恢复环境后再安装。

## 已有 5.0.0 环境的一次性登记

仅当旧安装没有 schema_migration 且已确认两个库的表结构、字段、索引和必要数据与 5.0.0 一致时执行。命令检查基线表名，不自动校对字段或补齐旧开发库。先备份，缺失内容应先人工核对补齐。

```sh
node db.mjs baseline --login-path=zblog
```

此命令只创建升级记录表并登记 5.0.0。使用 init 安装的库不需要此步骤。

## 日常升级

备份两个库、暂停应用写入，只由一个部署任务执行。先检查待执行列表，确认目标环境和版本，再升级，最后复查版本后启动对应的应用。

```sh
node db.mjs status --login-path=zblog
node db.mjs migrate --login-path=zblog
node db.mjs status --login-path=zblog
```

status 只读取记录。migrate 按数字版本升序执行全部待执行脚本。脚本执行前登记版本，完成后写入 applied_at。发现未完成记录、缺失文件、改名、内容变化或向历史中间插入版本时会停止。校验值按 UTF-8 文本统一为 LF 后计算。

MySQL DDL 可能隐式提交，失败不会自动撤销。先查看 zblog.schema_migration 和实际库状态，优先恢复升级前双库备份。若选择人工修复，应先还原该次脚本已完成的操作，核实无残留后再移除该版本未完成的记录并重试。不要直接标记成功。
