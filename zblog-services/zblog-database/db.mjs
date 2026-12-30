import { readFileSync, readdirSync, writeFileSync } from 'node:fs'
import { execFileSync } from 'node:child_process'
import { createHash } from 'node:crypto'

const [command, ...options] = process.argv.slice(2)
const read = path => readFileSync(new URL(path, import.meta.url), 'utf8').replace(/\r\n/g, '\n')
const baseline = '5.0.0'
const baselinePath = dir => dir + '/v' + baseline
const history = 'zblog.schema_migration'

// 5.0.0 基线按依赖顺序组装，配置库单独加载，最后登记安装版本。
const schema = [
  'secret_key_check', 'zb_setting', 'user', 'user_pass_log', 'user_login_log',
  'role', 'user_role_relation', 'permission', 'role_permission_relation', 'resource_sync_lock',
  'resource', 'dict', 'user_wechat_account', 'version', 'i18n_message',
  'resource_state', 'log_incident', 'log_change', 'log_alert_event', 'log_history',
  'log_statistics_minute', 'log_sql_sample', 'log_node_sample', 'log_node', 'log_alarm_state',
  'log_archive_manifest', 'log_request_stage', 'log', 'file_storage', 'file',
  'file_relation', 'page', 'theme', 'theme_page', 'website_config',
  'website_link_config', 'admin_config', 'visitor', 'visitor_profile', 'visitor_log',
  'audit_record', 'sensitive_word', 'barrage_message', 'barrage_message_like', 'comment',
  'comment_like', 'comment_emoji', 'friend_link', 'friend_link_stat', 'friend_link_click_log',
  'friend_link_health', 'friend_link_check_log', 'category', 'tag', 'column',
  'article_column_relation', 'essay', 'essay_image', 'album', 'album_photo',
  'article_tag_relation', 'article', 'article_reaction', 'article_image_relation', 'article_content_draft_record',
  'article_auto_publish_timing', 'article_version', 'article_version_tag_relation', 'article_version_image_relation', 'article_operation_log',
  'article_wechat_sync_config', 'zb_article_sample', 'mail_delivery', 'ops_notice', 'ops_notice_read',
  'ops_block', 'ops_backup', 'ops_run', 'ai_turn', 'ai_memory',
  'ai_usage_daily'
]
const data = [
  'user', 'role', 'user_role_relation', 'permission', 'resource_sync_lock',
  'dict', 'version', 'i18n_message', 'page', 'theme',
  'theme_page', 'website_config', 'website_link_config', 'category', 'tag'
]

function tableFiles(dir, tables) {
  dir = baselinePath(dir)
  const expected = new Set(['sys_props', ...tables, 'schema_migration'].map(t => t + '.sql'))
  for (const file of readdirSync(new URL(dir + '/', import.meta.url))) {
    if (/\.sql$/i.test(file) && !expected.has(file)) throw Error('未登记的表文件 ' + dir + '/' + file)
  }
  return tables.map(table => {
    const path = dir + '/' + table + '.sql'
    const sql = read(path)
    const names = [...sql.matchAll(/^(?:CREATE TABLE (?:IF NOT EXISTS )?|INSERT INTO (?:\x60zblog\x60\.)?)\x60?(\w+)/gmi)]
    if (!names.length || names.some(m => m[1] !== table) || (dir === 'schema' && names.length !== 1)) {
      throw Error('表名与文件不一致 ' + path)
    }
    return sql
  }).join('\n')
}

function registration() {
  return read(baselinePath('schema') + '/schema_migration.sql') + '\n' + read(baselinePath('data') + '/schema_migration.sql')
}

function installation() {
  return [
    '-- 仅用于全新安装。在 zblog-database 目录通过 node db.mjs init 执行。',
    'SET NAMES utf8mb4;',
    'CREATE DATABASE zblog CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;',
    'CREATE DATABASE zblog_props CHARACTER SET utf8 COLLATE utf8_bin;',
    'USE zblog_props;',
    read(baselinePath('schema') + '/sys_props.sql'), read(baselinePath('data') + '/sys_props.sql'),
    'USE zblog;',
    "SET SESSION sql_mode = 'NO_AUTO_VALUE_ON_ZERO';",
    tableFiles('schema', schema), tableFiles('data', data), registration()
  ].join('\n')
}

function mysql(input) {
  // 禁用客户端命令及出错后继续执行，保留第一条 SQL 错误。
  return execFileSync('mysql', [...options, '--batch', '--skip-column-names', '--binary-mode',
    '--skip-force', '--skip-reconnect', '--default-character-set=utf8mb4'], {
    input, encoding: 'utf8', stdio: ['pipe', 'pipe', 'inherit']
  }).trim()
}

function compare(a, b) {
  const right = b.split('.').map(Number)
  for (const [i, n] of a.split('.').entries()) {
    if (+n !== right[i]) return +n - right[i]
  }
  return 0
}

function migrations() {
  const files = readdirSync(new URL('./migration/', import.meta.url)).filter(x => /\.sql$/i.test(x))
  const seen = new Set()
  return files.map(name => {
    const match = /^v((?:0|[1-9]\d{0,8})(?:\.(?:0|[1-9]\d{0,8})){2})\.sql$/.exec(name)
    if (!match || name.length > 200 || compare(match[1], baseline) <= 0 || seen.has(match[1])) {
      throw Error('增量文件命名、版本或顺序错误，版本必须唯一且高于基线 ' + name)
    }
    const version = match[1]
    seen.add(version)
    const sql = read('migration/' + name)
    if (!sql.trim()) throw Error('空脚本 ' + name)
    const hash = createHash('sha256').update(sql).digest('hex')
    return { version, name, sql, hash }
  }).sort((a, b) => compare(a.version, b.version))
}

function upgrade({ version, name, hash, sql }) {
  return `USE zblog;
SET autocommit = 1;
INSERT INTO ${history} (version, filename, checksum) VALUES ('${version}', '${name}', '${hash}');
${sql}
COMMIT;
UPDATE ${history} SET applied_at = CURRENT_TIMESTAMP WHERE version = '${version}';
COMMIT;`
}

function main() {
  if (!['release', 'init', 'status', 'migrate', 'baseline'].includes(command)) {
    throw Error('用法 node db.mjs release|init|status|migrate|baseline [MySQL 连接参数]')
  }
  const files = migrations()
  if (command === 'release') {
    const version = files.at(-1)?.version ?? baseline
    const path = 'release/v' + version + '.sql'
    const script = [installation(), ...files.map(upgrade)].join('\n')
    writeFileSync(new URL(path, import.meta.url), script)
    console.log('已生成全量安装脚本', path)
    return
  }
  if (command === 'init' || command === 'baseline') {
    const count = mysql("SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name IN ('zblog','zblog_props');")
    let script = installation()
    if (command === 'init') {
      if (count !== '0') throw Error('目标库已存在，已停止初始化')
    } else {
      if (count !== '2') throw Error('接管前需要已有完整的 5.0.0 双库')
      const tables = new Set(mysql("SELECT CONCAT(table_schema, '.', table_name) FROM information_schema.tables WHERE table_schema IN ('zblog','zblog_props') AND table_type='BASE TABLE';").split(/\r?\n/))
      for (const table of ['zblog_props.sys_props', ...schema.map(t => 'zblog.' + t)]) {
        if (!tables.has(table)) throw Error('缺少基线表 ' + table)
      }
      script = 'USE zblog;\n' + registration()
    }
    // 展开后单次批处理，任一语句失败时不会继续写入成功标记。
    mysql(script)
    console.log('已登记基线', baseline)
    if (command === 'baseline') return
  }

  const rows = mysql('SELECT version, filename, checksum, applied_at IS NOT NULL FROM ' + history + ';')
    .split(/\r?\n/).map(line => line.split('\t')).sort((a,b) => compare(a[0], b[0]))
  if (rows[0][0] !== baseline || rows[0][3] !== '1') throw Error('缺少 5.0.0 基线')
  // 已执行记录必须是本地增量序列的完整前缀，禁止补插、改名或修改历史脚本。
  for (const [i, [version, name, hash, done]] of rows.slice(1).entries()) {
    if (done !== '1') throw Error('上次升级未完成，请检查 ' + name)
    const file = files[i]
    if (file?.version !== version || file.name !== name || file.hash !== hash) {
      throw Error('升级历史与本地文件不一致 ' + name)
    }
  }
  console.log('当前版本', rows.at(-1)[0])
  for (const { version, name, hash, sql } of files.slice(rows.length - 1)) {
    if (command === 'status') {
      console.log('待执行', name)
      continue
    }
    console.log('执行', name)
    // 版本主键阻止并发重复执行。DDL 可能隐式提交，先单独持久化开始记录。
    mysql(upgrade({ version, name, hash, sql }))
    console.log('升级完成', version)
  }
}

try {
  main()
} catch (error) {
  console.error(error.status != null ? 'MySQL 执行失败，请检查上方错误' : error.message)
  process.exitCode = 1
}
